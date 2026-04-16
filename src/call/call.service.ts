import { Inject, Injectable } from '@nestjs/common';
import { CommonUtil } from 'src/common/util/commonUtil';
import { LogService } from 'src/common/util/log.service';
import { CallRepository } from './call.repository';
import { FirebaseService } from 'src/firebase/firebase.service';
import * as _ from 'lodash';
import { RedisService } from 'src/redis/redis.service';
import { ConfigService } from '@nestjs/config';
import { ApiService } from 'src/api/api.service';
import { plainToInstance } from 'class-transformer';
import { callHisListDto } from './call.dto';
import { UserService } from 'src/user/user.service';
import { log, table } from 'console';
import { ICS_MQTT_CLIENT, mqttProviders } from 'src/mqtt/mqtt.providers';
import { Params } from 'nest-mqtt';
import { RecordRepository } from 'src/record/record.repository';

@Injectable()
export class CallService {
  private readonly _class = '[CallService]';
  constructor(
    private readonly commonUtil: CommonUtil,
    private readonly logService: LogService,
    private readonly callRepository: CallRepository,
    private readonly firebaseService: FirebaseService,
    private readonly redisService: RedisService,
    private readonly configService: ConfigService,
    private readonly apiService: ApiService,
    private readonly userService: UserService,
    private readonly recordRepository: RecordRepository,
    @Inject(ICS_MQTT_CLIENT) private readonly icsMqtt,
  ) {}

  async getCallHis(params, redisData) {
    let defaultLog = `${this._class}[getCallHis]`;
    let resData = {
      code: 'OK',
      message: await this.commonUtil.fillTemplate('pass', ['통화이력 조회']),
      data: {} as any,
    };
    try {
      params.userId = redisData.userId;
      const response: any = await this.callRepository.getCallHis(params);
      console.info(`getCallHis response => ${JSON.stringify(response)}`);
      if (response.code !== 'OK') {
        resData.code = 'NG';
        resData.message = await this.commonUtil.fillTemplate('fail', [
          '통화이력 조회',
        ]);
        const logText = `${defaultLog}[NG] : ${response.message}`;
        await this.logService.write(logText, 'ERROR');
      } else {
        const pageInfo = ['pageNo', 'pageRow', 'totalRows', 'totalPages'].some(
          (k) => k in response,
        )
          ? (({ pageNo, pageRow, totalRows, totalPages }) => ({
              pageNo,
              pageRow,
              totalRows,
              totalPages,
            }))(response)
          : {};
        let list = plainToInstance(callHisListDto, response.data, {
          excludeExtraneousValues: true,
        });
        resData.data = { list, ...pageInfo };
      }
    } catch (error) {
      const logText = `${defaultLog}[ERROR] : ${JSON.stringify(error)}`;
      await this.logService.write(logText, 'ERROR');
      resData.code = 'NG';
      resData.message = await this.commonUtil.fillTemplate('fail', [
        '통화이력 조회',
      ]);
    }
    return resData;
  }

  async userEvent(redisData, params) {
    let defaultLog = `${this._class}[eventHandle]`;
    let logTemplate = 'pass';
    let variable, logText;
    let resData = { code: 'OK' } as any;
    let type = params.type;
    let payload = _.cloneDeep(params);
    try {
      if (type === 'agentStateCheck') {
        try {
          let time = new Date();
          let _reqParams = _.extend(
            { div: 'userEvent', time },
            params,
            redisData,
          );
          const agentStateRes = await this.agentCheck(_reqParams);
          if (agentStateRes.code === 'OK') {
            resData.agentState = agentStateRes.data.agentState;
          } else {
            resData.code = 'NG';
            resData.agentState = false;
          }
        } catch (error) {
          resData.code = 'NG';
          resData.agentState = false;
        }
      } else {
        switch (type) {
          case 'dial':
            defaultLog += `[dial]`;
            variable = ['전화걸기'];
            break;
          case 'acceptring':
            defaultLog += `[acceptring]`;
            variable = ['전화받기'];
            break;
          case 'hangup':
            defaultLog += `[endCall]`;
            variable = ['전화끊기'];
          default:
            break;
        }
        await this.firebaseService.sendCommand(redisData.fcmToken, payload);
      }
      // resData.message = await this.commonUtil.fillTemplate(logTemplate,variable)
      return resData;
    } catch (error) {
      logTemplate = 'fail';
      logText = `${defaultLog}[ERROR] : FCM 전송 실패`;
      await this.logService.write(logText, 'ERROR');
      resData.code = 'NG';
      resData.message = error.errorInfo ? error.errorInfo.message : logText;
    }
  }

  async agentCheck(redisData) {
    let defaultLog = `${this._class}[agentCheck]`;
    let logText = '';
    const resData = {
      code: 'OK',
      message: await this.commonUtil.fillTemplate('pass', [
        '에이전트 상태체크',
      ]),
      data: { agentState: false } as any,
    };
    const options = {
      url: `${redisData.mobileSttUrl}/status`,
      method: 'GET',
    };
    logText = `${defaultLog}[REQUEST][${redisData.div || 'Omni'}][${
      redisData.time
    }]: ${JSON.stringify(options)}`;
    await this.logService.write(logText, 'DEBUG');
    try {
      const response = await this.apiService.sendAxios(options);
      logText = `${defaultLog}[RESPONSE][${redisData.div || 'Omni'}][${
        redisData.time
      }]: ${JSON.stringify(options)}`;
      await this.logService.write(logText, 'DEBUG');
      if (response.code === 'OK') {
        resData.data.agentState = response.data.status;
      } else {
        resData.code = 'NG';
        resData.message = await this.commonUtil.fillTemplate('fail', [
          '에이전트 상태체크',
        ]);
      }
    } catch (error) {
      logText = `${defaultLog}[ERROR] Agent Check: ${JSON.stringify(error)}`;
      await this.logService.write(logText, 'ERROR');
      resData.code = 'NG';
      resData.message = await this.commonUtil.fillTemplate('fail', [
        '에이전트 상태체크',
      ]);
    }
    return resData;
  }

  async stateCheck(param, redisData) {
    let defaultLog = `${this._class}[stateCheck]`;
    let logText = '';
    const resData = {
      code: 'OK',
      message: await this.commonUtil.fillTemplate('pass', ['상태체크']),
      data: { state: false, agentState: false,userCd: param.userCd } as any,
    };
    try {
      let url = `${this.configService.get(
        `url.ipcc.${param.projCd}`,
      )}/users.json?format=json&s[userid]=${param.userCd}`;
      let _time = new Date();
      logText = `${defaultLog}[IPCC REQUEST][${param.div || 'Omni'}][${
        param.time || _time
      }] : ${url}`;
      await this.logService.write(logText, 'DEBUG');
      const options = { url, method: 'GET', data: {} };
      const response = await this.apiService.sendAxios(options);
      logText = `${defaultLog}[IPCC RESPONSE][${param.div || 'Omni'}][${param.time || _time}] : ${JSON.stringify(response)}`;
      await this.logService.write(logText, 'DEBUG');
      if (response.code !== 'OK') {
        resData.code = 'NG';
        resData.message = await this.commonUtil.fillTemplate('fail', ['상태체크',]);
      } else {
        if (
          response.data.users.length > 0 &&
          response.data.users[0].mode === 'Etc' &&
          response.data.users[0].state === 'Idle'
        ) {
          resData.data.state = true;
        }
      }
      if (redisData.mobileSttUrl && redisData.mobileSttUrl !== '') {
        let _reqParams = _.extend({}, param, redisData);
        const agentStateRes = await this.agentCheck(_reqParams);
        if (agentStateRes.code === 'OK') {
          resData.data.agentState = agentStateRes.data.agentState;
        }
      }
    } catch (error) {
      const logText = `${defaultLog}[ERROR] : ${JSON.stringify(error)}`;
      await this.logService.write(logText, 'ERROR');
      resData.code = 'NG';
      resData.message = await this.commonUtil.fillTemplate('fail', [
        '통화 전 상태체크',
      ]);
    }
    return resData;
  }

  async beforProcess(params) {
    let defaultLog = `${this._class}[beforProcess]`;
    const resData = {
      code: 'OK',
      message: await this.commonUtil.fillTemplate('pass', ['통화 전 데이터 처리',]),
      data: {} as any,
    };
    let logText;
    try {
      let url = `${this.configService.get(`url.ipcc.${params.projCd}`,)}/call_logs`;
      let payload = {};
      if (params.type === 'Outbound') {
        payload = {
          extno: params.myTelNo,
          tel: params.custTelNo,
          idx: params.idx,
          type: params.type,
          created_at: params.createdAt,
          state: params.state,
          cmd: 'hpcrmInsert',
          user_id: params.userCd,
        };
      } else {
        if (params.state === 'Ring') {
          payload = {
            extno: params.myTelNo,
            tel: params.custTelNo,
            idx: params.idx,
            type: params.type,
            created_at: params.createdAt,
            state: params.state,
            cmd: 'hpcrmInsert',
            user_id: params.userCd,
          };
        } else if (params.state === 'Connect') {
          payload = {
            tel: params.custTelNo,
            extno: params.myTelNo,
            idx: params.idx,
            type: params.type,
            state: params.state,
            updated_at: params.createdAt,
            uid: params.uid,
            cmd: 'hpcrmUpdate',
            mproc:'beforProcess'
          };
        }
      }
      const options = { url, method: 'POST', data: payload };
      const response = await this.apiService.sendAxios(options);
      if (response.data.rtnCode !== '0000') {
        resData.code = 'NG';
        resData.message = await this.commonUtil.fillTemplate('fail', ['통화 전 데이터 처리',]);
      } else {
        // this.icsMqtt.publish()
        const sttParams = {
          uid: response.data.uid,
          event_type: 'call_start',
          proj_cd: params.projCd,
          target_ip: this.configService.get(`url.recording.${params.projCd}`),
          user: '',
          password: '',
        };
        const userInfoRes: any = await this.userService.getUserInfo({
          projCd: params.projCd,
          userCd: params.userCd,
        });
        const topic = `fcmToken_callIdx_${userInfoRes.data[0].userId}`;
        const idxData = { uid: response.data.uid, callIdx: params.idx };
        this.icsMqtt.publish(topic, JSON.stringify(idxData));

        if (userInfoRes.code === 'OK' && userInfoRes.data.length > 0) {
          url = `${userInfoRes.data[0].mobileSttUrl}/call-event`;
          sttParams.user = userInfoRes.data[0].recFtpAccount;
          sttParams.password = userInfoRes.data[0].recFtpPassword;
        }

        // if (!(params.type === 'Inbound' && params.state === 'Ring')) {
        if (params.type !== 'Inbound') {
          const options = { url, method: 'POST', data: sttParams };
          logText = `${defaultLog}[STT CALL START REQUEST][UID=${sttParams.uid}/${params.custTelNo}] : ${JSON.stringify(options)}`;
          await this.logService.write(logText, 'DEBUG');
          const _response = await this.apiService.sendAxios(options);
          logText = `${defaultLog}[STT CALL START RESPONSE][UID=${sttParams.uid}/${params.custTelNo}] : ${JSON.stringify(_response)}`;
          await this.logService.write(logText, 'DEBUG');
        }
        resData.data = { uid: response.data.uid };
      }

      return resData;
    } catch (error) {
      resData.code = 'NG';
      const logText = `${defaultLog}[ERROR] : ${JSON.stringify(error)}`;
      await this.logService.write(logText, 'ERROR');
      resData.message = await this.commonUtil.fillTemplate('fail', [
        '통화 전 데이터 처리',
      ]);
    }
  }

  async afterProcess(params, redisData) {
    let defaultLog = `${this._class}[afterProcess]`;
    const resData = {
      code: 'OK',
      message: await this.commonUtil.fillTemplate('pass', ['통화 후 데이터 처리',]),
      data: {} as any,
    };
    let logText;
    try {
      let url = `${this.configService.get(`url.ipcc.${params.projCd}`,)}/call_logs`;
      let payload = {
        tel: params.custTelNo,
        extno: params.myTelNo,
        idx: params.idx,
        type: params.type,
        state: params.state,
        updated_at: params.updatedAt,
        uid: params.uid,
        cmd: 'hpcrmUpdate',
        mproc:'afterProcess'
      };
      if(payload.uid === 'BEFORE_API_CALL' ){
        const _options = {
          url: `${this.configService.get(`url.ipcc.${params.projCd}`,)}/call_logs.json?cmd=getCallInfoByPhone&tel=${params.custTelNo}&user_id=${params.userCd}`,
          method: 'GET',
          data: {},
        }
        const _response =  await this.apiService.sendAxios(_options)
        console.info(`afterProcess getCallInfoByPhone response => ${JSON.stringify(_response)}`)
        payload.uid = _response.data.uid
        payload.idx = _response.data.idx
      }
      const options = { url, method: 'POST', data: payload };
      const response = await this.apiService.sendAxios(options);
      if (response.data.rtnCode !== '0000') {
        resData.code = 'NG';
        resData.message = await this.commonUtil.fillTemplate('fail', ['통화 후 데이터 처리',]);
      } else {
        const sttParams = {
          uid: response.data.uid,
          event_type: 'call_end',
          proj_cd: params.projCd,
          target_ip: this.configService.get(`url.recording.${params.projCd}`),
          user: '',
          password: '',
        };
        let url;
        const userInfoRes: any = await this.userService.getUserInfo({
          projCd: params.projCd,
          userCd: params.userCd,
        });
        if (userInfoRes.code === 'OK' && userInfoRes.data.length > 0) {
          url = `${userInfoRes.data[0].mobileSttUrl}/call-event`;
          sttParams.user = userInfoRes.data[0].recFtpAccount;
          sttParams.password = userInfoRes.data[0].recFtpPassword;
        }
        // if (!(params.type === 'Inbound' && params.state === 'Ring')) {
        if (params.type !== 'Inbound') {
          const options = { url, method: 'POST', data: sttParams };
          logText = `${defaultLog}[STT CALL END REQUEST][UID=${sttParams.uid}/${params.custTelNo}] : ${JSON.stringify(options)}`;
          await this.logService.write(logText, 'DEBUG');
          const _response = await this.apiService.sendAxios(options);
          logText = `${defaultLog}[STT CALL END RESPONSE][UID=${sttParams.uid}/${params.custTelNo}] : ${JSON.stringify(_response)}`;
          await this.logService.write(logText, 'DEBUG');
          if (
            !_response.data.success &&
            _response.data.code === 'UPLOAD_FAIL'
          ) {
            let callHistParams = {
              table: 'tb_mobile_rec',
              type: 'insert',
              // whereParams:[['uid',params.uid]],
              whereParams: [],
              setFields: [
                'PROJ_CD',
                'USER_ID',
                'UID',
                'REC_FILE_NM',
                'UPLOAD_FLAG',
                'UPLOAD_PATH',
                'CREATED_AT',
              ],
              setValues: [
                params.projCd,
                redisData.userId,
                params.uid,
                params.recFileNm,
                'N',
                _response.data.message,
                new Date(),
              ],
            };
            await this.commonUtil.executeQuery(callHistParams);
          }
        }
        resData.data = { uid: response.data.uid };
      }
      return resData;
    } catch (error) {
      const logText = `${defaultLog}[ERROR] : ${JSON.stringify(error)}`;
      await this.logService.write(logText, 'ERROR');
      resData.code = 'NG';
      resData.message = await this.commonUtil.fillTemplate('fail', ['통화 후 데이터 처리']);
    }
  }

  async callLogUpdate(params,redisData){
    const resData = { code: 'OK', message: '처리가 완료 되었습니다.', data: {} as any };
    const defaultLog = `${this._class}[callLogUpdate]`;
    try {      
      const payload = {uid:params.uid,updated_at:params.updatedAt,cmd:'hpcrmStateUpdate'}
      const options = {
        url: `${this.configService.get(`url.ipcc.${params.projCd}`,)}/call_logs`,
        method: 'POST',
        data: payload,
      };
      const response = await this.apiService.sendAxios(options);
      if (response.data.rtnCode !== '0000') {
        resData.code = 'NG';
        resData.message = await this.commonUtil.fillTemplate('fail', ['통화 로그 업데이트']);
      } else {
        let table = 'tb_mobile_rec'
        let whereParams = [['uid',params.uid]]
        let getRecFileParams = {
          type:'select',
          whereParams,
          setFields:['UID'],
          setValues:[],
          table
        }
        let recFileInfo:any = await this.commonUtil.executeQuery(getRecFileParams)
        recFileInfo = recFileInfo.data
        if(recFileInfo){
          let setRecFileParams = {
            table,
            type:'update',
            whereParams,
            setFields:['REC_FILE_NM'],
            setValues:[params.recFileNm]
          }
          await this.commonUtil.executeQuery(setRecFileParams)
        }
      }
      resData.data = response.data;
    } catch (error) {
      const logText = `${defaultLog}[ERROR] : ${JSON.stringify(error)}`;
      await this.logService.write(logText, 'ERROR');
      resData.code = 'NG';
      resData.message = await this.commonUtil.fillTemplate('fail', ['통화 로그 업데이트']);
    }
    return resData;
  }
}