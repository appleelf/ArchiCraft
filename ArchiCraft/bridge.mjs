import fs from 'node:fs'
import {thumbnail} from './thumbnail.mjs'
import {decodeSchematic} from '../Archivox/packages/schematic/src/index.ts'
import {fileURLToPath} from 'node:url'
import readline from 'node:readline'
import {randomUUID} from 'node:crypto'
import os from 'node:os'
import path from 'node:path'
const home=path.resolve(process.env.ARCHICRAFT_HOME||path.join(os.homedir(),'ArchiCraft'))
fs.mkdirSync(path.join(home,'schematics'),{recursive:true})
fs.mkdirSync(path.join(home,'bridge'),{recursive:true})
process.chdir(home)
const read=f=>JSON.parse(fs.readFileSync('bridge/'+f+'.json','utf8'))
const save=(f,v)=>{let dest='bridge/'+f+'.json',tmp=dest+randomUUID();fs.writeFileSync(tmp,JSON.stringify(v));fs.renameSync(tmp,dest)}
const vanilla=new Set(JSON.parse(fs.readFileSync(new URL('./vanilla.json',import.meta.url),'utf8')));vanilla.add('air')
const choices=['cobblestone','stone','stone_bricks','deepslate_tiles','spruce_planks','oak_planks','birch_planks','dark_oak_planks','dirt','andesite','granite','polished_andesite','white_concrete','bricks','glass','cobbled_deepslate']
const omit=/^(water|lava|air|.*_air|grass|fern|pink_petals|lily_pad|.*_leaves|lantern|.*_carpet|poppy|.*_fence|.*_trapdoor|campfire|.*_wall|torch|.*_torch|.*_door|.*_sapling|.*_button|.*_pressure_plate|.*_sign|vine|.*_bed|.*_rail|rail|.*_banner|.*_candle|.*_coral.*|.*_head|.*_skull|ladder|chain|iron_bars|.*_pane)$/
async function plan({file='Sakura',mode='single',material='cobblestone',trim=0,preview=false}){
 if(!/^[\p{L}\p{N}_ -]{1,80}$/u.test(file)||!['single','exact','stock'].includes(mode)||!choices.includes(material)||!Number.isInteger(trim)||trim<0)throw Error('Invalid plan')
 const {blocks,size,warnings}=await decodeSchematic(fs.readFileSync('schematics/'+file+'.schem'))
 if(warnings.length||blocks.length>100000)throw Error('Unsupported or oversized schematic '+warnings.slice(0,3))
 let bad=[...new Set(blocks.filter(b=>!b.state.startsWith('minecraft:')||!vanilla.has(b.state.slice(10).split('[')[0])).map(b=>b.state))]
 if(bad.length)throw Error('Unsupported: '+bad.slice(0,12))
 let status;try{status=read('status')}catch{}
 let fresh=status?.online&&Math.abs(Date.now()-status.time)<5000
 if(mode==='stock'&&!fresh)throw Error('Enter a world with ArchiCraft first')
 const stock=fresh?{...status.inventory}:{},need={},missing={},cells=[],skipped={}
 for(let {x,y,z,state} of blocks.sort((a,b)=>a.y-b.y||a.z-b.z||a.x-b.x)){
 if(y<trim)continue
 let id=state.slice(10).split('[')[0]
 if(mode!=='exact'&&omit.test(id)){skipped[id]=(skipped[id]||0)+1;continue}
 let target=mode==='exact'?id:material
 if(mode==='stock')target=[id,material,...choices].find(k=>choices.includes(k)&&stock[k]>0)??material
 const slab=id.endsWith('_slab'),n=slab&&state.includes('type=double')?2:1
 if(slab&&mode!=='exact'){
  const variant=material.replace(/(_planks|_log|(?<=brick|tile)s)$/,'')+'_slab'
  target=mode==='stock'?[id,...Object.keys(stock).sort()].find(k=>vanilla.has(k)&&k.endsWith('_slab')&&stock[k]>=n)??id:vanilla.has(variant)?variant:id
 }
 let lack=n-Math.max(0,stock[target]||0)
 if(fresh&&lack>0)missing[target]=(missing[target]||0)+lack
 stock[target]=(stock[target]||0)-n;need[target]=(need[target]||0)+n
 cells.push([x-Math.floor(size.width/2),y-trim,z,target,mode==='exact'?state:'minecraft:'+target+(slab?state.slice(10+id.length):'')])
 }
 if(!cells.length)throw Error('Empty plan')
 let summary={file,mode,material,trim,size,count:cells.length,need,missing:fresh?missing:null,skipped}
 if(!preview)thumbnail(process.argv[2]==='catalog'?'bp-'+file:'active',{summary,cells})
 if(!preview)save(process.argv[2]==='catalog'?'blueprints/'+file:'plan',{id:randomUUID(),summary,cells})
 return summary
}
const tools=[
 ['archi_status','Read live vanilla inventory, placement progress and anchor',{}],
 ['archi_plan','Prepare a local .schem from schematics. F6 confirms in game. exact checks block IDs only. single/stock approximate shell, omit foliage and decor.',{file:{type:'string'},mode:{enum:['single','stock','exact'],type:'string'},material:{type:'string',enum:choices},trim:{type:'integer',minimum:0},preview:{type:'boolean'}}],
 ['archi_pause','Clear current projection and stop building',{}]
].map(([name,description,properties])=>({name,description,inputSchema:{type:'object',properties,additionalProperties:false}}))
async function call(n,a){if(n==='archi_plan')return plan(a);if(n==='archi_status'){if(!fs.existsSync('bridge/status.json'))return {online:false};let s=read('status');return {...s,online:s.online&&Math.abs(Date.now()-s.time)<5000}}if(n==='archi_pause'){save('stop',{time:Date.now()});return 'stop requested'}throw Error('Unknown tool')}
if(process.argv[2]==='catalog'){fs.mkdirSync('bridge/blueprints',{recursive:true});for(let f of fs.readdirSync('schematics').filter(f=>f.endsWith('.schem'))){try{console.log(f,(await plan({file:f.slice(0,-6),mode:'exact'})).count)}catch(e){console.error(String(e))}}}else if(process.argv[2])console.log(await plan(JSON.parse(process.argv[2])))
else for await(let line of readline.createInterface({input:process.stdin})){
 let q;try{q=JSON.parse(line);if(q.id===undefined)continue
 let send=o=>console.log(JSON.stringify({jsonrpc:'2.0',id:q.id,...o}))
 if(q.method==='initialize')send({result:{protocolVersion:q.params.protocolVersion,capabilities:{tools:{}},serverInfo:{name:'archicraft',version:'0.1.0'}}})
 else if(q.method==='tools/list')send({result:{tools}})
 else if(q.method==='ping')send({result:{}})
 else if(q.method==='tools/call'){try{send({result:{content:[{type:'text',text:JSON.stringify(await call(q.params.name,q.params.arguments||{}))}]}})}catch(e){send({result:{isError:true,content:[{type:'text',text:String(e)}]}})}}
 else send({error:{code:-32601,message:'Unknown method'}})
 }catch(e){console.error(String(e))}}



