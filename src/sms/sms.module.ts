import { Module } from '@nestjs/common';
import { SmsController } from './sms.controller';
import { SmsService } from './sms.service';
import { CommonModule } from 'src/common/common.module';
import { FirebaseService } from 'src/firebase/firebase.service';
import { SmsRepository } from './sms.repository';
import { ApiModule } from 'src/api/api.module';
import { CryptoService } from 'src/common/util/crypto.service';

@Module({
  imports: [CommonModule,ApiModule],
  controllers: [SmsController],
  providers: [SmsService,SmsRepository,FirebaseService,CryptoService]
})
export class SmsModule {}
