import { Inject, Injectable } from '@nestjs/common';
import { userRepository } from './user.repository';
import { LogService } from 'src/common/util/log.service';
import { userInfo } from 'os';
import { CryptoService } from 'src/common/util/crypto.service';
import { ConfigService } from '@nestjs/config';
import { CommonUtil } from 'src/common/util/commonUtil';
import { RedisService } from 'src/redis/redis.service';
import { MenuService } from 'src/menu/menu.service';
import { ApiService } from 'src/api/api.service';
import { Params } from 'nest-mqtt';
import { ICS_MQTT_CLIENT } from 'src/mqtt/mqtt.providers';
import { MosquittoService } from 'src/mosquitto/mosquitto.service';
import { set } from 'lodash';

@Injectable()
export class UserService {
    private readonly _class ='[UserService]';    
    constructor(
        private readonly userRepository:userRepository,
        private readonly logService: LogService,
        private readonly commonUtil :CommonUtil,
        private readonly redisService: RedisService,
        private readonly menuService: MenuService,
        private readonly apiService : ApiService,        
        private readonly mosquittoService:MosquittoService,
        private readonly configService:ConfigService
    ){}

    async login(params){
        let defaultLog = `${this._class}[login]`;
        const resData = {code:'OK',message:await this.commonUtil.fillTemplate('pass',['조회']),data:{} as any}
        try{
            // const url = `${process.env.OMNI_URL}/api/mlink/login`
            const url = `${this.configService.get(`url.omni.${params.projCd}`)}/api/mlink/login`
            const options = {url,method:'POST',data:params,headers:{'Content-Type':'application/json'}}
            const response = await this.apiService.sendAxios(options)
            const mobileNo = params.hpNo.replace(/-/g,'')
            const dbNo = response.data.data.hpNo.replace(/-/g,'')
            if(response.data.code === 'SUCCESS'){
                if(mobileNo !== dbNo){
                    resData.code = 'NG'
                    resData.message = `단말기 전화번호 와 사용자 정보의 전화번호가 불일치 합니다.\r\n 사용자 정보의 전화번호를 확인 해 주세요.`                    
                }else{
                    const key = `${params.projCd}${params.userCd}`
                    const userInfo = response.data.data
                    const redisData = {userId:userInfo.userId,fcmToken:params.fcmToken,hpNo:userInfo.hpNo,mobileSttUrl:userInfo.mobileSttUrl}
                    await this.redisService.put(key,redisData)
                    delete userInfo['userPs']
                    resData.data.userInfo = userInfo

                    await this.mosquittoService.publish(`fcmToken_${userInfo.userId}`,{fcmToken:params.fcmToken})
                    //사용자 토큰 업데이트
                    let userParams = {
                        table:'user_m',
                        type:'update',
                        whereParams :[['user_id',userInfo.userId]],
                        setFields:['FCM_TOKEN','MOBILE_LOGIN_YN'],
                        setValues:[params.fcmToken,'Y']
                    }    
                    await this.commonUtil.executeQuery(userParams)
                    //로그인 이력 저장
                    let loginParams = {
                        table:'login_log_m',
                        type:'insert',
                        whereParams :[],
                        setFields: ['PROJ_CD','USER_ID','IP','TYPE','STATUS','RES_CD','RES_MSG','CREATED_AT'],
                        setValues:[userInfo.projCd,userInfo.userCd,'127.0.0.1','MOBILE_LOGIN','SUCCESS','','',await this.commonUtil.setDateFormat('string','yyyy-MM-dd HH:mm:ss')]
                    }
                    await this.commonUtil.executeQuery(loginParams)
                    const menuParmas = {projCd:params.projCd,userCd:params.userCd}
                    const _response:any = await this.menuService.getMenuList(menuParmas)
                    if(_response.code === 'OK'){
                        _response.data.forEach(data => {
                            const mainFlag = (data.targetId.indexOf('|') > -1) ? true :false 
                            data.mainFlag = mainFlag
                            data.targetId = (mainFlag)  ? data.targetId.split('|')[0] : data.targetId
                            data.program = `${process.env.LOCAL_URL}/public/${data.program}`
                        });                    
                        resData.data.menuInfo = _response.data
                    }
                }
                
            }else{
                resData.code = 'NG'
                resData.message = response.data.message
                let loginParams = {
                    table:'login_log_m',
                    type:'insert',
                    whereParams:[],
                    setFields: ['PROJ_CD','USER_ID','IP','TYPE','STATUS','RES_CD','RES_MSG','CREATED_AT'],
                    setValues:[params.projCd,params.userCd,'127.0.0.1','MOBILE_LOGIN','ERROR',response.data.resCd,response.data.message,await this.commonUtil.setDateFormat('string','yyyy-MM-dd HH:mm:ss')]
                }
                await this.commonUtil.executeQuery(loginParams)
            }
        }catch(error){
            const logText = `${defaultLog}[ERROR] : ${error.message}`;
            await this.logService.write(logText,'ERROR');
            resData.code = 'NG'
            resData.message = await this.commonUtil.fillTemplate('fail',['사용자 로그인'])
        }
        return resData
        
    }

    async updateLoginState(params,redisData){
        let defaultLog = `${this._class}[updateLoginState]`
        let logText
        const resData = {code:'OK',message:await this.commonUtil.fillTemplate('pass',['로그아웃']),data:{} as any }
        try{
            let updateParams = {
                        table:'user_m',
                        type:'update',
                        whereParams :[['user_id',redisData.userId]],
                        setFields:['MOBILE_LOGIN_YN'],
                        setValues:[params.mobileLoginYn]
                    }

            await this.commonUtil.executeQuery(updateParams)
            const key = `${params.projCd}${params.userCd}`
            await this.redisService.delete(key)
            
        }catch(error){
            resData.code = 'NG'
            resData.message = await this.commonUtil.fillTemplate('fail',['로그아웃'])    
            logText = `${defaultLog}[ERROR]: ${error.message}`
            await this.logService.write(logText,'ERROR')
        }
        return resData
        
    }

    async getUserInfo(params){
        return await this.userRepository.getUserInfo(params)
    }

    async update(params){
        let defaultLog = `${this._class}[update]`
        let logText
        const resData = {code:'OK',message:await this.commonUtil.fillTemplate('pass',['사용자 정보변경']),data:{} as any }
        const key = `${params.projCd}${params.userCd}`
        try{
            await this.redisService.delete(key)
            const getUserParams = {
                table:'user_m',
                type:'select',
                whereParams :[['USER_ID',params.userId]],
                setFields:['USER_ID','FCM_TOKEN','MOBILE_STT_URL',`fn_enc_dec('dec',HP_NO) as HP_NO`],
                setValues:[]
            }
            const userInfoRes:any = await this.commonUtil.executeQuery(getUserParams)
            console.info(`userInfoRes===`,userInfoRes)
            let userInfo = userInfoRes.data
            await this.redisService.put(key,userInfo)
        }catch(error){
            logText = `${defaultLog}[ERROR]: ${error.message}`
            await this.logService.write(logText,'ERROR')
            resData.code = 'NG'
            resData.message = await this.commonUtil.fillTemplate('fail',['사용자 정보변경'])    
        }

        return resData

    }

    

    

}
