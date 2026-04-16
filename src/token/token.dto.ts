import { ApiProperty } from "@nestjs/swagger"
import { IsOptional } from "class-validator"

export class tokenCheckRequestDto  {
    @ApiProperty({description: '프로젝트코드',example: 'MBA',required: true,default: 'MBA'})
    projCd:string
    @ApiProperty({description: '사용자코드',example: 'system',required: true,default: 'system'})
    userCd:string
    @ApiProperty({description: 'FCM 토큰',example: 'MBA||system||',required: true,default: 'MTM||system2||'})
    fcmToken:string
    @ApiProperty({description: '요청시간',example: '2026-01-13 00:00:00',required: false,default: '2026-01-13 00:00:00'})
    time:string
}

export class tokenCheckResponseDto{
    @ApiProperty({description: 'FCM 토큰상태',example: 'expired | valid ',required: true,default: 'expired'})
    state:string
    @ApiProperty({description: '요청시간',example: '2026-01-13 00:00:00',required: false,default: '2026-01-13 00:00:00'})
    @IsOptional()
    time:string
}