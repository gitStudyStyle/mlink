const logger = require('./lib/logger')('/var/log/mob-cti.log');
const { sm } = require('./lib/jssm.es6.nonmin.cjs');
const { mobile } = require('./config/config.js');
const knex = require('./lib/db').knex;
const axios = require('axios');
const { uuidv7, timeFromUuidv7 } = require('./lib/uuid-v7');
const { timeFormat, timestamp, fetchJson, dayjs } = require('./lib/util');
const shell = require('shelljs');
const delay = require('delay');
const fs    = require('fs');
const { fsOpenFiles } = require('systeminformation');

function nextFsmAction(fsm,action,nextData={},after=1000) {
    setTimeout(()=>{
        fsm.action(action,nextData);
    },after); // <-- 딜레이 안주면 (적어도 1초) post_hook_any_transition 이 꼬임!!!
}

async function sendRequest(query) {
    // const url = mobile.api+'?' + Object.entries(query).filter(([key])=> key !== 'type' && key !== 'fcmToken').map(e =>e.join('=')).join('&');
    const url = mobile.api+'?' + Object.entries(query).filter(([key])=> key !== 'fcmToken').map(e =>e.join('=')).join('&');
    // const url = mobile.api+'?' + Object.entries(query).map(e =>e.join('=')).join('&');
    try {
        const rr = await axios({
            method: 'GET',
            url: url,
            headers:{
                'x-fcm-token': query.fcmToken
            }
        })
        console.log(`[sendRequest] OK. url=${url}\n result=${rr.data}`);
        return rr.data;
    } catch(err) {
        console.log(`[sendRequest] Err. url=${url}\n err=${err?.message ?? err}`);
    }
}

/**
 * ffmpeg 녹취 변환 
 * @param {*} file 
 * @param {*} uid 
 * @param {*} outputFile 
 * @returns 
 */
async function saveRecordingFile(file, uid, outputFile) {
    /* file_path:
    - EMPTY: http://211.47.160.230:9090/link//dec
    - EXIST: http://211.47.160.230:9090/link/202501/16/dec통화 녹음 01063224597_250116_090539.m4a
    */
    if(!file.endsWith('m4a')) return false;
    const tempFile = `/root/Ram/mobile-${uid}.m4a`;

    // Download m4a file
    const downloadResult = shell.exec(`/usr/bin/wget -q ${file.replace(/ /g,'%20')} -O ${tempFile}`);
    if(downloadResult?.code !== 0) return false;

    // Convert to wav
    shell.exec(`/usr/bin/ffmpeg -hide_banner -loglevel error -y -i ${tempFile} ${outputFile}`);
    if(!fs.existsSync(outputFile)) return false;

    // Clean up temp file
    shell.exec(`/bin/rm -f ${tempFile}`);
    return true;
}
/**
 * AS-IS 녹취 수집 로직(MLink 미사용)
 * @param {*} mqc 
 * @param {*} center_id 
 * @param {*} user_id 
 * @param {*} userid 
 * @param {*} uid 
 * @param {*} tel 
 * @param {*} callidx 
 * @param {*} retry 
 * @returns 
 */
async function procRecording(mqc,center_id,user_id,userid,uid,tel,callidx,retry=10) {
    console.log(`[procRecording(${center_id},${uid},${callidx})]`);
    const {day,hh} = (await knex.raw(`SELECT SUBSTR(REPLACE(created_at,'-',''),1,8) AS day,SUBSTR(created_at,12,2) AS hh FROM call_logs WHERE uid='${uid}'`))[0][0] ?? {};

    if(!day) {
        console.log(`[procRecording] FAILED: Fail to Find call_logs(uid:${uid}).`);
        return false;
    }
    shell.exec(`/usr/bin/mkdir -p /root/Rec/${center_id}/${day}/${hh}/ /tmp/mobilerec/${day}/`);
    const url = `${mobile.api}?type=play&call_idx=${callidx}`;
    const outputFile = `/root/Rec/${center_id}/${day}/${hh}/${uid}.wav`;

    for(let i of [...Array(retry).keys()]) {
        try {
            await delay(1000);
            const rr = await fetch(url);
            const data = await rr.json();
            const file = data[0]?.file_path;
            console.log(`[procRecording](${i})center_id:${center_id},uid:${uid},callidx:${callidx})\n*url=${url}\n*file=${file}`);

            if(file != "") {
                const saveResult = await saveRecordingFile(file, uid, outputFile);
                if(!saveResult) continue;

                await knex.raw(`UPDATE call_logs SET crm_res = 'Send' WHERE uid = '${uid}'`);
                console.log(`[procRecording] OK, outputFile(${outputFile}) saved!!`);
                mqc.publish(`mob/cti/${center_id}/${user_id}`,{
                    action: 'message',
                    message: { subject: 'Recording Completed', uid, tel, callidx,
                        url: `/call_logs/cdr?uid=${uid}&cmd=playWav&userid=${userid}`
                    }
                });
                return true;
            }
        }catch(err){
            console.log(`[procRecording] ERROR: ${err?.message ?? err}`);
        }
    }
    console.log(`[procRecording] FAILED: Fail to Get Recording for call_logs(uid:${uid}).`);
    return false;
}


async function processStateEntry(fsm,params,mqc) { // 결과 후에 app에 상태 동기화 하므로, 절대 오래 걸리는 안됨!!
    // const {center_id, camp_id, user_id, userid, sippeer_id} = fsm.ctx;

    /* AHANGUP 을 액션으로 하면 CHANGUP 이 바로 오면서 app에서 스테이트 천이를 빼먹게됨. */
    // if(params.action==='AHANGUP') {
    //     console.log(`Hangup mytel(${fsm.ctx.mytel})`);
    //     await sendRequest({type:"endcall", my_number:fsm.ctx.mytel});
    //     return;
    // }
    // else
    if(params.action==='ANSWER') {
        console.log(`Hangup mytel(${fsm.ctx.mytel})`);
        await sendRequest({evtType:"acceptring", myTelNo:fsm.ctx.mytel, custTelNo:fsm.ctx.tel,fcmToken:fsm.ctx.fcmToken });
        // await sendRequest({evtType:"acceptring", myTelNo:fsm.ctx.mytel, custTelNo:fsm.ctx.tel,fcmToken:'MTM::system2::testToken1234!@'});
        return;
    }
    if(params.to==='ObDial') {
        fsm.ctx = {...fsm.ctx, ...params.next_data}; // tel
        await sendRequest({evtType:"dial", myTelNo:fsm.ctx.mytel, custTelNo:fsm.ctx.tel ,fcmToken:fsm.ctx.fcmToken});
        // await sendRequest({evtType:"dial", myTelNo:fsm.ctx.mytel, custTelNo:fsm.ctx.tel ,fcmToken:'MTM::system2::testToken1234!@'});
        return params.next_data;
    }
    else if(params.to==='ObRingCon') {
        fsm.ctx = {...fsm.ctx, ...params.next_data}; // uid, tel
        return params.next_data;
    }
    else if(params.to==='IbRing') {
        fsm.ctx = {...fsm.ctx, ...params.next_data}; // uid, tel
        return params.next_data;
    }
    else if (['ObDialFail', 'Hangup'].includes(params.to)) {
        nextFsmAction(fsm,'NEXT',500); // transition automatically after 1-second.
        let chkRecording = params.next_data?.['is-ans'] ?? false;
        console.log(`[processStateEntry] state=${params.to}, chkRecording=${chkRecording}, fsm.ctx = ${JSON.stringify(fsm.ctx)}, params.next_data=${JSON.stringify(params.next_data)}`);
        if(chkRecording) {
            // await procRecording(fsm.ctx.center_id, params.next_data.uid, params.next_data.callidx);
            //procRecording(mqc,fsm.ctx.center_id, fsm.ctx.user_id, fsm.ctx.userid, params.next_data.uid, params.next_data.tel, params.next_data.callidx); // await 로 기다리면 상태동기화에 문제가 생김!!
            procRecording(mqc,fsm.ctx.center_id, fsm.ctx.user_id, fsm.ctx.userid, fsm.ctx.uid, fsm.ctx.tel, fsm.ctx.callidx); // await 로 기다리면 상태동기화에 문제가 생김!!
        } else {
            const {tdiff} = (await knex.raw(`SELECT TIME_TO_SEC(TIMEDIFF(now(),created_at)) tdiff FROM call_logs WHERE uid='${params?.next_data?.uid}' and seq=0`))[0][0] ?? {diff:0};
            if(tdiff<20) { // Answer 여부를 알수 없으니까, 콜 시작시점부터 시간이 30초 넘으면 통화했다고 가정하자.
                console.log(`user_id(${fsm.ctx.user_id}), uid(${params.next_data.uid}), callidx(${params.next_data.callidx}), tdiff=${tdiff} => SKIP procRecording`);
            } else {
                procRecording(mqc,fsm.ctx.center_id, fsm.ctx.user_id, fsm.ctx.userid, fsm.ctx.uid, fsm.ctx.tel, fsm.ctx.callidx);
            }
        }
    }
    return null;
}

/*
  https://stonecypher.github.io/jssm-viz-demo/graph_explorer.html?s=FAWwhgxgFglgdgUwPpzCBAuABAIhAewCMBaCAFxhwG5hgAzAG3wHdsATFuG4ASTYYRYA5AHkAQsQAiPAIIAZIVmIA+LCMKSYYBjQDafAWo1aGAXWE8JAJR4A5AOKKVWHoSvwA5jVfu4H4TK2AMoA6gCiVk6qrgDC+HCI5N5unsJWYQBSYTEAKlEubggAVghJvIUl5MKIAB5k+QYINOqa2sLixDYO+eq+HnFcwC0mwhFWIpFKqsPaAGJgMDrA+oQDiWRGfQPmQjIAEoH2AKoACvkymgDOa6VkerHx65ue28IxBw6n+TFXN2UzDHmi2qCDqDX4TWWFxg10etywPxhfzIO1q9SmWD2YD8AFcAA40LG4vEgsEYxrcYCXMhgMiCB4JeHYADeWEIkAA1h4AE74HFwNikfBMbnYHkIBBcLB0upCkUYACeCAYTGYVCwAF8aNTaYJei94lgWWzOTy+QK5fhRVhxZL1TKyJbRUqVSx1VqqTS6QU+kasKz2RAubz+YKIMKrdgGDAPFAyIQGDimtLQY7w-KXar3dqvYJobDGVVjYHg+awxHrVbsR5kw6nRgAMR0ZvZz26hG-OFF-0moNm0P1rBVvy11P1pstzU59tEjz4v0B00hi3pyNYPHwDn2ser0UTuit4AAegAVEMUn4BthACKjgGGxwAoPYAWscAOy2AFKasIBBzsAgwOAHYXAAJjWCAK2LgAqa7+WCADa1gAhvYALuNYIAY6OADLjAB0QwSNI8h+l+gAvTYANQOAAA1WCACdN0GAD2jWCAC4LgC1nUhWAABTQYAMq1YIAHuNPs+WCADRjWCABhDWCABHjCEAJTAFgolieJRRFH6dIMAANFgEDcggupsEgtKyahnR2PYfoEIQiwIKQ3IgFggALo4AOINYIAhqOABqDWCACxjKGWFpDi6UQBlGSZFnWXZjm4K0DA4IAIT2AD1LWAAIyABCzgAgNVggAifYAOmuAIyDwEAISpSJ4lZZJ0nKvJinKXSqnqcA7yHKcbn6QInlmZZtkOTRWDAPs5UnJhuEEYAUg2AAx1WChRR1G0CeR5AA
*/
async function newFsm(mqc, ctx){
    // Idle 'OB-DIAL' -> ObDial;
    const fsm = sm`
    [Idle ObDial] 'OB-DIAL' -> ObDial;
    [Idle ObDial] 'IB-RING' -> IbRing;
    IbRing 'ANSWER' -> IbConnect;
    IbRing 'AHANGUP(X)' -> IbRing;
    ObDial 'OB-RING' -> ObRingCon;
    ObDial 'ERROR' -> ObDialFail;
    IbConnect 'AHANGUP(X)' -> IbConnect;
    ObRingCon 'AHANGUP(X)' -> ObRingCon;
    [IbConnect IbRing ObRingCon] 'CHANGUP' -> Hangup;
    [ObDialFail Hangup] 'NEXT' -> Idle;
    `;
    //fsm.hook_any_transition( (params) => console.log(`@ANY_TRANSITION: New State(${fsm.state()}), params=(${JSON.stringify(params)})`) );
    fsm.post_hook_any_transition( async(params) => {
        const state0 = params.from;
        const state1 = params.to;
        console.log(`\n((ENTRY)) at(${timestamp()}), (${state0})=[${params.action}]=>(${state1}), params=(${JSON.stringify(params)})`);
        setImmediate(async()=>{
            const rr = await processStateEntry(fsm,params,mqc);
            // sync user state
            const pp = {
                ack: true,
                action: "fsm",
                'fsm-transition': fsm.state()
            };
            if(rr) pp['fsm-data'] = rr;
            console.log(`((SYNC)) at(${timestamp()}), ${fsm.state()}***`);
            mqc.publish(`mob/cti/${ctx.center_id}/${ctx.user_id}`,pp); // sync to agent-fsm
        });
    });
    fsm.ctx = ctx;
    logger.info({ msg: `[newFSM] Created FSM for user(${ctx.user_id}), ctx=${JSON.stringify(ctx)}!` });
    return fsm;
}

function initFsm(mqc) {
    mqc.subscribe('mob/user/#'); // topic => mob/actor/kind/user_id
    mqc.addTopicHandler('mob/user/#', handleUserMessage);
    mqc.subscribe('mob/svr/#'); // topic => mob/actor/kind/user_id
    mqc.addTopicHandler('mob/svr/#', handleSvrMessage);

    /*
    * 사용자 로그인(Omni -> Cti)
    mob/user/login/1/1234 {
        uuid: '18b2e930-0000-4a1b-9c8d-ef1234567890',
        ack: true
    }
    */
    async function handleUserLogin(center_id,user_id) {
        if(fsmList[user_id]) {
            const fsm = fsmList[user_id];
            logger.info({ msg: `[handleUserLogin] fsmList[${user_id}]) Already Exists!` });
            if(fsm.state()!=='Idle') fsm.force_transition('Idle');
            if(fsm.state()==='Idle') {
                return { success: true };
            } else {
                delete fsmList[user_id];
                console.log(`[handleUserLogin] user_id(${user_id}) already exists, state=${fsm.state()} => deleted FSM.`);
            }
        }
        try{
            const {group_id,team_id,userid,sippeer_id, empee_no: mytel } = (
                await knex('users').select('group_id','team_id','userid','sippeer_id','empee_no').where('user_id',user_id)
            )[0] ?? [{}];
            if(!mytel) return { success: false, error: `user_id(${user_id}) Not Found!!` };
            const ctx = {center_id, user_id, userid, group_id,team_id, sippeer_id, mytel};
            const fsm = await newFsm(mqc,ctx);
            fsmList[user_id] = fsm;
            return { success: true, data: ctx };
        } catch(err) {
            return { success: false, error: err?.message ?? err };
        }
    }

    /* 
    사용자 로그아웃(Omni->CTI)
    mob/user/logout/1/1234 {
        uuid: '18b2e930-0000-4a1b-9c8d-ef1234567890',
        ack: true
    }
    */
    function handleUserLogout(user_id,jj) {
        if(!fsmList[user_id]) {
            logger.info({ msg: `[handleUserLogout] fsmList[${user_id}]) NOT FOUND!` });
            return { success: false, error: `fsmList[${user_id}]) NOT FOUND` };
        }
        delete fsmList[user_id];
        return { success: true };
    }

    /**
     * Fsm Action Handle
     * @param {*} user_id 
     * @param {*} jj 
     * @returns 
     */
    function handleUserFsmAction(user_id,jj) {
        const fsm = fsmList[user_id];
        if(!fsm) {
            logger.info({ msg: `[handleUserFsmAction] fsmList[${user_id}]) NOT FOUND!` });
            return { success: false, error: `fsmList[${user_id}]) NOT FOUND` };
        }
        try {
            fsm.action(jj['fsm-action'],jj['fsm-data']);
            logger.info({ msg: '[handleUserFsmAction] OK:', state: fsm.state() });
            return { success: true, state: fsm.state() };
        } catch(err) {
            const error = err?.message ?? err;
            logger.info({ msg: '[handleUserFsmAction] ERROR:', error });
            return { success: false, error };
        }
    }

    /**
     * 사용자 현재 fsm 상태 확인
     * @param {*} user_id 
     * @param {*} jj 
     * @returns 
     */
   async function handleUserGetState(user_id,jj) {
        console.info(`jj    = ${JSON.stringify(jj)}`);
        let agentState = false
        try{
            if(fsmList[user_id]) {
                const fsm = fsmList[user_id];
                const agentRes = await sendRequest({type:"agentStateCheck", fcmToken:jj['fsm-data'].fcmToken});
                if(agentRes.code === 'OK'){
                    agentState = agentRes.agentState;
                }
                return { success: true, state: fsm.state(),agentState};
            }else{
                return { success: false, state:false,agentState:agentState ,error: `fsmList[${user_id}]) NOT FOUND` };
            }
        }catch(error){
            return { success: false, state:false, agentState:agentState,error: error?.message ?? error  };
        }

    }
    /**
     * 사용자 전화 끊기
     * @param {*} user_id 
     * @param {*} jj 
     * @returns 
     */
    async function handleUserHangup(user_id,jj){
        const fsm = fsmList[user_id];
        if(!fsm){
        const fsm = fsmList[user_id];
            console.log(`[handleUserHangup] fsmList[${user_id}] NOT FOUND!!`)
            return;
        }
        console.log(`[handleUserHangup] Hangup mytel(${fsm.ctx.mytel})`);
        setTimeout(()=>{
            const fsmState = fsm.state();
            if(fsmState!=='Hangup') {
                console.log(`[handleUserHangup] (state=${fsmState}) FORCE ACTION: CHANGUP!!!`);
                fsm.action('CHANGUP');
            }
        },1500);
        await sendRequest({evtType:"hangup", myTelNo:fsm.ctx.mytel,fcmToken:fsm.ctx.fcmToken});
        // await sendRequest({evtType:"hangup", myTelNo:fsm.ctx.mytel,fcmToken:'MTM::system2::testToken1234!@'});
    }

    /*  Omni User Mqtt Handle
    EXAMPLE:
    mob/user/ob/1234 {
        uuid: '18b2e930-0000-4a1b-9c8d-ef1234567890',
        ack: true,
        action: "fsm",
        fsm-action: "DIAL"
    }
    */
    async function handleUserMessage(topic, jj) {
        const [_, party, center_id, user_id] = topic.split('/');

    //TODO: Only for Dev!!
    if(!center_id || !user_id){
        console.log(`***********************************************************************`);
        console.log(`******* [handleUserMessage] TOPIC(${topic}) MISSING *******************`);
        console.log(`***********************************************************************`);
        process.exit(1);
    }
        logger.info({ 'mqtt-topic': topic, time: timeFromUuidv7(jj.uuid), msg: JSON.stringify(jj) });
        let rr = { success: false };
        switch (jj.action) {
        case 'login':
            rr = await handleUserLogin(center_id,user_id);
            break;
        case 'logout':
            rr = handleUserLogout(user_id,jj);
            break;
        case 'ahangup':
            rr = handleUserHangup(user_id,jj);
            break;
        case 'fsm':
            rr = handleUserFsmAction(user_id,jj);
            break;
        case 'getState':
            rr = await handleUserGetState(user_id,jj);
            break;
        }

        if(jj.ack) {
            mqc.publish(`ack/${jj.uuid}`,rr); // publish JSON!!
        }
    }

    /**
     * Server Mqtt Handle
     * @param {*} user_id 
     * @param {*} jj 
     * @returns 
     */
    function handleSvrFsmAction(user_id,jj) {
        const fsm = fsmList[user_id];
        if(!fsm) {
            logger.info({ msg: `[handleSvrFsmAction] fsmList[${user_id}]) NOT FOUND!` });
            return { success: false, error: `fsmList[${user_id}]) NOT FOUND` };
        }
        try {
            fsm.action(jj['fsm-action'],jj['fsm-data']);
            logger.info({ msg: '[handleSvrFsmAction] OK:', state: fsm.state() });
            return { success: true, state: fsm.state() };
        } catch(err) {
            const error = err?.message ?? err;
            logger.info({ msg: '[handleSvrFsmAction] ERROR:', error });
            return { success: false, error };
        }
    }

    async function handleSvrMessage(topic, jj) {
        const [_, party, center_id, user_id] = topic.split('/');

    //TODO: Only for Dev!!
    if(!center_id || !user_id){
        console.log(`***********************************************************************`);
        console.log(`******* [handleSvrMessage] TOPIC(${topic}) MISSING *******************`);
        console.log(`***********************************************************************`);
        process.exit(1);
    }
        logger.info({ 'mqtt-topic': topic, time: timeFromUuidv7(jj.uuid), msg: JSON.stringify(jj) });
        let rr = { success: false };
        switch (jj.action) {
        case 'fsm':
            rr = handleSvrFsmAction(user_id,jj);
            break;
        }
        if(jj.ack) {
            mqc.publish(`ack/${jj.uuid}`,rr); // publish JSON!!
        }
    }
}


module.exports = {
    initFsm
}