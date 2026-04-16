import { ApiProperty } from "@nestjs/swagger";
import { menuInfoDto } from "src/menu/menu.dto";

export class getUserInfoDto {
    @ApiProperty({description:'프로젝트코드',example:'MTM', required:true,default:'MTM'})
    projCd: string;
    @ApiProperty({description:'사용자 ID',example:'user123', required:true,default:'user123'})
    userId: string;
}

export class loginDto{
    @ApiProperty({description:'프로젝트코드',example:'MTM', required:true,default:'MTM'})
    projCd: string;
    @ApiProperty({description:'사용자 코드',example:'system', required:true,default:'system'})
    userCd: string;
    @ApiProperty({description:'사용자 PW',example:'test1234!', required:true,default:'test1234!'})
    userPs:string;
    @ApiProperty({description:'FCM Token',example:'testToken1234!@', required:true,default:'testToken1234!@'})
    fcmToken:string;
}
export class updateLoginDto{
    @ApiProperty({description:'프로젝트코드',example:'MTM', required:true,default:'MTM'})
    projCd: string;
    @ApiProperty({description:'사용자 코드',example:'system', required:true,default:'system'})
    userCd: string;
    @ApiProperty({description:'프로젝트코드',example:'MTM', required:true,default:'MTM'})
    mobileLoginYn: string;
}



export class userInfoDto{
     @ApiProperty({ example: 'MTM' }) 
     projCd: string
     @ApiProperty({ example: 'fcmToken1234' }) 
     fcmToken: string
     @ApiProperty({ example: 'MTM' }) 
     userCd: string
     @ApiProperty({ example: 'MTM' }) 
     userNm: string          
}

export class loginResponseDto{
    @ApiProperty({type:userInfoDto})
    userInfo:userInfoDto

    @ApiProperty({type:menuInfoDto,isArray:true})
    menuInfo:menuInfoDto[]
}


export class UpdateDto{
    @ApiProperty({description:'프로젝트코드',example:'MTM', required:true,default:'MTM'})
    projCd: string    
    @ApiProperty({description:'사용자ID',example:'사용자ID', required:true,default:'사용자ID'})
    userId: string
    @ApiProperty({description:'사용자코드',example:'사용자코드', required:true,default:'사용자코드'})
    userCd: string
}