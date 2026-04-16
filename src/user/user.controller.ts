import { Body, Controller, Get, Post, Req } from '@nestjs/common';
import { UserService } from './user.service';
import { ApiOkResponse, ApiOperation, ApiTags, getSchemaPath } from '@nestjs/swagger';
import { getUserInfoDto, loginDto, loginResponseDto, UpdateDto, updateLoginDto } from './user.dto';
import { CommonResponseDto } from 'src/common/common.dto';
import { Params } from 'nest-mqtt';

@Controller('/api/v1/user')
@ApiTags('User API')
export class UserController {
    constructor(
        private readonly userService: UserService
    ){}


    @Post('/login')
    @ApiOperation({summary:'사용자 로그인', description:'사용자를 로그인한다'})
    @ApiOkResponse({
        description:'성공',
        schema:{
            allOf:[{$ref:getSchemaPath(CommonResponseDto)},{properties:{data:{$ref:getSchemaPath(loginResponseDto)}}}]
        }
    })
    async login(@Body() params:loginDto){
        return await this.userService.login(params);
    }

    @Post('/updateLoginState')
    @ApiOperation({summary:'사용자 로그아웃', description:'사용자를 로그아웃한다'})
    @ApiOkResponse({
        description:'성공',
        schema:{
            allOf:[{$ref:getSchemaPath(CommonResponseDto)}]
        }
    })
    async updateLoginState(@Body() params:updateLoginDto,@Req() req){
        return await this.userService.updateLoginState(params,req.redis.data);
    }



    @Post('/update')
    @ApiOperation({summary:'사용자 정보변경', description:'사용자의 정보를 변경한다'})
    @ApiOkResponse({
        description:'성공',
        schema:{
            allOf:[{$ref:getSchemaPath(CommonResponseDto)}]
        }
    })
    async update(@Body() params:UpdateDto){
        return await this.userService.update(params)
    }

}
