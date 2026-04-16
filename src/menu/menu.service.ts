import { Injectable } from '@nestjs/common';
import { LogService } from 'src/common/util/log.service';
import { MenuReository } from './menu.repository';
import { Config } from 'prettier';
import { ConfigService } from '@nestjs/config';
import { ApiService } from 'src/api/api.service';
import { CommonUtil } from 'src/common/util/commonUtil';

@Injectable()
export class MenuService {
    private readonly _class = `[MenuService]`
    constructor(
        private readonly logService:LogService,
        private readonly menuReository:MenuReository,
        private readonly configService:ConfigService,
        private readonly apiService:ApiService,
        private readonly commonUtil:CommonUtil
    ){}

    async getMenuList(params){
        let defaultLog = `${this._class}[getMenuList]`;
        const resData = {code :'OK',message:await this.configService.get('message.pass'),data:{} as any} ;
        // const options = {url : `${process.env.OMNI_URL}/api/mlink/getMenu?projCd=${params.projCd}&userCd=${params.userCd}`, method:'GET'};
        const options = {url : `${this.configService.get(`url.omni.${params.projCd}`)}/api/mlink/getMenu?projCd=${params.projCd}&userCd=${params.userCd}`, method:'GET'};
        try{
            const response = await this.apiService.sendAxios(options)
            if(response.data.code === 'SUCCESS'){
                resData.data = response.data.list
            }else{
                response.data.code = 'NG'
                response.data.message = await this.commonUtil.fillTemplate('fail',['메뉴목록 조회'])
            }
        }catch(error){
            const logText = `${defaultLog}[ERROR] : ${error.message}`;
            await this.logService.write(logText,'ERROR');
            resData.code = 'ERROR'
            resData.message = await this.commonUtil.fillTemplate('fail',['메뉴목록 조회'])
        }

        return resData
    }
}
