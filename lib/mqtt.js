'use strict'
/*
  @설명:
  MQTT 를 통한 RPC
  
  @테스트:
    
  (console.1) MQTT메시지 확인 위해 mqtt subsribe :

    mosquitto_sub -h localhost -t '#' -v

  (console.2) node repl:

    const mqttClient = await require('./lib/mqtt')();
    const payload = {
      test: 'ping'
    };
    let res = await mqttClient.publish(`message`,JSON.stringify(payload));
    res = await mqttClient.pubJson(`message`,payload);
    
*/

const config = require(__dirname+'/../config/config.js');
//const cuid = require('cuid');
const mqtt = require('async-mqtt');
const { stringify: jsonEncode } = require('./util').JSON;

let client = null;
const mqttString = config.pds.mqtt;

async function getClient(connString=mqttString){
  if(client) return client;
  client = await mqtt.connectAsync(connString);
  client.pubJson = async function(topic,payload){
    if(typeof payload==='string') return client.publish.call(client,topic,payload);
    return client.publish.call(client,topic,await jsonEncode(payload));  
  };
  return client;
}

module.exports = getClient