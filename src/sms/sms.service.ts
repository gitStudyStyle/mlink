import { Injectable } from '@nestjs/common';
import { FirebaseService } from 'src/firebase/firebase.service';
import { SmsRepository } from './sms.repository';
import { CommonUtil } from 'src/common/util/commonUtil';
import * as _ from 'lodash';
import FormData from 'form-data';
import fs from 'fs';
import { ApiService } from 'src/api/api.service';
import { LogService } from 'src/common/util/log.service';
import { plainToInstance } from 'class-transformer';
import { smsHistoryListDto } from './sms.dto';
import { ConfigService } from '@nestjs/config';

@Injectable()
export class SmsService {
  private readonly _class = '[SmsService]';
  constructor(
    private readonly fireBaseService: FirebaseService,
    private readonly smsRepository: SmsRepository,
    private readonly commonUtil: CommonUtil,
    private readonly apiService: ApiService,
    private readonly logService: LogService,
    private readonly configService:ConfigService
  ) {}

  async send(files, params) {
    let defaultLog = `${this._class}[send]`;
    const resData = {
      code: 'OK',
      message: await this.commonUtil.fillTemplate('pass', ['문자 발송']),
    };
    try {
      console.info(`start send sms...`);
      console.info(`params => ${JSON.stringify(params)}`);
      const smsParams = _.cloneDeep(params);
      const sendTime = await this.commonUtil.setDateFormat(
        'string',
        'yyyy-MM-dd HH:mm:ss',
      );
      smsParams.sendTime = sendTime;
      smsParams.id =
        params.id && params.id !== 0 && params.id !== '' ? params.id : '@id';
      console.info(`smsParams => ${JSON.stringify(smsParams)}`);
      let attachedFile;
      if (files?.length > 0) {
        console.info(`start file true?...`);
        // const url = `${process.env.OMNI_URL}/file/upload`;
        const url = `${this.configService.get(`url.omni.${params.projCd}` )}/file/upload`;
        let i = 0;
        for (const file of files) {
          let formData = new FormData();
          const fileStream = file.buffer
            ? file.buffer
            : fs.createReadStream(file.path);
          formData.append('file', fileStream, { filename: file.originalname });
          formData.append('projCd', smsParams.projCd);
          formData.append('targetType', 'MLINK');
          formData.append('target', 'MLINK');
          const options = {
            headers: { ...formData.getHeaders() },
            method: 'POST',
            url,
            data: formData,
          };
          const fileResponse = await this.apiService.sendAxios(options);
          if (fileResponse.code !== 'OK') {
          } else {
            attachedFile +=
              i === 0
                ? fileResponse.data.list[0].id
                : `,${fileResponse.data.list[0].id}`;
          }
        }
        smsParams.attachedFile = attachedFile;
      }
      await this.smsRepository.setHistory(smsParams);
      console.info(
        `params.sendChannel => ${JSON.stringify(params.sendChannel)}`,
      );
      if (params.sendChannel === 'Web') {
        await this.fireBaseService.sendCommand('token', params);
      }
    } catch (error) {
      const logText = `${defaultLog}[ERROR]: ${JSON.stringify(error)}`;
      await this.logService.write(logText, 'ERROR');
      resData.code = `NG`;
      resData.message = error.message;
    }
    return resData;
  }

  async getHistory(params) {
    let defaultLog = `${this._class}[getHistory]`;
    const resData = {
      code: 'OK',
      message: await this.commonUtil.fillTemplate('pass', [
        '문자 발송이력 조회',
      ]),
      data: {} as any,
    };
    try {
      const response: any = await this.smsRepository.getHistory(params);
      if (response.code !== 'OK') {
        resData.code = 'NG';
        resData.message = response.message;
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
        const list = plainToInstance(smsHistoryListDto, response.data, {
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

  async setHistory(params) {}
}
