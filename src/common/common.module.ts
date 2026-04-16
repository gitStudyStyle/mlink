import { Module } from '@nestjs/common';
import { DbserviceService } from './util/dbservice';
import { CryptoService } from './util/crypto.service';
import { HttpModule } from '@nestjs/axios';
import { EcommerceUtilService } from './util/ecommerce.util';
import { Conventionsservice } from './util/conventions.service';
import { LogService } from './util/log.service';
import { CommonUtil } from './util/commonUtil';
import { FileUtil } from './util/FileUtil.util';

@Module({
  imports: [CryptoService, HttpModule],
  providers: [
    EcommerceUtilService,
    DbserviceService,
    Conventionsservice,
    LogService,
    CommonUtil,
    FileUtil
  ],
  exports: [
    CryptoService,
    EcommerceUtilService,
    DbserviceService,
    Conventionsservice,
    LogService,
    CommonUtil,
    FileUtil
  ],
})
export class CommonModule {}
