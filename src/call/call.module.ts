import { Module } from '@nestjs/common';
import { CallController } from './call.controller';
import { CallService } from './call.service';
import { CallRepository } from './call.repository';
import { CommonModule } from 'src/common/common.module';
import { FirebaseModule } from 'src/firebase/firebase.module';
import { RedisModule } from 'src/redis/redis.module';
import { ApiModule } from 'src/api/api.module';
import { UserService } from 'src/user/user.service';
import { UserModule } from 'src/user/user.module';
import { MultiMqttModule } from 'src/mqtt/mqtt.module';
import { RecordModule } from 'src/record/record.module';

@Module({
  imports:[CommonModule,FirebaseModule,RedisModule,ApiModule,UserModule,MultiMqttModule,RecordModule],
  controllers: [CallController],
  providers: [CallService,CallRepository]
})
export class CallModule {}
