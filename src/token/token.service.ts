import { Injectable } from '@nestjs/common';
import { CommonUtil } from 'src/common/util/commonUtil';
import { LogService } from 'src/common/util/log.service';
import { RedisService } from 'src/redis/redis.service';

@Injectable()
export class TokenService {
    private readonly _class = '[TokenService]'
    private readonly sleep = (ms: number) =>
    new Promise(resolve => setTimeout(resolve, ms));
    constructor(
        private readonly redisService:RedisService,
        private readonly commonUtil:CommonUtil,
        private readonly logService:LogService
    ){}

    async tokenCheck(params){
        let defaultLog = `${this._class}[tokenCheck]`
        let resData = {code:'OK',message:await this.commonUtil.fillTemplate('pass',['토큰상태 체크']),data:{state:'VALID',fcmToken:params.fcmToken,time:params.time} as any}
        try{
            const key = `${params.projCd}${params.userCd}`
            const redisData = await this.redisService.get(key)
            if(!redisData){
                resData.data.state = 'INVALID'
                resData.message = await this.commonUtil.fillTemplate('fail',['토큰정보 조회'])
            }else{
                if(redisData.fcmToken !== params.fcmToken){
                    resData.data.state = 'INVALID'
                }
            }
        }catch(error){
            const logText = `${defaultLog}[ERROR][${params.user}] : ${JSON.stringify(error)}`
            await this.logService.write(logText,'ERROR')
            await this.commonUtil.fillTemplate('fail',['토큰상태 체크'])
            resData.code = 'NG'
            resData.data.state ='INVALID'
            resData.message = await this.commonUtil.fillTemplate('fail',['토큰상태 체크'])
        }
        return resData
    }

    async tokenUpdate(params){
        let defaultLog = `${this._class}[toekenUpdate]`
        let resData = {code:'OK',message:await this.commonUtil.fillTemplate('pass',['토큰변경']),data:{}} as any
        try{
            const key = `${params.projCd}${params.userCd}`
            const redisData = await this.redisService.get(key)
            if(!redisData){
                resData.code = 'NG'
                resData.message = await this.commonUtil.fillTemplate('fail',['토큰정보 조회'])
            }else{
                redisData.fcmToken = params.fcmToken
                await this.redisService.put(key,redisData)
            }
        }catch(error){
            const logText = `${defaultLog}[ERROR][${params.user}] : ${JSON.stringify(error)}`
            await this.logService.write(logText,'ERROR')
            await this.commonUtil.fillTemplate('fail',['토큰변경'])
            resData.code = 'NG'
            resData.message = await this.commonUtil.fillTemplate('fail',['토큰변경'])
        }   
        return resData
    }

    async tokenTimeout(params){
        let defaultLog = `${this._class}[toekenTimeout]`
        let resData = {code:'OK',message:await this.commonUtil.fillTemplate('pass',['토큰상태 타임아웃'])} as any        
        let logText = `${defaultLog}[${params.fcmToken}][${params.time}] Timeout`
        await this.logService.write(logText,'ERROR')
        return resData
    }
}
