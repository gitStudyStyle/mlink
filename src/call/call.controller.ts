import { Body, Controller, Get, Post, Query, Req } from '@nestjs/common';
import { ApiHeader, ApiOkResponse, ApiOperation, ApiTags, getSchemaPath } from '@nestjs/swagger';
import { CallService } from './call.service';
import { afterProcessDto, beforProcessDto, callHisResponseDto, getCallHisDto, processReponseDto, stateCheckDto, stateCheckResponseDto, } from './call.dto';
import { CommonResponseDto } from 'src/common/common.dto';

@Controller('/api/v1/call')
@ApiTags('CALL API')
export class CallController {
    constructor(
        private readonly callService:CallService
    ){}

    @Post('/getCallHis')
    @ApiHeader({name: 'x-fcm-token',description: 'FCM 토큰',required: true,schema:{example:"MTM||system2||testToken1234!@"}})
    @ApiOperation({summary:'통화이력 조회',description:'통화이력을 조회한다'})
    @ApiOkResponse({
        description:'성공',
        schema:{
            allOf:[{$ref:getSchemaPath(CommonResponseDto)},{properties:{data:{$ref:getSchemaPath(callHisResponseDto)}}}]
        }
    })
    async getCallHis(@Body() params:getCallHisDto,@Req() req){
        const redisData = req.redis.data
        return this.callService.getCallHis(params,redisData)
    }

    @Get('/userEvent')
    @ApiHeader({name: 'x-fcm-token',description: 'FCM 토큰',required: true,schema:{example:"MTM||system2||testToken1234!@"}})
    @ApiOperation({summary:'사용자 전화 이벤트',description:'사용자 전화 이벤트를 처리한다'})
    async userEvent(@Query() params:any,@Req() req){
        return this.callService.userEvent(req.redis.data,params)
    }



    @Post('/bfProcess')
    @ApiHeader({name: 'x-fcm-token',description: 'FCM 토큰',required: true,schema:{example:"MTM||system2||testToken1234!@"}})
    @ApiOperation({summary:'통화 전 데이터 처리',description:'통화가 시작 됨과 동시에 데에터를 전달 받는다'})
    @ApiOkResponse({description:'성공',schema:{allOf:[{$ref:getSchemaPath(CommonResponseDto)},{properties:{data:{$ref:getSchemaPath(processReponseDto)}}}]}})
    async beforProcess(@Body() params:beforProcessDto){
        return this.callService.beforProcess(params)
    }


    @Post('/afProcess')
    @ApiHeader({name: 'x-fcm-token',description: 'FCM 토큰',required: true,schema:{example:"MTM||system2||testToken1234!@"}})
    @ApiOperation({summary:'통화 후 데이터 처리',description:'통화가 끝남 과 동시에 데에터를 전달 받는다'})
    @ApiOkResponse({description:'성공',schema:{allOf:[{$ref:getSchemaPath(CommonResponseDto)},{properties:{data:{$ref:getSchemaPath(processReponseDto)}}}]}})
    async afterProcess(@Body() params:afterProcessDto,@Req() req){
        const redisData = req.redis.data
        return this.callService.afterProcess(params,redisData)
    }

    @Post('/stateCheck')
    @ApiHeader({name: 'x-fcm-token',description: 'FCM 토큰',required: true,schema:{example:"MTM||system2||testToken1234!@"}})
    @ApiOperation({summary:'사용자 상태체크',description:'통화전 상태 체크를 한다'})
    @ApiOkResponse({description:'성공',schema:{allOf:[{$ref:getSchemaPath(CommonResponseDto)},{properties:{data:{$ref:getSchemaPath(stateCheckResponseDto)}}}]}})
    async stateCheck(@Body() params:stateCheckDto, @Req() req){
        const redisData = req.redis.data
        return this.callService.stateCheck(params,redisData)
    }

    @Get('/agentStateCheck')
    @ApiHeader({name: 'x-fcm-token',description: 'FCM 토큰',required: true,schema:{example:"MTM||system2||testToken1234!@"}})
    @ApiOperation({summary:'에이전트 상태체크',description:'에이전트 상태 체크를 한다'})
    @ApiOkResponse({description:'성공',schema:{allOf:[{$ref:getSchemaPath(CommonResponseDto)},{properties:{data:{$ref:getSchemaPath(stateCheckResponseDto)}}}]}})
    async agentStateCheck( @Req() req){
        const redisData = req.redis.data
        return this.callService.agentCheck(redisData)
    }

    @Post('/callLogUpdate')
    @ApiHeader({name: 'x-fcm-token',description: 'FCM 토큰',required: true,schema:{example:"MTM||system2||testToken1234!@"}})
    @ApiOperation({summary:'통화 로그 업데이트',description:'통화 로그를 업데이트 한다'})
    async callLogUpdate(@Body() params:any,@Req() req){
        const redisData = req.redis.data
        return this.callService.callLogUpdate(params,redisData)
    }

    

    

}
