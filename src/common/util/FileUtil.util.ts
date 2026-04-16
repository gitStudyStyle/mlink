import { SHA3 as sha3 } from 'crypto-js';
import ffmpeg from 'fluent-ffmpeg'
import ffmpegInstaller from '@ffmpeg-installer/ffmpeg'
import { resolve } from 'path';
import { reject } from 'lodash';
import { Injectable } from '@nestjs/common';
ffmpeg.setFfmpegPath(ffmpegInstaller.path);

@Injectable()
export class FileUtil {
  
  async multiPartFileToFileList(plainText: string) {
    return await sha3(plainText);
  }

  async toWav(sFile,tFile){
     return new Promise((resolve,reject)=>{
        ffmpeg(sFile)
          .audioCodec('pcm_s16le')
          .format('wav')
          .on('end',()=> resolve(true))
          .on('error',reject)
          .save(tFile)
     })
  }
}
