import { NestFactory } from '@nestjs/core';
import { AppModule } from './app.module';
// import * as cookiparser from 'cookie-parser';
import cookieParser from 'cookie-parser';
// const cookieParser = require('cookie-parser');
import * as bodyparser from 'body-parser';
import { ValidationPipe } from '@nestjs/common';
import { setupSwagger } from './common/util/swagger';
import { ExpressAdapter } from '@nestjs/platform-express';
import * as fs from 'fs';
// import * as express from 'express';
import express from 'express';
import * as http from 'http';
import * as https from 'https';
import { join } from 'path';

async function bootstrap() {
  const isProd = process.env.NODE_ENV === 'prod' || process.env.NODE_ENV === 'dev';
  const expressInstance = express();
  let httpsOptions = undefined;

  if (isProd) {
    httpsOptions = {
      key: fs.readFileSync('/home/metam/pki/privkey.pem'),
      cert: fs.readFileSync('/home/metam/pki/cacert.pem'),
      ca: fs.readFileSync('/home/metam/pki/chained.pem'),
    };
  }

  const app = await NestFactory.create(
    AppModule,
    new ExpressAdapter(expressInstance),
  );

  // 미들웨어
  app.use(express.json());
  app.use(express.urlencoded({ extended: true }));

  const staticPath = isProd
    ? join(__dirname, '..', 'public')
    : join(process.cwd(), 'public');
  app.use('/public', express.static(staticPath));

  app.enableCors({
    allowedHeaders: 'Content-Type,x-fcm-token',
    methods: 'GET,PUT,POST,PATCH,DELETE,OPTIONS',
  });

  app.use(bodyparser.json({ limit: '50mb' }));
  app.use(bodyparser.urlencoded({ extended: true }));
  app.use(cookieParser());

  setupSwagger(app);

  await app.init(); // ⚠ 중요! Nest 라우팅 초기화

  // HTTPS 서버 (prod)
  if (isProd) {
    https.createServer(httpsOptions, expressInstance).listen(3331, () => {
      console.log('HTTPS server running on port 3331');
    });
  } else {
    expressInstance.listen(3331, () => {
      console.log('HTTP server running on port 3331 (dev)');
    });
  }

  // HTTP 서버 3332
  http.createServer(expressInstance).listen(3332, () => {
    console.log('HTTP server running on port 3332');
  });
}
bootstrap();


// async function bootstrap() {
//   const isProd = process.env.NODE_ENV === 'prod' || process.env.NODE_ENV === 'dev';
//   const expressInstance = express();
//   let httpsOptions = undefined;

//   if (isProd) {
//     httpsOptions = {
//       key: fs.readFileSync('/home/metam/pki/privkey.pem'),
//       cert: fs.readFileSync('/home/metam/pki/cacert.pem'),
//       ca: fs.readFileSync('/home/metam/pki/chained.pem'),
//     };
//   }

//   const app = await NestFactory.create(
//     AppModule,
//     new ExpressAdapter(expressInstance),
//     { httpsOptions }
//   );

//   // 👇 여기부터는 server가 아니라 app에 직접 적용
//   app.use(express.json());
//   app.use(express.urlencoded({ extended: true }));

//   const staticPath = isProd
//     ? join(__dirname, '..', 'public')
//     : join(process.cwd(), 'public');

//   app.use('/public', express.static(staticPath));

//   app.enableCors({
//     allowedHeaders: 'Content-Type,x-fcm-token',
//     methods: 'GET,PUT,POST,PATCH,DELETE,OPTIONS',
//   });

//   app.use(bodyparser.json({ limit: '50mb' }));
//   app.use(bodyparser.urlencoded({ extended: true }));
//   app.use(cookieParser());

//   setupSwagger(app);
//   await app.listen(3331);
// }
// bootstrap();



