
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
 static int rotate(int x,int z){return switch(turns){case 1->-z;case 2->-x;case 3->z;default->x;};}
 static final class Job{
 final IntegratedServer srv; final UUID owner;final ResourceKey<Level> dim;final List<Map.Entry<BlockPos,BlockState>> cells;
 int skipped; volatile int checked,placed,cursor;volatile boolean cancel;
 Job(IntegratedServer s,UUID u,ResourceKey<Level>d,List<Map.Entry<BlockPos,BlockState>> c){srv=s;owner=u;dim=d;cells=c;}
 void finish(String result){note=result+" · 已放 "+placed+" 格 · 跳过 "+skipped+" 格";job=null;}
 void run(){
 var p=srv.m_6846_().m_11259_(owner);
 if(cancel||srv.m_6992_()||p==null||!p.m_7500_()||p.m_284548_().m_46472_()!=dim){finish("已停止");return;}
 var level=p.m_284548_();
 boolean scan=checked<cells.size();
 for(int n=0;n<(scan?3000:384);n++){
 int i=scan?checked:cursor;
 if(i==cells.size())break;
 var cell=cells.get(i);var pos=cell.getKey();var target=cell.getValue();
 if(cancel){finish("已停止");return;}
 if(!level.m_46805_(pos)||level.m_151562_(pos.m_123342_())||!level.m_6857_().m_61937_(pos)){finish("范围未加载或越界");return;}
 if(scan){checked++;continue;}
 cursor++;
 var old=level.m_8055_(pos);
 if(!old.m_60795_()&&old.m_60734_()!=target.m_60734_()){skipped++;continue;}
 if(old.m_60795_()&&((target.m_155947_()&&!Set.of("minecraft:furnace","minecraft:campfire").contains(BuiltInRegistries.f_256975_.m_7981_(target.m_60734_()).toString()))||level.m_45933_(null,new AABB(pos)).stream().anyMatch(e->e instanceof LivingEntity))){skipped++;continue;}
 if(old.m_60795_()){
 if(!level.m_7731_(pos,target,2|16)){skipped++;continue;}
 placed++;
 }
 }
 if(cursor==cells.size())finish(skipped>0?"本轮结束":"建造完成");
 }
 }
}



