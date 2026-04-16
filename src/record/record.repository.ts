import { Injectable } from '@nestjs/common';
import { CommonUtil } from 'src/common/util/commonUtil';
import { getRecordListDto, uploadRecordFileDto } from './record.dto';

@Injectable()
export class RecordRepository {
  constructor(private readonly commonUtil: CommonUtil) {}

  async getRecordList(params: getRecordListDto) {
    const procedureName = 'spn_mlinkrec_s_v01';
    const queryParams = [
      params.projCd,
      params.counsId,
      params.pageNo,
      params.pageRow,
      '@currentPage',
      '@pageSize',
      '@totalElements',
      '@totalPages',
      '@resCode',
      '@message',
    ];

    return await this.commonUtil.excuteProcedure(procedureName, queryParams);
  }
  // async uploadRecordFile(params: uploadRecordFileDto) {
  //   // const procedureName = 'spn_rec_hist_u_v02';
  //   // const queryParams = [
  //   //   params.gb,
  //   //   params.seq,
  //   //   params.projCd,
  //   //   params.uid,
  //   //   params.listenYn,
  //   //   params.loginUserId,
  //   //   // params.progPh,
  //   // ];
  //   // return await this.commonUtil.excuteProcedure(procedureName, queryParams);
  // }
}
