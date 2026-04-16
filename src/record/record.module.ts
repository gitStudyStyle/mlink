import { Module } from '@nestjs/common';
import { RecordService } from './record.service';
import { RecordController } from './record.controller';
import { RecordRepository } from './record.repository';
import { CommonModule } from 'src/common/common.module';
import { ApiModule } from 'src/api/api.module';
import { FileUtil } from 'src/common/util/FileUtil.util';

@Module({
  imports: [CommonModule, ApiModule],
  controllers: [RecordController],
  providers: [RecordService, RecordRepository,FileUtil],
  exports :[RecordRepository]
})
export class RecordModule {}
