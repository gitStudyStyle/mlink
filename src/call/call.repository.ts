import { Injectable } from '@nestjs/common';
import { CommonUtil } from 'src/common/util/commonUtil';

@Injectable()
export class CallRepository {
  constructor(private readonly commonUtil: CommonUtil) {}

  async getCallHis(params) {
    const procedureName = 'spn_call_his_s_v03';
    const queryParams = [
      '02',
      'KO',
      params.projCd,
      params.fromDt,
      params.toDt,
      params.phone,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      params.userId,
      null,
      null,
      null,
      null,
      null,
      '04',
      params.custNm,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      params.pageNo,
      params.pageRow,
      '@pageNo',
      '@pageRow',
      '@totalRows',
      '@totalPage',
      '@code',
      '@message',
    ];
    return await this.commonUtil.excuteProcedure(procedureName, queryParams);
  }
}
