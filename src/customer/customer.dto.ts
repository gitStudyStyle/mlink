import { ApiProperty } from '@nestjs/swagger';
import { Expose } from 'class-transformer';

export class getCustInfoDto {
  @ApiProperty({ description: '프로젝트 코드', example: 'MTM', required: true })
  projCd: string;

  @ApiProperty({ description: '몰 ID', example: 'MTM', required: false })
  mallId?: string;

  @ApiProperty({
    description: '전화번호',
    example: '',
    required: false,
  })
  phone?: string;

  @ApiProperty({
    description: '이메일',
    example: '',
    required: false,
  })
  email?: string;

  @ApiProperty({ description: '고객명', example: '', required: false })
  name?: string;

  @ApiProperty({
    description: '생년월일',
    example: '',
    required: false,
  })
  birth?: string;

  @ApiProperty({
    description: '고객사 ID',
    example: '',
    required: false,
  })
  customerId?: string;

  @ApiProperty({
    description: '관리자 ID',
    example: '',
    required: false,
  })
  adminId?: string;

  @ApiProperty({ description: 'UKEY', example: '', required: false })
  ukey?: string;

  @ApiProperty({ description: '고객 ID', example: '', required: false })
  custId?: string;

  @ApiProperty({
    description: '로그인 사용자 ID',
    example: 'system',
    required: true,
  })
  loginUserId: string;

  @ApiProperty({
    description: '프로그램 경로',
    example: '',
    required: false,
  })
  progPh?: string;

  @ApiProperty({description:'페이지 번호',example:"0",required:true,default:"0"})
  pageNo: string;
  @ApiProperty({description:'리스트 갯수',example:"10",required:true,default:"10"})
  pageRow: string;
}

export class customerListDto{
  @ApiProperty({ example: '1234',description:'Omni고객번호' }) 
  @Expose()
  custId:string
  @ApiProperty({ example: '테스트고객',description:'고객명' }) 
  @Expose()
  name:string
  @ApiProperty({ example: '01011112222',description:'전화번호' }) 
  @Expose()
  phone:string
  @ApiProperty({ example: '',description:'기타번호' }) 
  @Expose()
  etcPhone:string
  @ApiProperty({ example: '',description:'최종상담유형' }) 
  @Expose()
  lastCallResName:string
  @ApiProperty({ example: '20250902132010',description:'최종통화일시(YYYYMMDDHH24MMSS)' }) 
  @Expose()
  lastCallDate:string
  @ApiProperty({ example: '테스트고객메모 입니다.',description:'고객메모' }) 
  @Expose()
  customerMemo:string  
}


export class customerListResponseDto{
  @ApiProperty({type:customerListDto,isArray:true})
  list:customerListDto[]
  @ApiProperty({description:'페이지 번호',example:0})
  pageNo:number
  @ApiProperty({description:'페이지 당 행수',example:10})
  pageRow:number
  @ApiProperty({description:'전체 건수',example:100})
  totalRows:number
  @ApiProperty({description:'전체 페이지 수',example:10})
  totalPages:number
}
