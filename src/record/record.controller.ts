import {
  Bind,
  Body,
  Controller,
  Post,
  Req,
  UploadedFile,
  UploadedFiles,
  UseInterceptors,
} from '@nestjs/common';
import {
  ApiOperation,
  ApiTags,
  ApiHeaders,
  ApiHeader,
  ApiOkResponse,
  getSchemaPath,
  ApiConsumes,
} from '@nestjs/swagger';
import { RecordService } from './record.service';
import { getRecordListDto, getRecordListResponseDto, uploadRecordFileDto } from './record.dto';
import { FileInterceptor, FilesInterceptor } from '@nestjs/platform-express';
import { CommonResponseDto } from 'src/common/common.dto';
import { multerDiskOptions } from 'src/common/util/multer.options';

@ApiTags('녹취 API')
@Controller('/api/v1/record')
export class RecordController {
  constructor(private readonly recordService: RecordService) {}

  @Post('/list')
  @ApiOperation({summary: '녹취 리스트 조회',description: '녹취 데이터를 조회합니다.',})
  @ApiHeader({name: 'x-fcm-token',description: 'FCM 토큰',required: true,schema: { example: 'MTM||system2||testToken1234!@' },})
  @ApiOkResponse({description: '성공',schema: {allOf: [{ $ref: getSchemaPath(CommonResponseDto) },{properties: {data: { $ref: getSchemaPath(getRecordListResponseDto) },},},],},})
  async getRecordList(@Body() params: getRecordListDto,@Req() req) {
    return await this.recordService.recordList(params,req.redis.data);
  }

  @Post('/upload')
  @ApiOperation({summary: '녹취 파일 업로드',description: '녹취 파일을 업로드합니다.',})
  @ApiHeader({name: 'x-fcm-token',description: 'FCM 토큰',required: true,schema: { example: 'MTM||system2||testToken1234!@' },})
  @UseInterceptors(FileInterceptor('file',multerDiskOptions))
  @ApiConsumes('multipart/form-data')
  @ApiOkResponse({description: '성공',schema: {allOf: [{ $ref: getSchemaPath(CommonResponseDto) },],},})
  async uploadRecord(@UploadedFile() file,@Body() params: uploadRecordFileDto) {
    console.log('mimetype111==>', file.mimetype);
    return await this.recordService.uploadRecordFile(file, params);
  }
  
}
