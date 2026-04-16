import { Module } from '@nestjs/common';
import { UserController } from './user.controller';
import { UserService } from './user.service';
import { userRepository } from './user.repository';
import { CommonModule } from 'src/common/common.module';
import { CryptoService } from 'src/common/util/crypto.service';
import { RedisModule } from 'src/redis/redis.module';
import { MenuModule } from 'src/menu/menu.module';
import { ApiModule } from 'src/api/api.module';
import { MultiMqttModule } from 'src/mqtt/mqtt.module';
import { MosquittoModule } from 'src/mosquitto/mosquitto.module';

@Module({
  imports:[CommonModule,RedisModule,MenuModule,ApiModule,MosquittoModule],
  controllers: [UserController],
  providers: [UserService,userRepository,CryptoService],
  exports:[UserService]
})
export class UserModule {}
