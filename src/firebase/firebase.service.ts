import { Injectable, OnModuleInit } from '@nestjs/common';
import * as admin from 'firebase-admin';
import * as serviceAccount from '../config/firebaseAccount.json';
// import serviceAccount from '../config/firebaseAccount.json' assert { type: 'json' };
import * as fs from 'fs';
import { LogService } from 'src/common/util/log.service';

@Injectable()
export class FirebaseService implements OnModuleInit{
    private readonly _class = '[FirebaseService]'
    constructor(
        private readonly logService:LogService
    ){}
    // onModuleInit() {
    //     if(!admin.apps.length){
    //         admin.initializeApp({
    //             credential: admin.credential.cert(serviceAccount as admin.ServiceAccount),
    //         })
    //     }
    // }

    onModuleInit() {
    if (!admin.apps.length) {
      const serviceAccount = JSON.parse(
        fs.readFileSync('src/config/firebaseAccount.json', 'utf8')
      );

      admin.initializeApp({
        credential: admin.credential.cert(serviceAccount),
      });
    }
  }

    async sendCommand(token,payload){
        let defaultLog = `${this._class}[sendCommand]`
        let logText = ''
        console.info(`toekn => ${token}, payload => ${JSON.stringify(payload)}  `)
        try{
            logText = `${defaultLog}[SUCCESS] : ${JSON.stringify(payload)}`
            await admin.messaging().send({token,android:{priority:'high'},data:payload})
            await this.logService.write(logText,'INFO')
        }catch(error){
            logText = `${defaultLog}[ERROR] : ${error.errorInfo.message}`
            await this.logService.write(logText.toString(),'ERROR')
        }
    }

    async test(params){
        const resData ={code:'OK',message:'처리가 완료 되었습니다.'}
        await admin.messaging().send({token:params.fcmToken,data:params.payload})
        return resData
    }
}
