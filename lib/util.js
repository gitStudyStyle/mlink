'use strict';
const yj = require('yieldable-json');
const util = require('util');
const glob = require("glob");
const crypto = require('crypto');
const SALT = '$ome$alt';
const fsp = require('node:fs/promises');
const fs = require('node:fs');

const dayjs = require('dayjs');
dayjs.extend(require('dayjs/plugin/weekday'));
dayjs.extend(require('dayjs/plugin/isSameOrBefore'));
dayjs.extend(require('dayjs/plugin/isSameOrAfter'));

function touch(filename){
  const time = new Date();
  try {
    fs.utimesSync(filename, time, time);
  } catch (e) {
    let fd = fs.openSync(filename, 'a');
    fs.closeSync(fd);
  }
}

async function touchAsync(filename){
  const time = new Date();
  return await fsp.utimes(filename, time, time).catch(async function (err) {
    if ('ENOENT' !== err.code) throw err;
    let fh = await fsp.open(filename, 'a');
    await fh.close();
  });  
}


function timeFormat(dt,msec=false){
  const date = (typeof dt === 'number') ? new Date(dt) : ((typeof dt==='undefined')? new Date():dt);
  date.setHours(date.getHours() + 9);
  const datestring = date.toISOString().replace('T', ' ').substring(0, 19);
  if(msec) {
      return `${datestring}.${date.getMilliseconds()}`;
  }
  return datestring;
}

function timestamp(){
    return timeFormat(new Date(),true);
}


function hashFromString(txt) {
  //return crypto.createHmac('sha256', SALT).update(txt).digest('hex');
  return crypto.createHash('md5').update(txt).digest('hex');
}


function num2Cardinal(val){
    const numKor = new Array("", "일", "이", "삼", "사","오","육","칠","팔","구","십");
    const danKor = new Array("", "십", "백", "천", "", "십", "백", "천", "", "십", "백", "천", "", "십", "백", "천");
    let result = "";
    if(typeof val==='number') val = val+'';
    if(val && !isNaN(val)){
        // CASE: 금액이 공란/NULL/문자가 포함된 경우가 아닌 경우에만 처리        
        for(let i=0; i < val.length; i++) {
            let str = "";
            const num = numKor[val.charAt(val.length - (i+1))];
            if(num != "")   str += num + danKor[i];    // 숫자가 0인 경우 텍스트를 표현하지 않음
            switch(i){
                case 4:str += "만";break;     // 4자리인 경우 '만'을 붙여줌 ex) 10000 -> 일만
                case 8:str += "억";break;     // 8자리인 경우 '억'을 붙여줌 ex) 100000000 -> 일억
                case 12:str += "조";break;    // 12자리인 경우 '조'를 붙여줌 ex) 1000000000000 -> 일조
            }
            result = str + result;
        }
    }
    return result;
}

function num2Digit(val,type='digit'){ /* type: digit, telephone(0=>공) */
    const numKor = (type==='telephone')
      ? ["공", "일", "이", "삼", "사","오","육","칠","팔","구","십"] 
      : ["영", "일", "이", "삼", "사","오","육","칠","팔","구","십"];
    let result = "";
    if(typeof val==='number') val = val+'';
    if(val && !isNaN(val)){
        for(let i=0; i < val.length; i++) {
            let str = "";
            const num = numKor[val.charAt(val.length - (i+1))];
            result = num + result;
        }
    }
    return result.split('');
    //return result;
}


function getFilesByGlob(pattern){
  return glob.sync(pattern);
}


async function fetchJson(url) {
  const response = await fetch(url);
  const data = await response.json();
  return data
}


function generateTimeOrderedUUID() {
  const timestamp = new Date().getTime(); // 현재 시간을 밀리초로 가져옴
  const randomPart = Math.random().toString(36).substring(2, 15); // 랜덤 문자열 생성
  
  // 타임스탬프를 16진수로 변환하고 패딩
  const timestampHex = timestamp.toString(16).padStart(12, '0');
  
  // UUID 형식으로 조합
  return `${timestampHex.substr(0, 8)}-${timestampHex.substr(8, 4)}-4${randomPart.substr(0, 3)}-${randomPart.substr(3, 4)}-${randomPart.substr(7, 12)}`;
}


function extractTimestampFromUUIDv7(uuid) {
  // UUID에서 처음 48비트(12자리 16진수)를 추출
  const timestampHex = uuid.replace(/-/g, '').slice(0, 12);
  
  // 16진수를 10진수로 변환
  const timestampDec = parseInt(timestampHex, 16);
  
  // UUID v7의 타임스탬프는 Unix 시간의 밀리초 단위이므로 
  // JavaScript Date 객체로 변환
  // return new Date(timestampDec);
  return timeFormat(new Date(timestampDec),true);
}


module.exports = {
  touch,
  touchAsync,
  timestamp,
  timeFormat,
  JSON: {
    parse: util.promisify(yj.parseAsync),
    stringify: util.promisify(yj.stringifyAsync)
  },
  hashFromString,
  num2Digit,
  num2Cardinal,
  getFilesByGlob,
  fetchJson,
  dayjs,
  uuidv7: generateTimeOrderedUUID,
  timeFromUuidv7: extractTimestampFromUUIDv7
}

