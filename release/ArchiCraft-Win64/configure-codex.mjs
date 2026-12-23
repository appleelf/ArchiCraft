import fs from 'node:fs'
import path from 'node:path'
import os from 'node:os'
import {isDeepStrictEqual} from 'node:util'
import {randomUUID} from 'node:crypto'
import toml from './toml/index.cjs'
const root=import.meta.dirname
const dir=path.resolve(process.env.CODEX_HOME||path.join(os.homedir(),'.codex'))
const file=path.join(dir,'config.toml')
const node=path.join(root,'runtime','node.exe'),bridge=path.join(root,'ArchiCraft','bridge.mjs')
const fail=message=>{throw Object.assign(new Error(message),{safe:true})}
const plans={archivox:{url:'http://127.0.0.1:4194/mcp'},archicraft:{command:node,args:[bridge]}}
function update(input){
 const bom=input.startsWith('\uFEFF')?'\uFEFF':''
 const text=input.slice(bom.length),nl=text.includes('\r\n')?'\r\n':'\n'
 let expected
 try{expected=toml.parse(text)}catch{fail('现有配置无法解析，请先检查 TOML 语法。')}
 expected.mcp_servers??={}
 const lines=text.split(/\r?\n/)
 for(const [name,values] of Object.entries(plans)){
  const group='mcp_servers.'+name
  const old=expected.mcp_servers[name]
  if(old&&(typeof old!=='object'||Array.isArray(old)||('url' in old&&name==='archicraft')||('command' in old&&name==='archivox')))fail(group+' 的连接类型不兼容，请检查同名配置。')
  if(old?.enabled===false)values.enabled=true
  if(old&&Object.entries(values).every(([k,v])=>isDeepStrictEqual(old[k],v)))continue
  const header=new RegExp('^\\s*\\[\\s*["\x27]?mcp_servers["\x27]?\\s*\\.\\s*["\x27]?'+name+'["\x27]?\\s*\\]\\s*(?:#.*)?$')
  let start=lines.findIndex(l=>header.test(l))
  if(start<0){
   if(old)fail(group+' 使用了特殊写法，已保留原文件。')
   if(lines.at(-1).trim())lines.push('')
   start=lines.length;lines.push('['+group+']','')
  }
  for(const [key,value] of Object.entries(values)){
   const line=key+' = '+JSON.stringify(value)
   if(!old||!Object.hasOwn(old,key)){lines.splice(start+1,0,line);continue}
   let found=false
   for(let i=start+1;i<lines.length;i++){
    if(/^\s*\[/.test(lines[i]))break
    if(!new RegExp('^\\s*["\x27]?'+key+'["\x27]?\\s*=').test(lines[i]))continue
    let j=i
    for(;j<lines.length;j++){
     let parsed
     try{parsed=toml.parse(lines.slice(i,j+1).join(nl))}catch{continue}
     if(!isDeepStrictEqual(parsed[key],old[key]))break
     const comment=lines[j].match(/(?:\]|["']|false)\s*(#.*)$/)?.[1]
     lines.splice(i,j-i+1,line+(comment?' '+comment:''))
     found=true;break
    }
    break
   }
   if(!found)fail(group+' 无法安全更新，已保留原文件。')
  }
  expected.mcp_servers[name]={...old,...values}
 }
 const result=lines.join(nl)
 if(!isDeepStrictEqual(toml.parse(result),expected,true))fail('配置校验未通过，未写入。')
 return bom+result
}
let temp,backup
try{
 console.log('ArchiCraft  |  Codex MCP 配置\n目标文件：'+file)
 for(const p of [node,bridge])if(!fs.existsSync(p))fail('缺少运行文件，请完整解压便携版。')
 fs.mkdirSync(dir,{recursive:true})
 const exists=fs.existsSync(file)
 if(exists&&!fs.lstatSync(file).isFile())fail('目标不是普通文件，请检查配置路径。')
 const raw=exists?fs.readFileSync(file):Buffer.alloc(0)
 const before=new TextDecoder('utf8',{fatal:true,ignoreBOM:true}).decode(raw)
 const after=update(before)
 if(after!==before){
  temp=file+'.'+randomUUID()+'.tmp'
  fs.writeFileSync(temp,after,{flag:'wx',mode:0o600})
  if(update(fs.readFileSync(temp,'utf8'))!==after)fail('复核失败。')
  if(exists){
   backup=file+'.archicraft-'+new Date().toISOString().replace(/[:.]/g,'-')+'.bak'
   fs.writeFileSync(backup,raw,{flag:'wx',mode:0o600})
   console.log('已备份：'+backup)
   if(!fs.readFileSync(file).equals(raw))fail('配置正在被其他程序修改，请重试。')
   fs.renameSync(temp,file)
  }else{fs.copyFileSync(temp,file,fs.constants.COPYFILE_EXCL)}
  console.log('已配置 archivox 和 archicraft。请完全退出并重新启动 Codex。')
 }else console.log('配置已是最新，无需修改。')
 console.log('使用时运行 01，保持网页和终端打开。测试提示词：读取当前工程，不修改场景。')
}catch(e){console.error(e.safe?e.message:'配置失败，请检查目录权限、文件编码和配置格式。',e.code||'');process.exitCode=1}
finally{if(temp&&fs.existsSync(temp))fs.unlinkSync(temp)}

