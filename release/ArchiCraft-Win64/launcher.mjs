import fs from 'node:fs'
import path from 'node:path'
import os from 'node:os'
import {spawnSync,spawn} from 'node:child_process'
import {createWebRelay,readStudioBuild} from './Archivox/apps/web/server.mjs'
const root=import.meta.dirname
process.chdir(root)
const home=path.resolve(process.env.ARCHICRAFT_HOME||path.join(os.homedir(),'ArchiCraft'))
const dir=path.join(home,'schematics'),node=process.execPath,bridge=path.join(root,'ArchiCraft','bridge.mjs')
const open=s=>spawn('explorer.exe',[s],{stdio:'ignore',detached:true}).unref()
fs.mkdirSync(dir,{recursive:true})
for(const file of fs.readdirSync('samples').filter(f=>f.endsWith('.schem'))){
 const dest=path.join(dir,file)
 if(!fs.existsSync(path.join(home,'bridge','.removed-'+file.slice(0,-6)))&&!fs.existsSync(dest))fs.copyFileSync(path.join('samples',file),dest,fs.constants.COPYFILE_EXCL)
}
const conf='[mcp_servers.archivox]\nurl = "http://127.0.0.1:4194/mcp"\n\n[mcp_servers.archicraft]\ncommand = '+JSON.stringify(node)+'\nargs = ['+JSON.stringify(bridge)+']\n'
fs.writeFileSync(path.join(home,'mcp-example.toml'),conf)
const run=spawnSync(node,[bridge,'catalog'],{encoding:'utf8'})
console.log(run.stdout,dir)
if(run.stderr)console.error(run.stderr)
if(run.status!==0||run.error)throw run.error||Error('Blueprint conversion failed')
const mode=process.argv[2]
if(mode==='refresh'){if(run.stderr)process.exitCode=1}
else if(mode==='folder')open(dir)
else{
 const port=mode==='test'?42941:4194,url='http://127.0.0.1:'+port
 const check=async()=>{try{let s=await(await fetch(url+'/health',{signal:AbortSignal.timeout(1200)})).json();return s.ok&&s.surface==='web'&&s.accepting&&s.service==='voxel-studio-relay'}catch{return false}}
 if(!(await check())){
 const serveUi=await readStudioBuild(path.join(root,'Archivox/apps/studio/dist'))
 const relay=createWebRelay({port,serveUi})
 await new Promise((resolve,reject)=>{relay.server.once('listening',resolve);relay.server.once('error',reject);relay.listen()})
 if(!(await check()))throw Error('MCP health check failed')
 if(mode==='test'){
 const response=await fetch(url+'/mcp',{method:'POST',headers:{'Content-Type':'application/json',Accept:'application/json, text/event-stream'},body:JSON.stringify({jsonrpc:'2.0',id:1,method:'initialize',params:{protocolVersion:'2025-06-18',capabilities:{},clientInfo:{name:'ArchiCraft',version:'1'}}})})
 if(!(await response.json()).result||!(await fetch(url)).ok)throw Error('MCP test')
 console.log('Studio and MCP OK');relay.server.close();process.exit(0)
 }
 }else if(mode==='test')throw Error('Test port busy')
 console.log(url,'Keep this console open while using Studio.')
 open(url)
}
