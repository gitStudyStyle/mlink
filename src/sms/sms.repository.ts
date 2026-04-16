import { Injectable } from "@nestjs/common";
import { CommonUtil } from "src/common/util/commonUtil";
import { CryptoService } from "src/common/util/crypto.service";

@Injectable()
export class SmsRepository {
    constructor(
        private readonly commonUtil:CommonUtil,
        private readonly cryptoService:CryptoService
        
    ){} 
    
    async getHistory(params){
        const procedureName = 'spn_sms_his_m_s_v01'
        const queryParams = [params.projCd,params.startDate.replaceAll('-',''),params.endtDate.replaceAll('-',''),params.type,params.destPhone,params.sendPhone,params.pageNo,params.pageRow,'@pageNo','@pageRow','@totalRows','@totalPages','@code','@message']
        return await this.commonUtil.excuteProcedure(procedureName, queryParams)
    }


    async setHistory(params){
        const procedureName = 'spn_sms_his_m_u_v01'
        const destNumber = await this.cryptoService.encryptoDB(params.destNumber)
        const sendNumber = await this.cryptoService.encryptoDB(params.sendNumber)
        const queryParams = [params.projCd,params.id||0,params.ioFlag,params.type,params.subject,params.message,params.status,params.sendTime,destNumber,sendNumber,params.senderId,params.senderNm,params.attachedFile,params.templateCode,params.senderKey,params.nationCode,'@code','@message']
        return await this.commonUtil.excuteProcedure(procedureName, queryParams)
    }
}