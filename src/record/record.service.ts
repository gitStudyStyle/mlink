import { Injectable } from '@nestjs/common';
import { RecordRepository } from './record.repository';
import { getRecordListDto, recordListDto } from './record.dto';
import { LogService } from 'src/common/util/log.service';
import { CommonUtil } from 'src/common/util/commonUtil';
import { ApiService } from 'src/api/api.service';
import * as _ from 'lodash';
import FormData from 'form-data';
import fs, { read } from 'fs';
import { plainToInstance } from 'class-transformer';
import * as path from 'path';
import {Client} from 'basic-ftp'
import { FileUtil } from 'src/common/util/FileUtil.util';
import { cli } from 'winston/lib/winston/config';
import  SftpClient  from 'ssh2-sftp-client';
import { hostname } from 'os';
import { ConfigService } from '@nestjs/config';



@Injectable()
export class RecordService {
  private readonly _class = '[RecordService]';
  constructor(
    private readonly recordRepository: RecordRepository,
    private readonly logService: LogService,
    private readonly commonUtil: CommonUtil,
    private readonly apiService: ApiService,
    private readonly fileUtil : FileUtil,
    private readonly configService:ConfigService
  ) {}

  //녹취리스트 조회
  async recordList(params: getRecordListDto,redisData) {
    let defaultLog = `${this._class}[info]`;
    const resData = {
      code: 'OK',
      message: await this.commonUtil.fillTemplate('pass', ['조회']),
      data: {} as any,
    };
    params.counsId = redisData.userId
    try {
      const response: any = await this.recordRepository.getRecordList(params);
      if (response.resCode !== 'OK') {
        resData.code = 'NG';
        resData.message = response.message;
      } else {
        const pageInfo = ['pageNo', 'pageRow', 'totalRows', 'totalPages'].some(
          (k) => k in response,
        )
          ? (({ pageNo, pageRow, totalRows, totalPages }) => ({
              pageNo,
              pageRow,
              totalRows,
              totalPages,
            }))(response)
          : {};
        const list = plainToInstance(recordListDto, response.data, {excludeExtraneousValues: true,});
        resData.data = { list, ...pageInfo };
      }
    } catch (error) {
      const logText = `${defaultLog}[ERROR] : ${JSON.stringify(error)}`;
      await this.logService.write(logText, 'ERROR');
      resData.code = 'NG';
      resData.message = await this.commonUtil.fillTemplate('fail', [
        '녹취리스트',
      ]);
    }

    return resData;
  }

  async uploadRecordFile(file, params) {
    let defaultLog = `${this._class}[uploadRecordFile]`;
    let logText
    const resData = {
      code: 'OK',
      message: await this.commonUtil.fillTemplate('pass', ['녹취 업로드'])
    };
    
    try {
      const selectParams = {
        table:'project_m',
        type:'select',
        whereParams:[['proj_cd',params.projCd]],
        setFields:[`fn_enc_dec('dec',rec_ftp_account) as account`,`fn_enc_dec('dec',rec_ftp_password) as password`],
        setValues:[]
      }
      let ftpInfo:any = await this.commonUtil.executeQuery(selectParams)
      ftpInfo = ftpInfo.data
      if(file){
        const originPath = file.path
        const dir = path.dirname(originPath)
        const targetFilePath = path.join(dir,`${params.uid}.wav`)
        const convertResult = await this.fileUtil.toWav(originPath,targetFilePath)
        if(!convertResult){
          logText = `${defaultLog}[ERROR][File convert failed]`
          await this.logService.write(logText,'ERROR')
        }else{
          const fileUploadResponse = await this.uploadFtp(targetFilePath,params.uploadPath,`${params.uid}.wav`,ftpInfo,params.projCd)
          if(fileUploadResponse.code !== 'OK'){
            logText = `${defaultLog}[ERROR][File upload failed][${fileUploadResponse.message}]`
            await this.logService.write(logText,'ERROR')
            resData.code = 'ERROR'
            resData.message = await this.commonUtil.fillTemplate('fail', ['녹취업로드',]);
          }else{
            const updateParams = {
              table:'tb_mobile_rec',
              type:'update',
              whereParams:[['proj_cd',process.env.PROJ_CD],['uid',params.uid]],
              setFields:['UPLOAD_FLAG'],
              setValues:['Y']
            }
            await this.commonUtil.executeQuery(updateParams)
          }
        } 
      }
      
    } catch (error) {
      const logText = `${defaultLog}[ERROR] : ${error.message}`;
      await this.logService.write(logText, 'ERROR');
      resData.code = 'ERROR';
      resData.message = await this.commonUtil.fillTemplate('fail', ['녹취업로드',]);
    }
    
    return resData;
  }

  async uploadFtp(filePath,uploadPath,uploadFile,ftpInfo,projCd){
    const resData = {code:'OK',message:'처리가 완료 되었습니다.'}
    let client = new SftpClient()
    const host = await this.configService.get(`url.recording.${projCd}`).split(':')[0]
    const port = parseInt(await this.configService.get(`url.recording.${projCd}`).split(':')[1])
    try{
      await client.connect({
        hostname: host,
        port: port,
        username: ftpInfo.account,
        password: ftpInfo.password,
        readyTimeout: 20000,
      })
      const remoteFilePath = path.posix.join(uploadPath,uploadFile)
       const remoteDir = path.posix.dirname(remoteFilePath);
        try {
            await client.mkdir(remoteDir, true)
        } catch (e) {
        }
        await client.put(filePath, remoteFilePath)
    }catch(error){
      resData.code = 'ERROR'
      resData.message = error.message||'file upload failed'
      console.info(`[RecordService][uploadFtp] SFTP upload error: ${error.message}`);
    }finally{
      client.end()
    }

    return resData

  }

}

