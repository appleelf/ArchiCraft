import fs from 'node:fs'
import assert from 'node:assert/strict'
const src=fs.readFileSync('Creative.java','utf8')
let code=src.slice(src.indexOf(' static final class Job{')).replaceAll('net.minecraft.world.entity.LivingEntity','LivingEntity')
let rotate=src.slice(src.indexOf(' static int rotate('),src.indexOf(' static void start('))
let data=[]
for(let file of ['ArchiGate','Pine','Sakura']){
 let {cells,summary}=JSON.parse(fs.readFileSync('bridge/blueprints/'+file+'.json'))
 assert.equal(summary.count,cells.length)
 for(let [x,y,z,id,s]of cells){assert.equal(s.split('[')[0],'minecraft:'+id);data.push([file,x,y,z].join(' '))}
}
fs.mkdirSync('checks',{recursive:true})
fs.writeFileSync('checks/coords.txt',data.join('\n'))
fs.writeFileSync('checks/Verify.java',`
import java.util.*;
import java.nio.file.*;
class Verify {
 static int turns;static String note;static Job job;static class Level{}
 static class ResourceKey<T>{}static ResourceKey<Level> dim=new ResourceKey<>();
 record BlockPos(int n){int m_123342_(){return 70;}}
 record BlockState(String id){boolean m_60795_(){return id.equals("air");}String m_60734_(){return id;}boolean m_155947_(){return false;}}
 record AABB(BlockPos p){}static class LivingEntity{}
 static class BuiltInRegistries{static BuiltInRegistries f_256975_=new BuiltInRegistries();String m_7981_(String s){return s;}}
 static class IntegratedServer{
 int conflict=-1,unloaded=-1,placed;boolean creative=true,lan;
 Set<BlockPos> done=new HashSet<>();
 IntegratedServer m_6846_(){return this;}IntegratedServer m_11259_(UUID u){return this;}
 boolean m_6992_(){return lan;}boolean m_7500_(){return creative;} IntegratedServer m_284548_(){return this;}
 ResourceKey<Level> m_46472_(){return dim;}boolean m_46805_(BlockPos p){return p.n!=unloaded;}
 boolean m_151562_(int y){return false;}IntegratedServer m_6857_(){return this;}boolean m_61937_(BlockPos pos){return true;}
 BlockState m_8055_(BlockPos p){return new BlockState(p.n==conflict?"obsidian":done.contains(p)?"stone":"air");}
 List<Object> m_45933_(Object o,AABB b){return List.of();}
 boolean m_7731_(BlockPos p,BlockState b,int flags){placed++;return done.add(p);}
 }
 public static void main(String[] args)throws Exception{
 var points=Files.readAllLines(Path.of("checks/coords.txt"));
 for(turns=0;turns<4;turns++){
 var unique=new HashSet<String>();
 for(String line:points){String[] a=line.split(" ");int x=Integer.parseInt(a[1]),z=Integer.parseInt(a[3]);assert unique.add(a[0]+" "+rotate(x,z)+" "+a[2]+" "+rotate(z,-x));}
 }
 var cells=new ArrayList<Map.Entry<BlockPos,BlockState>>();
 for(int i=0;i<14032;i++)cells.add(Map.entry(new BlockPos(i),new BlockState("stone")));
 for(int mode=0;mode<7;mode++){
 var s=new IntegratedServer();job=new Job(s,UUID.randomUUID(),dim,cells);
 switch(mode){case 1->s.conflict=7;case 2->s.unloaded=9999;case 3->s.lan=true;case 4->s.creative=false;case 6->s.done.add(new BlockPos(42));}
 for(int t=0;t<100&&job!=null;t++){if(mode==5&&s.placed>0)job.cancel=true;job.run();}
 if(mode==1){assert !s.done.contains(new BlockPos(7));assert s.done.contains(new BlockPos(14031));assert note.contains("跳过 1 格");s.conflict=-1;job=new Job(s,UUID.randomUUID(),dim,cells);for(int t=0;t<100&&job!=null;t++)job.run();assert s.done.size()==14032;assert note.contains("已放 1 格");continue;}assert job==null;assert s.placed==(mode==0?14032:mode==5?384:(mode==6||mode==1)?14031:0):mode+" "+s.placed;
 }
 System.out.println("OK 4 rotations, 7 simulated server tests");
 }
`+rotate+code)
