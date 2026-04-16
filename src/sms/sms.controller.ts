import { Body, Controller, Post, UploadedFiles, UseInterceptors } from '@nestjs/common';
import { SmsService } from './sms.service';
import { ApiConsumes, ApiHeader, ApiOkResponse, ApiOperation, ApiTags, getSchemaPath } from '@nestjs/swagger';
import { sendSMSDto, smsHistoryDto, smsHistoryListDto, smsHistoryListResponseDto } from './sms.dto';
import { FileInterceptor, FilesInterceptor } from '@nestjs/platform-express';
import { CommonResponseDto } from 'src/common/common.dto';

@Controller('/api/v1/sms')
@ApiTags('SMS API')
export class SmsController {
    constructor(
        private readonly smsService: SmsService
    ){}

    @Post('/send')
    @ApiHeader({name: 'x-fcm-token',description: 'FCM 토큰',required: true,schema:{example:"MTM||system2||testToken1234!@"}})
    @ApiOperation({summary:'문자발송', description:'문자를 발송한다'})
    @UseInterceptors(FilesInterceptor('file'))
    @ApiConsumes('multipart/form-data')
    @ApiOkResponse({description:'성공',schema:{allOf:[{$ref:getSchemaPath(CommonResponseDto)}]}})
    async send(@UploadedFiles() files,@Body() params: sendSMSDto) {
        return await this.smsService.send(files,params)
    }

    @Post('/getHistory')
    @ApiHeader({name: 'x-fcm-token',description: 'FCM 토큰',required: true,schema:{example:"MTM||system2||testToken1234!@"}})
    @ApiOperation({summary:'문자발송이력조회', description:'문자를 발송 이력을 조회한다'})
    @ApiOkResponse({description:'성공',schema:{allOf:[{$ref:getSchemaPath(CommonResponseDto)},{properties:{data:{$ref:getSchemaPath(smsHistoryListResponseDto)}}}]}})
    async history(@Body() params: smsHistoryDto) {
        return await this.smsService.getHistory(params)
    }
}
