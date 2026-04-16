/*
const pinoLogger = require('pino');
module.exports = pinoLogger(
  {
    level: process.env.PINO_LOG_LEVEL || 'info',
    formatters: {
      level: (label) => {
        return { level: label };
      },
    },
  },
  pinoLogger.destination(`${__dirname}/tsagi.log`)
);
*/

const config = require('../config/config.js');
const pino = require('pino');
const pinoms = require('pino-multi-stream');
const fs = require('fs');

//module.exports = pino({ level: 'info' }, pinoms.multistream(streams));

/*
module.exports = function logger(acsUnit){ // acsUnit: ivr, result, dialer
  const log = config.acs[acsUnit]?.log ?? `/var/log/${acsUnit}.log`;
  const streams = [
    { stream: process.stdout },
    { stream: fs.createWriteStream(log, { flags: 'a' }) },
  ]
  return pino({ level: 'info', base: undefined }, pinoms.multistream(streams));
}
*/

module.exports = function logger(logfile='/var/log/pino.log'){
  const streams = [
    { stream: process.stdout }
  ]
  // if PM2 manage this process, don't write to file !!
  if(!(process.env.pm_out_log_path)) streams.push({ stream: fs.createWriteStream(logfile, { flags: 'a' }) });
  return pino({ level: 'info', base: undefined }, pinoms.multistream(streams));
}