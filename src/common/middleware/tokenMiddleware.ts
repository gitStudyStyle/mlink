// src/common/middleware/fcm-token.middleware.ts
import { Injectable, NestMiddleware } from '@nestjs/common'
import { Request, Response, NextFunction } from 'express'
import { RedisService } from '../../redis/redis.service'
import { LogService } from '../util/log.service'
import { ConfigService } from '@nestjs/config'
import { UserService } from 'src/user/user.service'

@Injectable()
export class TokenMiddleware implements NestMiddleware {
  constructor(
    private readonly redisService: RedisService,
    private readonly logService: LogService,
    private readonly configService: ConfigService,
    private readonly userService: UserService
  ) {}

  private readonly whitelist = this.configService.get('whiteList') || []


  async use(req: Request, res: Response, next: NextFunction) {
    const path = req.originalUrl.split('?')[0]
    try{
      // const isWhitelisted = this.whitelist.some(whitePath => {
      //   if (whitePath.endsWith('/**')) {
      //     const basePath = whitePath.replace('/**', '')
      //     return path.startsWith(basePath)
      //   }
      //   return path === whitePath
      // })
      let isWhitelisted = false;
      for (const whitePath of this.whitelist) {
        if (whitePath.endsWith('/**')) {
          const basePath = whitePath.replace('/**', '');
          if (path.startsWith(basePath)) {
            isWhitelisted = true;
            break;
          }
        } else if (path === whitePath) {
          isWhitelisted = true;
          break;
        }
      }
  
      if (isWhitelisted) {
        return next()
      }
      const token = req.headers['x-fcm-token']
      if (!token || typeof token !== 'string') {
        return res.status(401).json({ message: 'FCM Token Not Found!' })
      }
      // mtm||1083@mtm||fH8RDdZxRDudZudKryT5dM:APA91bHqumQygRZR9bSsEhqusX2A7FYGcDBdUHAzAOcnwtTSLQwKLDjIJHMj3DV1gziFIMQufrjYLyAQCjCYb_1aWA8rpAG_StYsU8hqoCjyDuVoJjFk2IY
      const projCd = token.split('||')[0]
      let userCd = token.split('||')[1]
      const fcmToken= token.split('||')[2]
      const key = `${projCd}${userCd}`
      console.info(`[TokenMiddleware] projCd => ${projCd}, userCd => ${userCd}, fcmToken => ${fcmToken}`)
      
      // const redisExists = await this.redisService.isExist(key)
      const redisData = await this.redisService.get(key)
      const _redisData = {userId:redisData.userId,fcmToken,hpNo:redisData.hpNo,mobileSttUrl:redisData.mobileSttUrl}
      // console.info(`params token => ${fcmToken}, redis token => ${redisData.fcmToken}`)
      // // if (!redisExists || redisData.fcmToken !== fcmToken) {
      // if (!redisExists) {
      //   return res.status(401).json({ message: 'Invalid FCM Token!' })
      // }else{
      //   const userCheck:any = await this.userService.getUserInfo({projCd,userCd}) 
      //   if(userCheck.code !== 'OK'){
      //     return res.status(401).json({message:'User Not Found'})
      //   }
      // }
      req['redis'] = {key:key,data:_redisData} 
      console.info('[TokenMiddleware] req.redis set =>', req['redis']);
      console.info(`[TokenMiddleware] req.body=>${JSON.stringify(req.body)}`  )
      return next()
    }catch(error){
      console.error('[TokenMiddleware] error =>', error)
      return res.status(500).json({ message: 'Internal Server Error' })
    }
  }


}
