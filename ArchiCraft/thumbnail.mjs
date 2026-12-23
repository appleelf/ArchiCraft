import fs from 'node:fs'
import {deflateSync,crc32} from 'node:zlib'
const palette={lapis_block:'214396',birch_leaves:'64974c',cornflower:'5173ff',oxeye_daisy:'ffffed',blue_carpet:'3454cc',oak_log:'6f522b',smooth_quartz:'fffaf2',quartz_bricks:'e9dfdd',quartz_stairs:'fff5f0',pink_concrete:'eb86aa',pink_terracotta:'ad5064',cherry_planks:'ffb4c7',cherry_log:'513741',white_terracotta:'ffe2dc',gold_block:'fbb548',ochre_froglight:'ffe989',light_blue_stained_glass:'5a98b9',blue_terracotta:'584660',calcite:'f8eff5',quartz_pillar:'fffaff',spruce_leaves:'284949',azalea_leaves:'588952',flowering_azalea_leaves:'749b5d',cherry_leaves:'ffa3c8',dark_oak_planks:'68434b',moss_block:'649347',pearlescent_froglight:'fff3bc',grass_block:'88b969',polished_blackstone_wall:'303143',light_blue_concrete:'4095c4',water:'52bfdb',pink_tulip:'ff65a4',white_tulip:'ffffff',pink_wool:'ff86ad',bookshelf:'996442',pink_carpet:'ff99ab'}
Object.assign(palette,{cobblestone:'858790',sea_lantern:'a0ffff',white_concrete:'eff4ff',black_concrete:'222532',blue_concrete:'3454cc',yellow_concrete:'ffc628',iron_block:'dedfe8',orange_concrete:'ff8615',gray_concrete:'444454',light_gray_concrete:'aaa8b2',tinted_glass:'293754',red_concrete:'e6363b',deepslate_tiles:'37364a',deepslate_tile_stairs:'37364a',spruce_planks:'90613e',oak_planks:'cea56a',glass:'91d1eb',white_stained_glass:'accfe0',stripped_dark_oak_log:'61412f',dark_oak_log:'422822',stripped_mangrove_log:'ac423a',mangrove_planks:'a64649',stone_bricks:'9699a8',spruce_log:'634129',stripped_spruce_log:'765039',polished_blackstone_bricks:'24233a',bricks:'ad5844'})
function int(n){let b=Buffer.alloc(4);b.writeUInt32BE(n);return b}
function chunk(name,data){let p=Buffer.concat([Buffer.from(name),data]);return Buffer.concat([int(data.length),p,int(crc32(p))])}
export function thumbnail(file,doc){
 const {cells,summary}=doc,w=320,h=144,stride=w*4+1,png=Buffer.alloc(h*stride)
 let angle=summary.file==='SU7UltraXL'?.56:.32,s=Math.sin(angle),c=Math.cos(angle),t=.37
 let project=(x,y,z)=>[x*c-z*s,-.93*y-t*(x*s+z*c)]
 let x0=Infinity,y0=Infinity,x1=-Infinity,y1=-Infinity
 const visible=cells.filter(([x,y,z])=>summary.file!=='Falcon01'||z>=32)
 let items=visible.length?visible:cells
 let occ=new Set()
 for(let [x,y,z]of items){let [u,v]=project(x,y,z);x0=Math.min(x0,u-s);x1=Math.max(x1,u+c);y0=Math.min(y0,v-.93-t*(s+c));y1=Math.max(y1,v);occ.add([x,y,z].join())}
 let scale=Math.min((w-15)/(x1-x0),(h-10)/(y1-y0))
 const faces=[[[0,0,0],[1,0,0],[1,1,0],[0,1,0]],[[0,0,0],[0,1,0],[0,1,1],[0,0,1]],[[0,1,0],[1,1,0],[1,1,1],[0,1,1]]].map(face=>face.map(p=>project(...p).map(n=>n*scale)))
 let sorted=[...items].sort((a,b)=>s*(b[0]-a[0])+c*(b[2]-a[2])+t*(a[1]-b[1]))
 for(let [x,y,z,id]of sorted){
 let [u,v]=project(x,y,z),ox=w/2+(u-(x0+x1)/2)*scale,oy=h/2+(v-(y0+y1)/2)*scale
 let color=parseInt(palette[id]||(id.includes('leaves')?'6a9a55':id.includes('wood')||id.includes('planks')?'b47b46':'9198a6'),16)
 for(let i=0;i<3;i++){
 if(occ.has([x-(i===1),y+(i===2),z-(i===0)].join()))continue
 let face=faces[i],k=[.92,.7,1.09][i]
 let rgba=Buffer.from([16,8,0].map(n=>Math.min(255,Math.round((color>>n&255)*k))).concat(255))
 for(let row=Math.floor(oy-scale*1.5);row<=Math.ceil(oy);row++){
 let lo=Infinity,hi=-Infinity
 for(let j=0;j<4;j++){let [a,b]=face[j],[e,f]=face[(j+1)%4],q=row+.5-oy
 if((b<=q)!==(f<=q)){let m=ox+a+(e-a)*(q-b)/(f-b);lo=Math.min(lo,m);hi=Math.max(hi,m)}}
 if(hi>=lo&&row>=0&&row<h)png.fill(rgba,row*stride+1+4*Math.max(0,Math.floor(lo)),row*stride+1+4*Math.min(w,Math.ceil(hi)))
 }
 }}
 const dir='bridge/thumbs';fs.mkdirSync(dir,{recursive:true})
 let dest=dir+'/'+file
 fs.writeFileSync(dest+'.png',Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),chunk('IHDR',Buffer.concat([int(w),int(h),Buffer.from([8,6,0,0,0])])),chunk('IDAT',deflateSync(png)),chunk('IEND',Buffer.alloc(0))]))
 fs.writeFileSync(dest+'.meta',JSON.stringify({file:summary.file,mode:summary.mode,count:cells.length,size:summary.size}))
}

