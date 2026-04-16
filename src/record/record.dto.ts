// src/modules/record/record.dto.ts
import { ApiProperty } from '@nestjs/swagger';
import { Expose, Exclude } from 'class-transformer';

export class getRecordListDto {

  @ApiProperty({ description: '프로젝트 코드', example: 'MTM' })
  projCd: string;
  @ApiProperty({ description: '상담원 ID', required: false, example: '' })
  counsId?: string;

  @ApiProperty({ description: '페이지 번호', example: 0 })
  pageNo: number;

  @ApiProperty({ description: '페이지 크기', example: 50 })
  pageRow: number;
}
export class uploadRecordFileDto {

  @ApiProperty({ description: '프로젝트 코드', required: true, example: 'MTM' })
  projCd: string;

  @ApiProperty({ description: 'UID', required: true, example: 'UID20240901' })
  uid: string;

  @ApiProperty({ description: '모바일 녹취파일명', required: true, example: 'UID20240901' })
  recFileNm: string;

  @ApiProperty({ description: '모바일 녹취파일명', required: true, example: 'UID20240901' })
  uploadPath: string;

  @ApiProperty({type: 'string',format: 'binary',required: true,isArray: true,description: '업로드할 파일 리스트'})
  files: any;
}
export class recordListDto {
  @ApiProperty({ example: 'MTM', description: '프로젝트코드' })
  @Expose()
  projCd: string;

  @ApiProperty({ example: '1234123123123', description: '녹취키' })
  @Expose()
  uid: string;

  @ApiProperty({ example: '01097723004_251121_145408.m4a', description: '단말기녹취파일명' })
  @Expose()
  recFileNm: string;

  @ApiProperty({ example: 'N', description: '업로드 여부(Y,N)' })
  @Expose()
  uploadFlag: string;

  @ApiProperty({ example: '/home/aicc/Rec/1/20251121/14', description: '업로드경로' })
  @Expose()
  uploadPath: string;
  
}
export class getRecordListResponseDto {
  @ApiProperty({ type: recordListDto, isArray: true })
  list: recordListDto[];
  @ApiProperty({ description: '페이지 번호', example: 0 })
  pageNo: number;
  @ApiProperty({ description: '페이지 당 행수', example: 10 })
  pageRow: number;
  @ApiProperty({ description: '전체 건수', example: 100 })
  totalRows: number;
  @ApiProperty({ description: '전체 페이지 수', example: 10 })
  totalPages: number;
}


