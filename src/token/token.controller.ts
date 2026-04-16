import { Body, Controller, Post } from '@nestjs/common';
import { TokenService } from './token.service';
import { ApiOkResponse, ApiOperation, ApiTags, getSchemaPath } from '@nestjs/swagger';
import { CommonResponseDto } from 'src/common/common.dto';
import { tokenCheckRequestDto, tokenCheckResponseDto } from './token.dto';

@Controller('/api/v1/token')
@ApiTags('Token API')
export class TokenController {
    constructor(
        private readonly tokenService:TokenService
    ){}

    @Post('/check')
    @ApiOperation({summary:'토큰상태체크',description:'토큰 상태를 체크한다'})
    @ApiOkResponse({description:'성공',schema:{allOf:[{$ref:getSchemaPath(CommonResponseDto)},{properties:{data:{$ref:getSchemaPath(tokenCheckResponseDto)}}}]}})
    async tokenCheck(@Body() params:tokenCheckRequestDto){
        return await this.tokenService.tokenCheck(params);
    }

    @Post('/update')
    @ApiOperation({summary:'토큰변경',description:'토큰을 변경한다'})
    @ApiOkResponse({description:'성공',schema:{allOf:[{$ref:getSchemaPath(CommonResponseDto)},{properties:{data:{$ref:getSchemaPath(tokenCheckResponseDto)}}}]}})
    async tokenUpdate(@Body() params:tokenCheckRequestDto){
        return await this.tokenService.tokenUpdate(params);
    }
    @Post('/timeout')
    @ApiOperation({summary:'토큰상태타임아웃건 로그적재',description:'토큰상태타임아웃건 로그적재 한다'})
    @ApiOkResponse({description:'성공',schema:{allOf:[{$ref:getSchemaPath(CommonResponseDto)},{properties:{data:{$ref:getSchemaPath(tokenCheckResponseDto)}}}]}})
    async tokenTimeout(@Body() params:tokenCheckRequestDto){
        return await this.tokenService.tokenTimeout(params);
    }
}
