import { Injectable } from "@nestjs/common"
import { CommonUtil } from "src/common/util/commonUtil"
import { DbserviceService } from "src/common/util/dbservice"
import { LogService } from "src/common/util/log.service"

@Injectable()
export class userRepository{
    constructor(
        private readonly commonUtil: CommonUtil
    ){}
    async getUserInfo(params){
        const procedureName ='spn_user_info_s_v02'
        const queryParams = ['KO',params.projCd,params.userCd,params.userId,'@code','@message']
        return await this.commonUtil.excuteProcedure(procedureName, queryParams)
    }

    
}