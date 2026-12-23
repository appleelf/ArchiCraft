package archicraft;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

import org.lwjgl.glfw.GLFW;

public class ArchiCraft {
 public static class Client {public static boolean openPressed;
 public static boolean recovering(){return Survival.active&&Survival.mining&&Survival.breaking!=null;}
 public static void changed(net.minecraft.class_2338 p,net.minecraft.class_2680 after){
  if(!Survival.halves.isEmpty()&&Survival.halves.get(p)!=after)Survival.halves.remove(p);
  if(!Survival.props.isEmpty()&&Survival.props.containsKey(p)){
   if(p.equals(Survival.breaking)&&after.method_26215())return;
   if(after!=Survival.props.get(p))Survival.lost=true;
  }
 }
 public static void hud(net.minecraft.class_332 graphics){
  var mc=net.minecraft.class_310.method_1551();
  if(mc.field_1690.field_1842||mc.field_1755!=null||plan.isEmpty()||!Survival.survival())return;
  var g=graphics;int width=g.method_51421(),h=g.method_51443(),w=Math.min(184,width-14);
  int x=width-w-6,y=Math.max(6,h-134);
  if(width<540){w=138;x=width-w-5;y=Math.max(5,h-150);}
  List<String> rows=new ArrayList<>();
  rows.add((Creative.skipMissing?"自动跳过 · 缺料 ":"缺料 ")+shortage+"  ·  被挡 "+blocked);
  if(shortage>0)left.entrySet().stream().filter(q->q.getValue()>inventory.getOrDefault(q.getKey(),0))
    .sorted(Comparator.<Map.Entry<String,Integer>>comparingInt(q->q.getValue()-inventory.getOrDefault(q.getKey(),0)).reversed())
    .limit(3).forEach(q->rows.add(Survival.label(q.getKey())+" ×"+(q.getValue()-inventory.getOrDefault(q.getKey(),0))));
  if(Survival.scaffoldNeed>0)rows.add("本次垫脚需 "+Survival.scaffoldNeed+" 块 · Del 补给");
  if(Survival.usePack()&&(!Creative.skipMissing&&shortage>0||Survival.scaffoldNeed>0))rows.add("Del 精妙背包 · 瞄准箱子优先");
  var box=Survival.supply;
  if(!Creative.skipMissing)rows.add(box==null?"补给点未找到":"补给箱 "+Survival.xyz(box));
  if(box!=null&&shortage>0&&!Creative.skipMissing){
   var p=mc.field_1724.method_24515();
   int dx=Survival.x(box)-Survival.x(p),dz=Survival.z(box)-Survival.z(p),dy=Survival.y(box)-Survival.y(p);
   String dir=(dx==0?"":(dx<0?"西":"东")+Math.abs(dx)+" ")+(dz==0?"":(dz<0?"北":"南")+Math.abs(dz)+" ")+(dy==0?"":(dy<0?"下":"上")+Math.abs(dy));
   rows.add((Survival.chest()?"补料后 Del ":"白框放箱 ")+(dir.isEmpty()?"脚下":dir));
  }
  g.method_25294(x,y,x+w,y+rows.size()*12+7,0xc8121d30);
  for(int i=0;i<rows.size();i++)g.method_51433(mc.field_1772,mc.field_1772.method_27523(rows.get(i),w-10),x+5,y+4+i*12,i==0?Creative.white:i>=rows.size()-(box!=null&&shortage>0&&!Creative.skipMissing?2:1)?0xffffffff:0xffffc983,false);
 }

 static final Set<net.minecraft.class_2338> conflicts=new LinkedHashSet<>();
 static final Set<String> soft=Set.of("minecraft:grass","minecraft:fern","minecraft:dirt","minecraft:grass_block","minecraft:coarse_dirt");
 static net.minecraft.class_2338 digging;
 static int hold;
 static boolean released=true;
 static void release(){hold=0;digging=null;released=true;}
 static boolean canClear(String current,String wanted,boolean entity,boolean leaves,boolean persistent,boolean fluid){
 return wanted!=null&&!current.equals("minecraft:"+wanted)&&!entity&&!fluid&&
 (soft.contains(current)||(current.startsWith("minecraft:")&&leaves&&!persistent));
 }
 static boolean tryClear(net.minecraft.class_310 mc,boolean key){
 if(!key){release();return false;}
 if(!released)return true;
 if(!Creative.allowed(mc)||Creative.job!=null||!(mc.field_1765 instanceof net.minecraft.class_3965 hit)||hit.method_17783()!=net.minecraft.class_239.class_240.field_1332){
 hold=0;digging=null;return false;}
 var pos=hit.method_17777();
 if(!conflicts.contains(pos)){hold=0;digging=null;return false;}
 var state=mc.field_1687.method_8320(pos);
 String current=net.minecraft.class_7923.field_41175.method_10221(state.method_26204()).toString();
 boolean leaves=state.method_26204() instanceof net.minecraft.class_2397;
 if(!canClear(current,plan.get(pos),state.method_31709(),leaves,leaves&&state.method_11654(net.minecraft.class_2397.field_11200),!state.method_26227().method_15769())||
 mc.field_1724.method_19538().method_1025(net.minecraft.class_243.method_24953(pos))>25||mc.field_1724.method_24515().method_10074().equals(pos)){
 hold=0;digging=null;msg("受保护或距离过远 · 保留 "+current);return true;}
 if(!pos.equals(digging)){hold=0;digging=pos;}
 if(++hold<16){msg("清除 "+current+"  "+(hold*100/16)+"% · 松开取消");return true;}
 released=false;
 if(mc.field_1761.method_2910(pos,hit.method_17780()))mc.field_1724.method_6104(net.minecraft.class_1268.field_5808);
 msg("已尝试清障 · 松开按键后 Del 补建");return true;
 }
 static final Path root=Path.of(System.getenv().getOrDefault("ARCHICRAFT_HOME",System.getProperty("user.home")+"/ArchiCraft"),"bridge");
 static final Gson gson=new Gson();
 static final Set<String> safe=Materials.allowed;
 static Map<net.minecraft.class_2338,String> plan=new LinkedHashMap<>();
 static final List<net.minecraft.class_2338> nearby=new ArrayList<>();
 static final Map<String,Integer> inventory=new TreeMap<>(),left=new TreeMap<>();
 public static void buildKey(long window){
  var mc=net.minecraft.class_310.method_1551();
  if(mc.field_1755==null&&mc.method_22683().method_4490()==window&&!plan.isEmpty())Survival.pressed=true;
 }
 static int pendingX,pendingZ,offsetX,offsetZ,showOffset;

 static int[] delta(int key,int fx,int fz){
 int forward=key==328?1:key==322?-1:0;
 int right=key==326?1:key==324?-1:0;
 return new int[]{forward*fx-right*fz,forward*fz+right*fx};
 }
 public static boolean nudge(long window,int key,int action){
 if(plan.isEmpty()||action==GLFW.GLFW_RELEASE)return false;
 var mc=net.minecraft.class_310.method_1551();
 if(mc.field_1755!=null||mc.field_1724==null||mc.method_22683().method_4490()!=window)return false;
 if(action==GLFW.GLFW_PRESS&&Creative.job==null&&!Survival.started){
 if(key==325){toggleLock=true;return true;}
 var shift=delta(key,0,1);
 pendingX+=shift[0];pendingZ+=shift[1];
 }
 return true;
 }
 static boolean following,toggleLock;
 static Facing pivot,reference;
 static String followLabel(){return following?"跟随中 · 小键盘5锁定":"已固定 · 小键盘5跟随";}
 static void beginFollow(net.minecraft.class_2338 base,int dx,int dz){
  pivot=reference=new Facing(base.method_10263(),base.method_10264(),base.method_10260(),dx,dz);
  following=true;toggleLock=false;
 }
 static net.minecraft.class_2338 relocate(net.minecraft.class_2338 p,Facing a,Facing b){
  int x=p.method_10263(),z=p.method_10260();
  if(a.dx()==b.dx()&&a.dz()==b.dz())return p.method_10069(b.x()-a.x(),b.y()-a.y(),b.z()-a.z());
  int u=a.localX(x,z),v=a.localZ(x,z);
  return new net.minecraft.class_2338(b.x()+b.dz()*u+b.dx()*v,p.method_10264()+b.y()-a.y(),b.z()+b.dz()*v-b.dx()*u);
 }
 static void follow(net.minecraft.class_310 mc,boolean commit)throws Exception{
  if(pivot==null||Creative.job!=null||Survival.started||plan.isEmpty())return;
  boolean toggle=toggleLock;toggleLock=false;
  if(toggle&&!following){following=true;toggle=false;showOffset=0;}
  boolean nudge=pendingX!=0||pendingZ!=0;
  if(!following&&!nudge)return;
  if(nudge){offsetX+=pendingX;offsetZ+=pendingZ;pendingX=pendingZ=0;showOffset=18;}
  var playerNow=mc.field_1724;var base=playerNow.method_24515();
  if(following){
   var dir=playerNow.method_5735();int dx=dir.method_10148(),dz=dir.method_10165();
   int slide=Facing.side(playerNow.method_36454(),dx,dz,Creative.distance);
   reference=new Facing(base.method_10263(),base.method_10264(),base.method_10260(),dx,dz).offset(slide,0);
  }
  Facing next=reference.offset(offsetX,offsetZ);
  if(commit||toggle){following=false;showOffset=0;}
  if(next.equals(pivot))return;
  Facing old=pivot;
  int turn=old.turnTo(next);
  var rot=net.minecraft.class_2470.values()[turn];
  var moved=new LinkedHashMap<net.minecraft.class_2338,String>(plan.size()*4/3+1);
  var states=new LinkedHashMap<net.minecraft.class_2338,net.minecraft.class_2680>(Creative.states.size()*4/3+1);
  var rotated=new IdentityHashMap<net.minecraft.class_2680,net.minecraft.class_2680>();
  for(var e:plan.entrySet()){
   var dest=relocate(e.getKey(),old,next);
   moved.put(dest,e.getValue());
   var state=Creative.states.get(e.getKey());
   if(state!=null)states.put(dest,turn==0?state:rotated.computeIfAbsent(state,s->s.method_26186(rot)));
  }
  if(!Survival.original.isEmpty()){
   var raw=new LinkedHashMap<net.minecraft.class_2338,String>(Survival.original.size()*4/3+1);
   Survival.original.forEach((p,k)->raw.put(relocate(p,old,next),k));Survival.original=raw;
  }
  Creative.shell.replaceAll(p->relocate(p,old,next));
  plan=moved;Creative.states=states;pivot=next;
  Survival.fx=next.dx();Survival.fz=next.dz();
  if(Survival.survival()&&!Survival.chest()){
   Survival.selectSupply(new net.minecraft.class_2338(reference.x(),reference.y(),reference.z()),next.dx(),next.dz());
  }
  if(Survival.supply!=null&&Survival.original.containsKey(Survival.supply))Survival.supply=null;
  anchor=new net.minecraft.class_2338(next.x(),next.y(),next.z())+" "+net.minecraft.class_2350.method_50026(next.dx(),0,next.dz());
  release();released=false;Creative.note="";update(mc);
 }
 static int shortage;
 static int tick,done,blocked,unloaded,delay;
 static long stopped;
 static boolean last,held;
 static Object world,player;
 static String name="",anchor="";
 static void clear(){pivot=reference=null;following=toggleLock=false;Survival.reset();pendingX=pendingZ=offsetX=offsetZ=showOffset=0;release();conflicts.clear();Creative.reset();Creative.note="";plan.clear();nearby.clear();left.clear();done=blocked=unloaded=0;name=anchor="";held=false;}
 static void msg(String s){net.minecraft.class_310.method_1551().field_1724.method_7353(net.minecraft.class_2561.method_43470("ArchiCraft | "+s),true);}
 static String key(net.minecraft.class_1799 stack){
 if(stack.method_7960()||!(stack.method_7909() instanceof net.minecraft.class_1747 bi))return "";
 var id=net.minecraft.class_7923.field_41175.method_10221(bi.method_7711());
 if(!net.minecraft.class_7923.field_41178.method_10221(stack.method_7909()).method_12836().equals("minecraft"))return ""; return id.method_12836().equals("minecraft")?id.method_12832():"";
 }
 static void update(net.minecraft.class_310 mc)throws Exception{
 conflicts.clear();inventory.clear();left.clear();nearby.clear();done=blocked=unloaded=0;
 var p=mc.field_1724;
 for(var stack:p.method_31548().field_7547){String id=key(stack);if(!id.isEmpty()&&!stack.method_7985())inventory.merge(id,stack.method_7947(),Integer::sum);}
 double best=Double.MAX_VALUE;net.minecraft.class_2338 nearest=null;
 for(var e:plan.entrySet()){
 var pos=e.getKey();
 if(!mc.field_1687.method_22340(pos)){unloaded++;continue;}
 var state=mc.field_1687.method_8320(pos);
 if(!state.method_26215()&&!Survival.partial(pos)){
 if(net.minecraft.class_7923.field_41175.method_10221(state.method_26204()).toString().equals("minecraft:"+e.getValue())&&
 Survival.sameShape(pos,state))done++;else {blocked++;conflicts.add(pos);}
 continue;}
 left.merge(e.getValue(),Survival.required(pos),Integer::sum);
 double dist=p.method_19538().method_1025(net.minecraft.class_243.method_24953(pos));
 if(dist<best){best=dist;nearest=pos;}
 if(dist<=256)nearby.add(pos);
 }
 if(nearby.isEmpty()&&nearest!=null)nearby.add(nearest);
 Map<String,Integer> missing=new TreeMap<>();
 shortage=0;
 if(!p.method_7337())for(var e:left.entrySet()){
 int deficit=e.getValue()-inventory.getOrDefault(e.getKey(),0);
 if(deficit>0){missing.put(e.getKey(),deficit);shortage+=deficit;}
 }
 Map<String,Object> out=new LinkedHashMap<>();
 out.put("skipMissing",Creative.skipMissing);out.put("online",true);out.put("version","0.5.18");out.put("creativeLocal",Creative.allowed(mc));out.put("building",Creative.job!=null||Survival.active);out.put("survival",Survival.status);out.put("supply",Survival.xyz(Survival.supply));out.put("scaffoldChoice",Creative.propChoice==0?"auto":Survival.pillarBlocks.get(Creative.propChoice-1));out.put("scaffoldNeed",Survival.scaffoldNeed);out.put("temporary",Survival.props.size());out.put("result",Creative.note);out.put("time",System.currentTimeMillis());out.put("inventory",inventory);out.put("position",p.method_24515().toString());out.put("anchor",anchor);out.put("following",following);out.put("offsetX",offsetX);out.put("offsetZ",offsetZ);out.put("file",name);out.put("total",plan.size());out.put("done",done);out.put("blocked",blocked);out.put("conflicts",conflicts.stream().limit(50).map(b->b.toString()).toList());out.put("unloaded",unloaded);out.put("remaining",left);out.put("missing",missing);
 Files.createDirectories(root);Files.writeString(root.resolve("status.tmp"),gson.toJson(out));Files.move(root.resolve("status.tmp"),root.resolve("status.json"),StandardCopyOption.REPLACE_EXISTING);
 }
 static net.minecraft.class_2338 target(net.minecraft.class_310 mc){
 if(mc.field_1765 instanceof net.minecraft.class_3965 hit && hit.method_17783()==net.minecraft.class_239.class_240.field_1332)return hit.method_17777().method_10093(hit.method_17780());
 return null;
 }
 static void place(net.minecraft.class_310 mc,net.minecraft.class_2338 pos,String id){
 var p=mc.field_1724;var stack=p.method_6047();
 if(!safe.contains(id)||!key(stack).equals(id)||stack.method_7985()||!mc.field_1687.method_8320(pos).method_26215())return;
 if(!(mc.field_1765 instanceof net.minecraft.class_3965 hit)||mc.field_1687.method_8320(hit.method_17777()).method_45474())return;
 if(BlockRules.canPlace(mc,pos,hit)&&mc.field_1761.method_2896(p,net.minecraft.class_1268.field_5808,hit).method_23665())p.method_6104(net.minecraft.class_1268.field_5808);
 delay=6;
 }
 public static void onTick(){
 var mc=net.minecraft.class_310.method_1551();var p=mc.field_1724;
 if(world!=mc.field_1687||player!=p){clear();Materials.ready=false;world=mc.field_1687;player=p;}
 if(p==null||world==null||mc.field_1761==null)return;
 try{
 if(!Materials.ready)BlockRules.refresh();
 tick++;if(delay>0)delay--;
 long win=mc.method_22683().method_4490();
 if(!plan.isEmpty()&&Survival.mc!=null&&Survival.survival()!=!Survival.original.isEmpty()&&(Survival.survival()||Creative.allowed(mc))){
  clear();msg("模式已变化 · 请 Ins 重新定位");return;
 }
 boolean ready=mc.field_1755==null&&GLFW.glfwGetWindowAttrib(win,GLFW.GLFW_FOCUSED)==1;
 boolean f6=GLFW.glfwGetKey(win,260)==1;
 boolean load=ready&&((f6&&!last)||openPressed);openPressed=false;last=f6;
 boolean down=GLFW.glfwGetKey(win,261)==1, press=down&&!Creative.f7;Creative.f7=down;
 if(load&&Creative.job==null){if(Survival.active||!Survival.props.isEmpty()){msg("请先 Del 暂停并回收垫脚");return;}BlockRules.refresh();mc.method_1507(new Creative());return;}
 if(load||tick%10==0){
 Path stop=root.resolve("stop.json");long time=Files.exists(stop)?Files.getLastModifiedTime(stop).toMillis():0;
 if(time!=stopped){stopped=time;if(!load)clear();}
 update(mc);}
 boolean tapped=Survival.pressed;Survival.pressed=false;
 if(!Creative.allowed(mc)&&(!ready||Survival.active)){
  if(ready&&GLFW.glfwGetKey(win,269)==1){clear();msg("施工已停止 · 已放方块保留");return;}
  Survival.run(mc,press||tapped,ready);return;
 }
 if(Creative.allowed(mc)&&Survival.active)Survival.halt("已离开生存模式");
 if(!ready){pendingX=pendingZ=0;release();return;}
 if(GLFW.glfwGetKey(win,269)==1){clear();msg("已取消投影");return;}
 if(plan.isEmpty())return;
 follow(mc,press||tapped||GLFW.glfwGetKey(win,GLFW.GLFW_KEY_SEMICOLON)==1);
 if(showOffset>0&&!down&&!tapped&&GLFW.glfwGetKey(win,GLFW.GLFW_KEY_SEMICOLON)!=1){
 showOffset--;if(showOffset%4==3)msg(followLabel()+" · 横移 "+(-offsetX)+"  前移 "+offsetZ+"  |  冲突 "+blocked+"  未加载 "+unloaded);return;}
 showOffset=0;
 if(tryClear(mc,!down&&GLFW.glfwGetKey(win,GLFW.GLFW_KEY_SEMICOLON)==1))return;
 if(Creative.allowed(mc)){
 if((press||tapped)&&delay<=0)Creative.start(mc);
 var j=Creative.job;
 if(tick%4==0)msg(j!=null?(j.checked<j.cells.size()?"检查场地 "+j.checked:"施工 "+j.cursor)+"/"+j.cells.size():Creative.note.isEmpty()?followLabel()+" · "+name+"  "+done+"/"+plan.size()+" 冲突 "+blocked+" | Del 建造":Creative.note+" | ; 清障 Del 补建");
 return;}
 if(p.method_7337()){
  var pos=target(mc);var id=plan.get(pos);
  if(id!=null&&down&&p.method_5715()&&delay==0)place(mc,pos,id);
  if(tick%10==0)msg("联机创造 · 潜行+Del 辅助放置");
  return;
 }
 Survival.run(mc,press||tapped,ready);
 }catch(Exception e){clear();if(tick%100==1||last){msg("加载失败 "+e.getMessage());e.printStackTrace();}}
 }
 public static void server(net.minecraft.server.MinecraftServer server){
 var j=Creative.job;if(j==null||server!=j.srv)return;
 try{j.run();}catch(Exception e){j.finish("施工中断");e.printStackTrace();}
 }
 public static void render(net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext e){
 if((Survival.supply==null&&conflicts.isEmpty()&&nearby.isEmpty()&&Creative.shell.isEmpty())||e.matrixStack()==null)return;
 var mc=net.minecraft.class_310.method_1551();var cam=e.camera().method_19326();var ps=e.matrixStack();
 var src=mc.method_22940().method_23000();var type=net.minecraft.class_1921.method_23594();var buf=src.getBuffer(type);
 var focus=target(mc);
 ps.method_22903();try{
 ps.method_22904(-cam.field_1352,-cam.field_1351,-cam.field_1350);
 int count=0;
 boolean full=Creative.allowed(mc);
 for(var pos:full?Creative.shell:nearby){if(pos.equals(focus))continue;if(++count>(full?20000:420))break;
 if(full&&!mc.field_1687.method_8320(pos).method_26215())continue;
 boolean enough=full||inventory.getOrDefault(plan.get(pos),0)>=Survival.required(pos);
 net.minecraft.class_761.method_22982(ps,buf,SlabPlacement.bounds(pos,Creative.states.get(pos)).method_1011(.025),enough?.15f:1f,enough?.95f:.5f,enough?.85f:.18f,.42f);}
 int red=0;for(var pos:conflicts){if(red>=3000)break;if(cam.method_1025(net.minecraft.class_243.method_24953(pos))>4096)continue;red++;
 net.minecraft.class_761.method_22982(ps,buf,new net.minecraft.class_238(pos).method_1014(.018),1f,.02f,.03f,1f);
 net.minecraft.class_761.method_22982(ps,buf,new net.minecraft.class_238(pos).method_1014(.045),1f,.06f,.04f,.95f);}
 if(focus!=null&&!conflicts.contains(focus)&&plan.containsKey(focus))net.minecraft.class_761.method_22982(ps,buf,SlabPlacement.bounds(focus,Creative.states.get(focus)),1f,1f,.2f,1f);
 var box=Survival.supply;
 if(box!=null&&Survival.survival()&&!plan.isEmpty()&&!Creative.skipMissing){
  for(double pad:new double[]{.012,.038,.064})
   net.minecraft.class_761.method_22982(ps,buf,new net.minecraft.class_238(box).method_1014(pad),1f,1f,1f,1f);
  if(shortage>0){
   double bx=Survival.x(box)+.5,by=Survival.y(box)+1,bz=Survival.z(box)+.5;
   double top=by+3+.18*Math.sin(System.nanoTime()/230000000.0);
   net.minecraft.class_761.method_22982(ps,buf,new net.minecraft.class_238(bx-.045,by,bz-.045,bx+.045,top,bz+.045),1f,1f,1f,1f);
   for(int i=0;i<4;i++){
    double r=.1+i*.08,h=by+.16+i*.11;
    net.minecraft.class_761.method_22982(ps,buf,new net.minecraft.class_238(bx-r,h,bz-r,bx+r,h+.025,bz+r),1f,1f,1f,1f);
   }
  }
 }
 src.method_22994(type);
 }finally{ps.method_22909();}
 }
 }
}

