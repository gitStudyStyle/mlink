import { Injectable } from '@nestjs/common';
import { CustomerRepository } from './customer.repository';
import { LogService } from 'src/common/util/log.service';
import { CommonUtil } from 'src/common/util/commonUtil';
import { ApiService } from 'src/api/api.service';
import { customerListDto, getCustInfoDto } from './customer.dto';
import { plainToInstance } from 'class-transformer';

@Injectable()
export class CustomerService {
  private readonly _class = '[CustomerService]';
  // private readonly sleep = (ms: number) =>
  //   new Promise(resolve => setTimeout(resolve, ms));
  constructor(
    private readonly custRepository: CustomerRepository,
    private readonly logService: LogService,
    private readonly commonUtil: CommonUtil,
    private readonly apiService: ApiService,
  ) {}

  async list(params,redisData) {
    let defaultLog = `${this._class}[info]`;
    let resData = {
      code: 'OK',
      message: await this.commonUtil.fillTemplate('pass', ['조회']),
      data: {} as any,
    };
    try {
      params.userId = redisData.userId
      const response:any = await this.custRepository.getCustInfo(params);
      if (response.code !== 'OK') {
        resData.code = 'NG';
        resData.message = response.message
      }else{
        const pageInfo= ["pageNo","pageRow","totalRows","totalPages"].some(k => k in response)? (({pageNo, pageRow, totalRows, totalPages}) => ({pageNo, pageRow, totalRows, totalPages}))(response): {};
        let list = plainToInstance(customerListDto,response.data,{excludeExtraneousValues:true})
        resData.data = {list,...pageInfo}
        
      }

    } catch (error) {
      const logText = `${defaultLog}[ERROR] : ${error.message}`;
      await this.logService.write(logText, 'ERROR');
      resData.code = 'ERROR';
      resData.message = await this.commonUtil.fillTemplate('fail', [
        '고객정보',
      ]);
    }

    return resData;
  }
}
