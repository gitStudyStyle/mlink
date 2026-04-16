import { Injectable } from '@nestjs/common';
import { CommonUtil } from 'src/common/util/commonUtil';
import { DbserviceService } from 'src/common/util/dbservice';
import { LogService } from 'src/common/util/log.service';
import { getCustInfoDto } from './customer.dto'; //

@Injectable()
export class CustomerRepository {
  constructor(
    private readonly logService: LogService,
    private readonly dbService: DbserviceService,
    private readonly commonUtil: CommonUtil,
  ) {}
  async getCustInfo(params) {
    const procedureName = 'spn_cust_m_s_v01';
    const queryParams = [
      'KO',
      params.projCd,
      params.mallId,
      params.phone,
      params.email,
      params.name,
      params.birth,
      params.customerId,
      params.adminId,
      params.ukey,
      params.custId,
      params.userId,
      params.progPh,
      params.pageNo,
      params.pageRow,
      '@pageNo',
      '@pageRow',
      '@totalRows',
      '@totalPages',
      '@code',
      '@message',
    ];
    return await this.commonUtil.excuteProcedure(procedureName, queryParams);
  }
}
