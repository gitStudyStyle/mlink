import { ApiProperty } from '@nestjs/swagger';
import { Expose, Exclude } from 'class-transformer';

export class getCallHisDto {
  @ApiProperty({
    description: '프로젝트코드',
    example: 'MTM',
    required: true,
    default: 'MTM',
  })
  projCd: string;
  @ApiProperty({
    description: '사용자 코드',
    example: 'system',
    required: true,
    default: 'system',
  })
  userCd: string;
  @ApiProperty({
    description: '고객 이름',
    example: '백송희',
    required: false,
    default: '백송희',
  })
  custNm: string;
  @ApiProperty({
    description: '전화번호',
    example: '01094796117',
    required: false,
    default: '01094796117',
  })
  phone: string;
  @ApiProperty({
    description: '조회시작일',
    example: '20250801',
    required: false,
    default: '20250801',
  })
  fromDt: string;
  @ApiProperty({
    description: '조회종료일',
    example: '20250930',
    required: false,
    default: '20250831',
  })
  toDt: string;
  @ApiProperty({
    description: '페이지번호',
    example: 0,
    required: false,
    default: 0,
  })
  pageNo: number;
  @ApiProperty({
    description: '조회건수',
    example: 10,
    required: false,
    default: 10,
  })
  pageRow: number;
}

// export class userEventDto{
//     @ApiProperty({description:'유형',enum:['dial','acceptring','endcall']})
//     type: string;
//     @ApiProperty({description:'발신번호',example:'01022223333', required:true,default:'01022223333'})
//     myNumber: string;
//     @ApiProperty({description:'발신번호',example:'01011112222', required:true,default:'01011112222'})
//     customerNumber: string;
// }

export class callHisListDto {
  @ApiProperty({ example: 'MTM', description: '프로젝트코드' })
  @Expose()
  projCd: string;
  @ApiProperty({ example: '12619701', description: '상담이력KEY' })
  @Expose()
  callSeq: string;
  @ApiProperty({ example: 'I', description: 'I:인바운드,O:아웃바운드' })
  @Expose()
  ioDivi: string;
  @ApiProperty({ example: '20250811134023', description: '조회시작일' })
  @Expose()
  callStartDate: string;
  @ApiProperty({ example: '20250811134023', description: '조회종료일' })
  @Expose()
  callEndDate: string;
  @ApiProperty({ example: 'system', description: '통화상담사코드' })
  @Expose()
  userCd: string;
  @ApiProperty({ example: '시스템관리자', description: '통화상담사명' })
  @Expose()
  userNm: string;
  @ApiProperty({ example: '01011112222', description: '통화번호' })
  @Expose()
  phone: string;
  @ApiProperty({ example: '197813', description: 'Omni 고객번호' })
  @Expose()
  custId: string;
  @ApiProperty({ example: 'MTM', description: '녹취키' })
  @Expose()
  uid: string;
  @ApiProperty({ example: '테스트 상담입니다.', description: '상담메모' })
  @Expose()
  memo: string;
}

export class callHisResponseDto {
  @ApiProperty({ type: callHisListDto, isArray: true })
  list: callHisListDto[];
  @ApiProperty({ description: '페이지 번호', example: 0 })
  pageNo: number;
  @ApiProperty({ description: '페이지 당 행수', example: 10 })
  pageRow: number;
  @ApiProperty({ description: '전체 건수', example: 100 })
  totalRows: number;
  @ApiProperty({ description: '전체 페이지 수', example: 10 })
  totalPages: number;
}

export class stateCheckDto {
  @ApiProperty({
    description: '프로젝트코드',
    example: 'MTM',
    required: true,
    default: 'MTM',
  })
  projCd: string;
  @ApiProperty({
    description: '사용자 코드',
    example: 'system',
    required: true,
    default: 'system',
  })
  userCd: string;
  @ApiProperty({
    description: '호출구분',
    example: 'beforProcess',
    required: false,
    default: '',
  })
  div: string;
  @ApiProperty({
    description: '호출시간',
    example: '',
    required: false,
    default: '',
  })
  time: string;



}
export class agentStateDto{
  @ApiProperty({ description: '에이전트 상태', example: true })
  agentState: boolean;
} 

export class stateDto{
  @ApiProperty({ description: '사용자 상태', example: true })
  state: boolean;
  @ApiProperty({ description: '에이전트 상태', example: true })
  agentState: boolean;
}


export class stateCheckResponseDto {
  @ApiProperty({ type: stateDto, description: '상태 정보' })
  data: stateDto;
}

export class beforProcessDto {
  @ApiProperty({
    description: '프로젝트코드',
    example: 'MTM',
    required: true,
    default: 'MTM',
  })
  projCd: string;
  @ApiProperty({
    description: '사용자 코드',
    example: 'system',
    required: true,
    default: 'system',
  })
  userCd: string;
  @ApiProperty({
    description: '사용자 전화번호',
    example: '01011112222',
    required: true,
    default: '01011112222',
  })
  myTelNo: string;
  @ApiProperty({
    description: '고객 전화번호',
    example: '01012345678',
    required: true,
    default: '01012345678',
  })
  custTelNo: string;
  @ApiProperty({
    description: '고유키값',
    example: 'call idx',
    required: true,
    default: '12345',
  })
  idx: string;
  @ApiProperty({
    description: '전화유형(Inbound/Oubound)',
    example: 'Inbound',
    required: true,
    default: 'Inbound',
  })
  type: string;
  @ApiProperty({
    description: '상태(Ring/Connect)',
    example: 'Ring',
    required: true,
    default: 'Ring',
  })
  state: string;
  @ApiProperty({
    description: '생성일시',
    example: '2025-08-30 13:30:00',
    required: true,
    default: '2025-08-30 13:30:00',
  })
  createdAt: string;
}
export class afterProcessDto {
  @ApiProperty({
    description: '프로젝트코드',
    example: 'MTM',
    required: true,
    default: 'MTM',
  })
  projCd: string;
  @ApiProperty({
    description: '사용자 코드',
    example: 'system',
    required: true,
    default: 'system',
  })
  userCd: string;
  @ApiProperty({
    description: '사용자 전화번호',
    example: '01011112222',
    required: true,
    default: '01011112222',
  })
  myTelNo: string;
  @ApiProperty({
    description: '고객 전화번호',
    example: '01012345678',
    required: true,
    default: '01012345678',
  })
  custTelNo: string;
  @ApiProperty({
    description: '고유키값',
    example: 'call idx',
    required: true,
    default: '12345',
  })
  idx: string;
  @ApiProperty({
    description: '전화유형(Inbound/Outbound)',
    example: 'Inbound',
    required: true,
    default: 'Inbound',
  })
  type: string;
  @ApiProperty({
    description: 'IPCC녹취 키',
    example: '123456789.0',
    required: true,
    default: '123456789.0',
  })
  uid: string;
  @ApiProperty({
    description:
      '통화가 끊어지기 전 상태(Ring(연결되지 않음)/Connect(통화연결))',
    example: 'Connect',
    required: true,
    default: 'Connect',
  })
  state: string;
  @ApiProperty({
    description: '수정일시',
    example: '2025-08-30 13:30:00',
    required: true,
    default: '2025-08-30 13:30:00',
  })
  updatedAt: string;
}

export class processReponseDto {
  @ApiProperty({
    description: 'IPCC 키 정보',
    example: '1234567890.0',
    default: '1234567890.0',
  })
  uid: string;
}
