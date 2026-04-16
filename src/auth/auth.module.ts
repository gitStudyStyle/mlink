import { Module } from '@nestjs/common';
import { PassportModule } from '@nestjs/passport';
import { AuthController } from './auth.controller';
import { AuthService } from './auth.service';
import { HeaderApiKeyStrategy } from './strategy/auth.header.apikey.strategy';
import { RedisModule } from 'src/redis/redis.module';
import { UserService } from 'src/user/user.service';
import { UserModule } from 'src/user/user.module';

@Module({
  imports:[PassportModule,RedisModule,UserModule],
  controllers: [AuthController],
  providers: [AuthService,HeaderApiKeyStrategy]
})
export class AuthModule {}
