import { INestApplication } from '@nestjs/common';
import { SwaggerModule, DocumentBuilder } from '@nestjs/swagger';
import { CommonResponseDto } from '../common.dto';
import { loginResponseDto } from 'src/user/user.dto';
import { menuInfoDto } from 'src/menu/menu.dto';
import { callHisResponseDto, processReponseDto, stateCheckResponseDto } from 'src/call/call.dto';
import { customerListResponseDto } from 'src/customer/customer.dto';
import { smsHistoryListResponseDto } from 'src/sms/sms.dto';
import { getRecordListResponseDto } from 'src/record/record.dto';

/**
 * ref : https://www.npmjs.com/package/@nestjs/swagger
 * @param app
 */
export function setupSwagger(app: INestApplication): void {
  const options = new DocumentBuilder()
    .setTitle('M Link Gate API')
    .setDescription('M Link Gate API DESCRIPTION')
    .setVersion('0.0.1')
    .addBearerAuth(
      {
        type: 'http',
        name: 'JWT',
        scheme: 'bearer',
        in: 'header',
      },
      'access-token',
    )
    .build();
  
  const extraDtos = [CommonResponseDto,loginResponseDto,menuInfoDto,callHisResponseDto,customerListResponseDto,processReponseDto,smsHistoryListResponseDto,stateCheckResponseDto,getRecordListResponseDto]
  const document = SwaggerModule.createDocument(app, options,{
    extraModels:extraDtos
  });
  SwaggerModule.setup('api-docs', app, document);
}
