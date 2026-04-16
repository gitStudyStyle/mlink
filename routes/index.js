const { mobile } = require('../config/config.js');
const knex        = require('../lib/db').knex;
const axios       = require('axios');
const fetch       = require('node-fetch');
const requestIp = require("request-ip");

module.exports = function(app)
{
    async function request(method,url){
        let result = [];
        await axios({
            method: method,
            url: url
        }).then((res)=>{
            result = res.data;
        })
        return result;
    }

    async function makeURL(query){
        const url = mobile.api + '?' + Object.entries(query).map(e => e.join('=')).join('&');
        console.log(`[makeURL] ${url}`);
        return url;
    }

    // app.get('/mobile/callendcheck', async function(req,res){    //통화종료체크
    //     let callendResult = await knex.raw(`SELECT userid, NAME, REPLACE(empee_no,'-','') AS callerid , mode, state,
    //     IFNULL((SELECT tel FROM call_logs WHERE callerid = REPLACE(empee_no,'-','') AND is_end = 1 AND updated_at > CURDATE() ORDER BY id DESC LIMIT 1),0) AS tel,
    //     IFNULL((SELECT uid FROM call_logs WHERE callerid = REPLACE(empee_no,'-','') AND is_end = 1 AND updated_at > CURDATE() ORDER BY id DESC LIMIT 1),0) AS uid FROM users WHERE center_id  = '7'`);

    //     callendResult[0].forEach(async(t) => {
    //       if(t.uid != 0 && (t.state == 'Ring' || t.state == 'Connect')){
    //         console.log(`endchecl === ${t.uid} // ${t.state}`);
    //         let resultin = await fetch(`http://localhost:5001/mobile/CHangup?userid=${t.userid}&call_type=${t.mode}&state=Idle&uid=${t.uid}&tel=${t.tel}`);
    //         if(resultin.status == 200) {

    //         }
    //       }
    //     })
    //     res.status(200).send("ok");
    // });

    app.get('/mobile/incallcheck', async function(req,res){    //인바운드인입확인 (called by loop2.js)
        let incallResult = await knex.raw(`SELECT userid, NAME, REPLACE(empee_no,'-','') AS callerid , mode, state, center_id,
        IFNULL((SELECT tel FROM call_logs WHERE callerid = REPLACE(empee_no,'-','') AND call_type = 'Inbound' AND rec_cnt = 0 AND created_at > CURDATE() ORDER BY id DESC LIMIT 1),0) AS tel,
        IFNULL((SELECT uid FROM call_logs WHERE callerid = REPLACE(empee_no,'-','') AND call_type = 'Inbound' AND rec_cnt = 0 AND created_at > CURDATE() ORDER BY id DESC LIMIT 1),0) AS uid FROM users WHERE empee_no IS NOT NULL`);

        incallResult[0].forEach(async(t) => {
          if(t.uid != 0 && t.mode == "Inbound" && t.state == 'Idle'){
            if(t.center_id == '7'){ // 봉안당, honorstone
                console.log(`[/mobile/incallcheck] Inbound Ring: center(7), 봉안당, uid(${t.uid}), tel(${t.tel}), ivr_tag=stone_conn`);
                await fetch(`http://localhost:5001/mobile/Ring?userid=${t.userid}&call_type=Inbound&state=Ring&uid=${t.uid}&tel=${t.tel}&ivr_tag=stone_conn`);
            } else if (t.center_id == '9') { // 모아만, medical
                console.log(`[/mobile/incallcheck] Inbound Ring: center(9), 모아만, uid(${t.uid}), tel(${t.tel}), ivr_tag=medical_conn`);
                await fetch(`http://localhost:5001/mobile/Ring?userid=${t.userid}&call_type=Inbound&state=Ring&uid=${t.uid}&tel=${t.tel}&ivr_tag=medical_conn`);
            }
            await knex.raw(`UPDATE call_logs SET rec_cnt = 1 WHERE uid = '${t.uid}'`);
          }
        })
        res.status(200).send("ok");
    });

    app.get('/mobile/dial', async function(req,res){    //전화걸기
        // console.log("client IP: " + requestIp.getClientIp(req));
        const url = await makeURL(req.query); // query => {"type":"dial","my_number":"01023644402","guest_number":"01075778177"}
        const result = await request('GET',url);
        console.log('[dial]',result);
        res.status(200).send(result);
    });

    app.get('/mobile/dialend', async function(req,res){  //전화종료및CANCEL
        const url = await makeURL(req.query); // query => {"type":"endcall","my_number":"01023644402"},
        const result = await request('GET',url);
        console.log('[dialend]',result);
        res.status(200).send(result);
    });

    app.get('/mobile/answer', async function(req,res){  //전화받기
        const url = await makeURL(req.query); // query => {"type":"acceptring","my_number":"01023644402","guest_number":"01075778177"},
        const result = await request('GET',url);
        console.log('[answer]',result);
        res.status(200).send(result);
    });

    app.get('/mobile/status', async function(req,res){  //통화상태
        const url = await makeURL(req.query);
        const result = await request('GET',url);
        console.log('[status]',result);
        res.status(200).send(result);
    });

    app.get('/mobile/sendsms', async function(req,res){  //문자발신
        const url = await makeURL(req.query);
        const result = await request('GET',url);
        console.log('[sendsms]',result);
        res.status(200).send(result);
    });

    app.get('/mobile/calllist', async function(req,res){  //통화리스트 조회
        const url = await makeURL(req.query);
        const result = await request('GET',url);
        console.log(`[calllist] call_list = ${JSON.stringify(result.call_list)}`);
        result.call_list.forEach(async rr => {
            let phonenum = rr.guest_phone.replace(/-/g,'');
            await knex('call_logs').insert({uid:rr.call_idx, center_id: 4,is_end:0, call_type:'Campaign', state:'Connect', sippeer_id:4040, user_id:40050, callerid:phonenum, tel:phonenum, tm_conn:rr.call_time, created_at:rr.reg_date, answered_at:rr.regdate, memo:rr.file_path });  // tmp test insert
        });

        res.status(200).send(result);
    });

    app.get('/mobile/smslist', async function(req,res){  //문자리스트 조회
        const url = await makeURL(req.query);
        const result = await request('GET',url);
        console.log('[smslist]',result);
        res.status(200).send(result);
    });

    app.get('/mobile/recplay', async function(req,res){  //녹취플레이
        // console.log("client IP: " + requestIp.getClientIp(req));
        const url = await makeURL(req.query);
        const result = await request('GET',url);
        console.log('[recplay]',result);
        res.status(200).send(result);
    });
}
