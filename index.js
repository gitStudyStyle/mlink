'use strict';
const logger = require('./lib/logger')('/var/log/mob-cti.log');
const { default: got } = require('got');
const delay = require('delay');
const getClient = require('./lib/mqtt-ack');
const knex = require('./lib/db').knex;
const { mobile } = require('./config/config.js');
const { initFsm } = require('./fsm');
const ip = require("ip");

const ipAddress = ip.address();
console.log(`my-ip = ${ipAddress}`);

global.fsmList = {}; // key => user_id, value => fsm

global.mqc = getClient(mobile.mqtt); // mqtt client

initFsm(mqc);

////////////////////////////////////////////////////////////////

const fs          = require('fs');
const express     = require('express');
const cors        = require('cors');
const app         = express();
const bodyParser  = require('body-parser');

app.use(cors());
app.use(bodyParser.urlencoded({ extended: true }));
app.use(bodyParser.json());

const router = require('./routes')(app);

app.use((req, res, next) => {
  const error = new Error('Not Found');
  console.log(`[404] url=${req.url}, remote-ip=${req.socket.remoteAddress}`);
  error.status = 404;
  next(error);
});

// Error handler middleware function
app.use((err, req, res, next) => {
  // Set status code and error message based on error object
  res.status(err.status || 500);
  res.send({
      error: {
          message: err.message
      }
  });
});

const options = {
    cert: fs.readFileSync(mobile.cacert),
    key: fs.readFileSync(mobile.privkey)
};
const server = require('http').createServer(app);
const serverSSL = require('https').createServer(options, app);

server.listen(mobile.httpPort, '0.0.0.0', function() {
  console.log(`HTTP-Server listening on port ${mobile.httpPort}`);
});

serverSSL.listen(mobile.httpsPort, '0.0.0.0', function() {
  console.log(`HTTPS-Server listening on port ${mobile.httpsPort}`);
});