import { ApiProperty } from "@nestjs/swagger";

export class GetMenuListDto{
    @ApiProperty({description:'프로젝트코드',example:'MTM', required:true,default:'MTM'})
    projCd: string;
    @ApiProperty({description:'사용자 코드',example:'system', required:true,default:'system@mtm'})
    userCd: string;

}

export class menuInfoDto{
    @ApiProperty({ example: '14196' ,description:'상위코드'}) 
    parentCd: string
    @ApiProperty({ example: '14198' ,description:'Omni 메뉴아이디'}) 
    menuCd: string
    @ApiProperty({ example: 'MO103000T' ,description:'MLink 메뉴아이디'}) 
    targetId: string
    @ApiProperty({ example: '1' ,description:'메뉴레벨'}) 
    level: string
    @ApiProperty({ example: 'http://localhost:3332/public/callMgmt.svg',description:'아이콘 경로' }) 
    program: string
    @ApiProperty({ example: '통화관리' ,description:'메뉴명'}) 
    menuNm: string
    @ApiProperty({ example: true ,description:'메인화면 배치여부'}) 
    mainFlag: boolean
     
}