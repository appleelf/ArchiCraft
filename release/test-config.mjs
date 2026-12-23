import fs from 'node:fs'
import path from 'node:path'
import os from 'node:os'
import assert from 'node:assert/strict'
import {spawnSync} from 'node:child_process'
const root=path.resolve(process.argv[2]||'ArchiCraft-Win64')
const dir=fs.mkdtempSync(path.join(os.tmpdir(),'中文 配置-')),file=path.join(dir,'config.toml')
function run(ok=true){
 const r=spawnSync(path.join(root,'runtime/node.exe'),[path.join(root,'configure-codex.mjs')],{env:{...process.env,CODEX_HOME:dir},encoding:'utf8'})
 if((r.status===0)!==ok)throw Error(r.stdout+r.stderr)
 return fs.readFileSync(file,'utf8')
}
const fresh=run();assert.equal(run(),fresh);assert.equal(fs.readdirSync(dir).length,1)
const original=`# preserved
[mcp_servers.extra]
command = 'other'
[mcp_servers.archivox]
url = 'http://127.0.0.1:4189/mcp' # old
enabled = false
[mcp_servers.archicraft]
command = 'previous'
args = [
 'old path'
]
[mcp_servers.archicraft.env]
EXAMPLE = 'test'
[windows]
sandbox='elevated'
`.replaceAll('\n','\r\n')
fs.writeFileSync(file,original)
let updated=run()
for(let t of ['# preserved','4194/mcp','enabled = true','EXAMPLE','elevated','other','# old','bridge.mjs'])assert(updated.includes(t))
assert.equal(run(),updated)
assert.equal(fs.readFileSync(path.join(dir,fs.readdirSync(dir).find(x=>x.endsWith('.bak'))),'utf8'),original)
for(const bad of ['[broken','[mcp_servers.archicraft]\nurl="http://localhost"']){
 fs.writeFileSync(file,bad);assert.equal(run(false),bad)
}
console.log('fresh, idempotent, migration, backup, preservation, rejection OK')
