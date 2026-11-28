import http from 'node:http';
import {timingSafeEqual} from 'node:crypto';
const origin=process.env.FRONTEND_ORIGIN||'https://ywm0032.github.io';
const hits=new Map();let daily=0,day='';
const server=http.createServer(async(req,res)=>{
const send=(status,data)=>{res.writeHead(status,{'Content-Type':'application/json','Cache-Control':'no-store','Access-Control-Allow-Origin':origin,'Vary':'Origin','Access-Control-Allow-Headers':'Content-Type, Authorization','Access-Control-Allow-Methods':'POST, GET, OPTIONS'});res.end(JSON.stringify(data))};
if(req.method==='OPTIONS')return send(204,{});
if(req.url==='/health'&&req.method==='GET')return send(200,{ok:true,configured:Boolean(process.env.OPENAI_API_KEY&&process.env.ACCESS_TOKEN&&process.env.AI_MODEL)});
if(req.url!=='/api/chat'||req.method!=='POST')return send(404,{error:'Not found'});
if(!process.env.OPENAI_API_KEY||!process.env.ACCESS_TOKEN||!process.env.AI_MODEL)return send(503,{error:'AI is not configured'});
const a=Buffer.from(req.headers.authorization||''),b=Buffer.from('Bearer '+process.env.ACCESS_TOKEN);if(a.length!==b.length||!timingSafeEqual(a,b))return send(401,{error:'Access code required'});
const now=Date.now(),today=new Date().toISOString().slice(0,10);if(day!==today){day=today;daily=0}const recent=(hits.get('global')||[]).filter(t=>now-t<60000);if(recent.length>=5||daily>=30)return send(429,{error:'Usage limit reached'});
try{let raw='';for await(const chunk of req){raw+=chunk;if(raw.length>16000){send(413,{error:'Request too large'});return}}const {message}=JSON.parse(raw);if(typeof message!=='string'||!message.trim()||message.length>4000)return send(400,{error:'Invalid message'});recent.push(now);hits.set('global',recent);daily++;
const response=await fetch('https://api.openai.com/v1/responses',{method:'POST',headers:{Authorization:'Bearer '+process.env.OPENAI_API_KEY,'Content-Type':'application/json'},body:JSON.stringify({model:process.env.AI_MODEL,input:message,instructions:'You are Nexora Assistant, an age-appropriate educational and entertainment assistant. The vehicle panels are fictional simulations. Do not provide dangerous vehicle operation instructions.',max_output_tokens:500,store:false}),signal:AbortSignal.timeout(30000)});if(!response.ok)return send(502,{error:'AI provider unavailable'});const data=await response.json();const answer=(data.output||[]).flatMap(o=>o.content||[]).filter(x=>x.type==='output_text').map(x=>x.text).join('\n');return send(200,{answer:answer||'No text response received'});
}catch{return send(400,{error:'Request could not be completed'})}
});server.listen(process.env.PORT||3000,'0.0.0.0');