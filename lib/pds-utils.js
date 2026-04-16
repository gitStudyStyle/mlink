'use strict';
const logger = require('./logger')('/var/log/pds.log');
const delay = require('delay');;
const knex = require('./db').knex;
const { dayjs } = require('./util');

let agentPool = {

}; // key: userid, value: {camp_id, user_id, state, time}


function addAgent(camp_id, userid, user_id, sippeer_id, time){
  agentPool[userid] = {camp_id: camp_id, userid, user_id: user_id, sippeer_id: sippeer_id, state:'Init', tel:'none', time};
}


function delAgent(userid){
  delete agentPool[userid];
}


function updateAgentState(userid,state){
  if(agentPool[userid]){
    agentPool[userid].state = state;
    //TODO: xhub.users 업데이트!!
  }
}


function updateAgentTel(userid,tel){ // update bound tel
  if(agentPool[userid]) agentPool[userid].tel = tel;
}


function getReadyAgentCnt(camp_id){ 
  let pool = Object.entries(agentPool);
  if (camp_id) pool =  pool.filter((a)=> a[1].camp_id==camp_id);
  return pool.filter(a => (a[1].state==='Idle' && a[1].tel==='none')).length;
}


function getReadyAgents(camp_id){ 
  let pool = Object.entries(agentPool);
  if (camp_id) pool =  pool.filter((a)=> a[1].camp_id==camp_id);
  return pool.filter(a => (a[1].state==='Idle' && a[1].tel==='none'));//.map(a=>a[0]);
}

/* return sample:
  [{"id":7,"cps":"4","single":"Y","camp_num_id":0},{"id":11,"cps":"4","single":"Y","camp_num_id":0},...]
*/
async function getActivePdsCamps(){
  //(1) get active time_slot_grps;
  //const now = dayjs().format("YYYY-MM-DD HH:mm:ss.SSS");
  const now = dayjs();
  const date = now.format("YYYY-MM-DD");
  const time = now.format("HH:mm:ss");
  const wd   = now.weekday();
  const slots = (await knex('time_slots').where('active',true))
  .filter((s)=>{
    if (s.week_select && !s[`w${wd}`]) {
      logger.info({msg:`[getActivePdsCamps] WEEKDAY mismatch!`, time_slot_id: s.id});
      return false;
    }
    if (s.date_select && !(dayjs(s.ds).isSameOrBefore(now) && dayjs(s.de).isSameOrAfter(now))) {
      logger.info({msg:`[getActivePdsCamps] DATE mismatch!`, time_slot_id: s.id});
      return false;
    }
    if (s.time_select){
      const ts = dayjs(`${date} ${s.ts.toString()}`);
      const te = dayjs(`${date} ${s.te.toString()}`);
      const timeMatch = (ts.isSameOrBefore(now) && te.isSameOrAfter(now));
      if(!timeMatch) logger.info({msg:`[getActivePdsCamps] TIME mismatch!`, time_slot_id: s.id});
      return timeMatch;
    }
    return true;
  });
  const time_slot_grp_ids = Array.from(new Set(slots.map((s)=> s.time_slot_grp_id)));
  // camps의 'time_slot_grp_id' 이 NULL이거나, 시간대를 만족하는 그룹에 속하면 OK.
  let camps = (await knex('camps').select('id').where('typ','PDS').where('state','Run').whereRaw(`time_slot_grp_id IS NULL`)).map((c)=>c.id);
  if (time_slot_grp_ids.length > 0) {
    const cc = (await knex('camps').select('id').where('typ','PDS').where('state','Run').whereIn('time_slot_grp_id',time_slot_grp_ids)).map((c)=>c.id);
    camps = Array.from(new Set([...camps,...cc]));
  }
  if (camps.length > 0){
    camps = await knex('camps').select('id',knex.raw('JSON_VALUE(jo,"$.cps") AS cps'),knex.raw('JSON_VALUE(jo,"$.single") AS single'),'camp_num_id').whereIn('id',camps)
  }
  return camps;
}


async function getCampNums(camps,agts=[]){ // expect: [{id:x,typ:x,cps:x},...], agts 는 single='Y' 타입일때만..
  let campNums = [];
  for(const camp of camps){
    const agt = await getReadyAgents(camp.id);
    if (agt.length===0) continue;

    let cc = knex('camp_nums')
      .select('id','center_id','camp_id','camp_book_id','user_id','cid','tel0','tel1','tel2')
      .where('camp_id',camp.id)
      .where('state','INI');
    
    if(agts.length>0) cc = cc.whereIn('user_id',agts.map(a=>a[0])).limit(1); 
    else cc = cc.limit(camp.cps); //PDS

    const rr = await cc
      //.whereRaw(`id > ${camp.camp_num_id}`)   // <--- TODO: consider !!
      .catch((err)=>{
        console.log('[getCampNums] ERROR=',err);
        return [];
      });
    if(rr.length > 0){
      campNums.push(...rr);
      camp.camp_num_id = rr[rr.length-1].id; // update 'camp_num_id', TODO: 언제 camps 에 업데이트 할까??
    }
  }
  logger.info({msg:'[getCampNums]camps=',camps})  
  return campNums;
}  


async function getCampNum4Retry(camps){ // expect: [{id:x,cps:x},...]
  let campNums = [];
  const now = dayjs();
  const t0 = now.subtract(15,'minute').format("YYYY-MM-DD HH:mm:ss.SSS");
  const t1 = now.subtract(5,'minute').format("YYYY-MM-DD HH:mm:ss.SSS");
  for(const camp of camps){
    const rr = await knex('camp_nums')
      .select('id','center_id','camp_id','camp_book_id','cid','tel0','tel1','tel2')
      .where('camp_id',camp.id)
      .where('try_seq',1)
      .where('call_res','Begin')
      .whereBetween('updated_at', [t0,t1])
      .limit(1)
      .catch((err)=>{
        console.log('[getCampNum4Retry] ERROR=',err);
        return [];
      });
    if(rr.length > 0){
      campNums.push(...rr);
      camp.camp_num_id = rr[rr.length-1].id; // update 'camp_num_id', TODO: 언제 camps 에 업데이트 할까??
    }
  }
logger.info({msg:'[getCampNum4Retry]camps=',camps})  
  return campNums;
}  

module.exports = {
  agentPool,
  addAgent,
  delAgent,
  updateAgentState,
  updateAgentTel,
  getReadyAgentCnt,
  getReadyAgents,
  getActivePdsCamps,
  getCampNums,
  getCampNum4Retry,  
}