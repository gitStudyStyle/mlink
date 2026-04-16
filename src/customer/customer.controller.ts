import { Body, Controller, Post, Headers, Req } from '@nestjs/common';
import { CustomerService } from './customer.service';
import { ApiOperation, ApiTags, ApiHeaders, ApiOkResponse, getSchemaPath, ApiHeader } from '@nestjs/swagger';
import { customerListResponseDto, getCustInfoDto } from './customer.dto';
import { CommonResponseDto } from 'src/common/common.dto';

@Controller('/api/v1/customer')
@ApiTags('Customer API')
export class CustomerController {
  constructor(private readonly customerService: CustomerService) {}

  @Post('/list')
  @ApiOperation({summary: '고객정보',description: '고객정보를 조회한다'})
  @ApiHeader({name: 'x-fcm-token',description: 'FCM 토큰',required: true,schema:{example:"MTM||system2||testToken1234!@"}})
  @ApiOkResponse({
    description:'성공',
    schema:{
        allOf:[{$ref:getSchemaPath(CommonResponseDto)},{properties:{data:{$ref:getSchemaPath(customerListResponseDto)}}}]
    }
  })
  async list(@Body() params: getCustInfoDto,@Req() req) {
    const redisData = req.redis.data
    return await this.customerService.list(params,redisData);
  }

  
}
