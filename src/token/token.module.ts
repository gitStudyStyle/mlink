import { Module } from '@nestjs/common';
import { TokenController } from './token.controller';
import { TokenService } from './token.service';
import { CommonModule } from 'src/common/common.module';
import { RedisModule } from 'src/redis/redis.module';

@Module({
  imports:[CommonModule,RedisModule],
  controllers: [TokenController],
  providers: [TokenService]
})
export class TokenModule {}
