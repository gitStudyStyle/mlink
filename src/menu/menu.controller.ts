import { Body, Controller, Post } from '@nestjs/common';
import { MenuService } from './menu.service';
import { ApiHeader, ApiOperation, ApiTags } from '@nestjs/swagger';
import { GetMenuListDto } from './menu.dto';

@Controller('/api/v1/menu')
@ApiTags('메뉴관리 API')
export class MenuController {
    constructor(
        private readonly menuService:MenuService,
        private readonly logService:MenuService

    ){}


    @Post('/getMenuList')
    @ApiHeader({name: 'x-fcm-token',description: 'FCM 토큰',required: true,})
    @ApiOperation({summary: '메뉴 목록 조회 API', description: '메뉴 목록을 조회합니다.'})
    async getMenuList(@Body() params: GetMenuListDto) {
        return this.menuService.getMenuList(params);
    }
}
