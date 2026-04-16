import { ApiProperty } from "@nestjs/swagger";
import { Expose } from "class-transformer";

export class sendSMSDto {
    @ApiProperty({ description: '프로젝트 코드', example: 'MTM', required: true, default: 'MTM' })        
    projCd: string;
    @ApiProperty({ description: '채널(Mobile,Web)', example: 'Mobile', required: true, default: 'Mobile' })        
    sendChannel: string;
    // @ApiProperty({ description: '이력 시퀀스', example: '0', required: false, default: '0'})        
    // id: string;
    @ApiProperty({ description: '발신:O,수신:I', example: 'O', required: true, default: 'O'})        
    ioFlag: string;
    @ApiProperty({ description: '발송유형(SMS,LMS,MMS)', example: 'SMS', required: true, default: 'SMS' })
    type: string; 
    @ApiProperty({ description: '제목', example: '', required: false, default: '' })
    subject: string; 
    @ApiProperty({ description: '메시지내용', example: '메시지입니다', required: true, default: '메시지입니다' })
    message: string; 
    @ApiProperty({ description: '파일', example: '메시지입니다', required: false, default: '메시지입니다',type:'string',format:'binary' })
    file: string; 
    @ApiProperty({ description: '발송상태(발송중:0,발송완료:1)', example: '0', required: true, default: '0' })
    status: string; 
    @ApiProperty({ description: '수신번호', example: '01012345678', required: true, default: '01012345678' })
    destNumber: string;
    @ApiProperty({ description: '빌신번호', example: '01011112222', required: true, default: '01011112222' })
    sendNumber: string;
    @ApiProperty({ description: '발송자ID(Mlink 호출 시:mlink )', example: 'system', required: true, default: 'system' })        
    senderId: string;
    @ApiProperty({ description: '템플릿코드(미사용)', example: '', required: false, default: '' })        
    templateCode: string;
    @ApiProperty({ description: '발송코드(미사용)', example: '', required: false, default: '' })        
    senderKey: string;
    @ApiProperty({ description: '국가코드(미사용)', example: '', required: false, default: '' })        
    nationCode: string;
    
}

export class smsHistoryDto {
    @ApiProperty({ description: '프로젝트코드', example: 'MTM', required: true, default: 'MTM' })        
    projCd: string;    
    @ApiProperty({ description: '팀코드', example: '', required: false, default: '' })        
    teamCd: string;
    @ApiProperty({ description: '발송자CODE', example: 'system', required: false, default: 'system' })        
    userCd: string;
    @ApiProperty({ description: '조회시작일', example: '2025-08-01', required: true, default: '2025-08-01' })        
    startDate: string;
    @ApiProperty({ description: '조회종료일', example: '2025-08-31', required: true, default: '2025-08-01' })        
    endtDate: string;
    @ApiProperty({ description: '발송유형', example: 'SMS', required: false, default: 'SMS' })        
    type: string;
    @ApiProperty({ description: '수신전화번호', example: '01011112222', required: false, default: '01011112222' })        
    destPhone: string;
    @ApiProperty({ description: '발신전화번호', example: '01012345678', required: false, default: '01012345678' })        
    sendPhone: string;
    @ApiProperty({ description: '페이지번호', example: '0', required: false, default: '0' })        
    pageNo: string;
    @ApiProperty({ description: '발송유형', example: '10', required: false, default: '10' })        
    pageRow: string;

}

export class smsHistoryListDto{
    @ApiProperty({ description: '프로젝트코드', example: 'MTM', required: true, default: 'MTM' })       
    @Expose() 
    projCd: string;    
    @ApiProperty({ description: '전송일시', example: '2025-09-03 13:13:00', default: '2025-09-03 13:13:00' })        
    @Expose()
    sendTime: string;    
    @ApiProperty({ description: '발신번호', example: '0212341234', default: '0212341234' })        
    @Expose()
    sendNumber: string;    
    @ApiProperty({ description: '수신번호', example: '01011112222', default: '01011112222' })        
    @Expose()
    destNumber: string;    
    @ApiProperty({ description: '메시지 유형(SMS,LMS,MMS)', example: 'SMS', default: 'SMS' })        
    @Expose()
    msgType: string;    
    @ApiProperty({ description: '제목', example: '제목입니다.', default: '제목입니다.' })        
    @Expose()
    subject: string;    
    @ApiProperty({ description: '내용', example: '내용입니다.', default: '내용입니다.' })        
    @Expose()
    msg: string;    
    @ApiProperty({ description: '발송상태', example: '성공', default: '성공' })        
    @Expose()
    status: string;    
    @ApiProperty({ description: '발송자명', example: '테스트', default: '테스트' })        
    @Expose()
    senderNm: string;    
}

export class smsHistoryListResponseDto{
    @ApiProperty({type:smsHistoryListDto,isArray:true})
    list:smsHistoryListDto[]
    @ApiProperty({description:'페이지 번호',example:0})
    pageNo:number
    @ApiProperty({description:'페이지 당 행수',example:10})
    pageRow:number
    @ApiProperty({description:'전체 건수',example:100})
    totalRows:number
    @ApiProperty({description:'전체 페이지 수',example:10})
    totalPages:number
}
