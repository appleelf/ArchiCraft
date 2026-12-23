package archicraft;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod("archicraft")
public class ArchiCraft {
 @Mod.EventBusSubscriber(modid="archicraft",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
 public static class Client {
 public static boolean recovering(){return Survival.active&&Survival.mining&&Survival.breaking!=null;}
 public static void changed(BlockPos p,net.minecraft.world.level.block.state.BlockState after){
  if(!Survival.halves.isEmpty()&&Survival.halves.get(p)!=after)Survival.halves.remove(p);
  if(!Survival.props.isEmpty()&&Survival.props.containsKey(p)){
   if(p.equals(Survival.breaking)&&after.m_60795_())return;
   if(after!=Survival.props.get(p))Survival.lost=true;
  }
 }
 @SubscribeEvent public static void hud(net.minecraftforge.client.event.RenderGuiEvent.Post e){
  var mc=Minecraft.m_91087_();
  if(mc.f_91066_.f_92062_||mc.f_91080_!=null||plan.isEmpty()||!Survival.survival())return;
  var g=e.getGuiGraphics();int width=g.m_280182_(),h=g.m_280206_(),w=Math.min(184,width-14);
  int x=width-w-6,y=Math.max(6,h-134);
  if(width<540){w=138;x=width-w-5;y=Math.max(5,h-150);}
  List<String> rows=new ArrayList<>();
  rows.add((Creative.skipMissing?"自动跳过 · 缺料 ":"缺料 ")+shortage+"  ·  被挡 "+blocked);
  if(shortage>0)left.entrySet().stream().filter(q->q.getValue()>inventory.getOrDefault(q.getKey(),0))
    .sorted(Comparator.<Map.Entry<String,Integer>>comparingInt(q->q.getValue()-inventory.getOrDefault(q.getKey(),0)).reversed())
    .limit(3).forEach(q->rows.add(Survival.label(q.getKey())+" ×"+(q.getValue()-inventory.getOrDefault(q.getKey(),0))));
  if(Survival.scaffoldNeed>0)rows.add("本次垫脚需 "+Survival.scaffoldNeed+" 块 · F7 补给");
  if(Survival.usePack()&&(!Creative.skipMissing&&shortage>0||Survival.scaffoldNeed>0))rows.add("F7 精妙背包 · 瞄准箱子优先");
  var box=Survival.supply;
  if(!Creative.skipMissing)rows.add(box==null?"补给点未找到":"补给箱 "+Survival.xyz(box));
  if(box!=null&&shortage>0&&!Creative.skipMissing){
   var p=mc.f_91074_.m_20183_();
   int dx=Survival.x(box)-Survival.x(p),dz=Survival.z(box)-Survival.z(p),dy=Survival.y(box)-Survival.y(p);
   String dir=(dx==0?"":(dx<0?"西":"东")+Math.abs(dx)+" ")+(dz==0?"":(dz<0?"北":"南")+Math.abs(dz)+" ")+(dy==0?"":(dy<0?"下":"上")+Math.abs(dy));
   rows.add((Survival.chest()?"补料后 F7 ":"白框放箱 ")+(dir.isEmpty()?"脚下":dir));
  }
  g.m_280509_(x,y,x+w,y+rows.size()*12+7,0xc8121d30);
  for(int i=0;i<rows.size();i++)g.m_280056_(mc.f_91062_,mc.f_91062_.m_92834_(rows.get(i),w-10),x+5,y+4+i*12,i==0?Creative.white:i>=rows.size()-(box!=null&&shortage>0&&!Creative.skipMissing?2:1)?0xffffffff:0xffffc983,false);
 }

 static final Set<BlockPos> conflicts=new LinkedHashSet<>();
 static final Set<String> soft=Set.of("minecraft:grass","minecraft:fern","minecraft:dirt","minecraft:grass_block","minecraft:coarse_dirt");
 static BlockPos digging;
 static int hold;
 static boolean released=true;
 static void release(){hold=0;digging=null;released=true;}
 static boolean canClear(String current,String wanted,boolean entity,boolean leaves,boolean persistent,boolean fluid){
 return wanted!=null&&!current.equals("minecraft:"+wanted)&&!entity&&!fluid&&
 (soft.contains(current)||(current.startsWith("minecraft:")&&leaves&&!persistent));
 }
 static boolean tryClear(Minecraft mc,boolean key){
 if(!key){release();return false;}
 if(!released)return true;
 if(!Creative.allowed(mc)||Creative.job!=null||!(mc.f_91077_ instanceof BlockHitResult hit)||hit.m_6662_()!=HitResult.Type.BLOCK){
 hold=0;digging=null;return false;}
 var pos=hit.m_82425_();
 if(!conflicts.contains(pos)){hold=0;digging=null;return false;}
 var state=mc.f_91073_.m_8055_(pos);
 String current=BuiltInRegistries.f_256975_.m_7981_(state.m_60734_()).toString();
 boolean leaves=state.m_60734_() instanceof net.minecraft.world.level.block.LeavesBlock;
 if(!canClear(current,plan.get(pos),state.m_155947_(),leaves,leaves&&state.m_61143_(net.minecraft.world.level.block.LeavesBlock.f_54419_),!state.m_60819_().m_76178_())||
 mc.f_91074_.m_20182_().m_82557_(Vec3.m_82512_(pos))>25||mc.f_91074_.m_20183_().m_7495_().equals(pos)){
 hold=0;digging=null;msg("受保护或距离过远 · 保留 "+current);return true;}
 if(!pos.equals(digging)){hold=0;digging=pos;}
 if(++hold<16){msg("清除 "+current+"  "+(hold*100/16)+"% · 松开取消");return true;}
 released=false;
 if(mc.f_91072_.m_105269_(pos,hit.m_82434_()))mc.f_91074_.m_6674_(InteractionHand.MAIN_HAND);
 msg("已尝试清障 · 松开按键后 F7 补建");return true;
 }
 static final Path root=Path.of(System.getenv().getOrDefault("ARCHICRAFT_HOME",System.getProperty("user.home")+"/ArchiCraft"),"bridge");
 static final Gson gson=new Gson();
 static final Set<String> safe=Materials.allowed;
 static Map<BlockPos,String> plan=new LinkedHashMap<>();
 static final List<BlockPos> nearby=new ArrayList<>();
 static final Map<String,Integer> inventory=new TreeMap<>(),left=new TreeMap<>();
 public static void buildKey(long window){
  var mc=Minecraft.m_91087_();
  if(mc.f_91080_==null&&mc.m_91268_().m_85439_()==window&&!plan.isEmpty())Survival.pressed=true;
 }
 static int pendingX,pendingZ,offsetX,offsetZ,showOffset;

 static int[] delta(int key,int fx,int fz){
 int forward=key==328?1:key==322?-1:0;
 int right=key==326?1:key==324?-1:0;
 return new int[]{forward*fx-right*fz,forward*fz+right*fx};
 }
 public static boolean nudge(long window,int key,int action){
 if(plan.isEmpty()||action==GLFW.GLFW_RELEASE)return false;
 var mc=Minecraft.m_91087_();
 if(mc.f_91080_!=null||mc.f_91074_==null||mc.m_91268_().m_85439_()!=window)return false;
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
 static void beginFollow(BlockPos base,int dx,int dz){
  pivot=reference=new Facing(base.m_123341_(),base.m_123342_(),base.m_123343_(),dx,dz);
  following=true;toggleLock=false;
 }
 static BlockPos relocate(BlockPos p,Facing a,Facing b){
  int x=p.m_123341_(),z=p.m_123343_();
  if(a.dx()==b.dx()&&a.dz()==b.dz())return p.m_7918_(b.x()-a.x(),b.y()-a.y(),b.z()-a.z());
  int u=a.localX(x,z),v=a.localZ(x,z);
  return new BlockPos(b.x()+b.dz()*u+b.dx()*v,p.m_123342_()+b.y()-a.y(),b.z()+b.dz()*v-b.dx()*u);
 }
 static void follow(Minecraft mc,boolean commit)throws Exception{
  if(pivot==null||Creative.job!=null||Survival.started||plan.isEmpty())return;
  boolean toggle=toggleLock;toggleLock=false;
  if(toggle&&!following){following=true;toggle=false;showOffset=0;}
  boolean nudge=pendingX!=0||pendingZ!=0;
  if(!following&&!nudge)return;
  if(nudge){offsetX+=pendingX;offsetZ+=pendingZ;pendingX=pendingZ=0;showOffset=18;}
  var playerNow=mc.f_91074_;var base=playerNow.m_20183_();
  if(following){
   var dir=playerNow.m_6350_();int dx=dir.m_122429_(),dz=dir.m_122431_();
   int slide=Facing.side(playerNow.m_146908_(),dx,dz,Creative.distance);
   reference=new Facing(base.m_123341_(),base.m_123342_(),base.m_123343_(),dx,dz).offset(slide,0);
  }
  Facing next=reference.offset(offsetX,offsetZ);
  if(commit||toggle){following=false;showOffset=0;}
  if(next.equals(pivot))return;
  Facing old=pivot;
  int turn=old.turnTo(next);
  var rot=net.minecraft.world.level.block.Rotation.values()[turn];
  var moved=new LinkedHashMap<BlockPos,String>(plan.size()*4/3+1);
  var states=new LinkedHashMap<BlockPos,net.minecraft.world.level.block.state.BlockState>(Creative.states.size()*4/3+1);
  var rotated=new IdentityHashMap<net.minecraft.world.level.block.state.BlockState,net.minecraft.world.level.block.state.BlockState>();
  for(var e:plan.entrySet()){
   var dest=relocate(e.getKey(),old,next);
   moved.put(dest,e.getValue());
   var state=Creative.states.get(e.getKey());
   if(state!=null)states.put(dest,turn==0?state:rotated.computeIfAbsent(state,s->s.m_60717_(rot)));
  }
  if(!Survival.original.isEmpty()){
   var raw=new LinkedHashMap<BlockPos,String>(Survival.original.size()*4/3+1);
   Survival.original.forEach((p,k)->raw.put(relocate(p,old,next),k));Survival.original=raw;
  }
  Creative.shell.replaceAll(p->relocate(p,old,next));
  plan=moved;Creative.states=states;pivot=next;
  Survival.fx=next.dx();Survival.fz=next.dz();
  if(Survival.survival()&&!Survival.chest()){
   Survival.selectSupply(new BlockPos(reference.x(),reference.y(),reference.z()),next.dx(),next.dz());
  }
  if(Survival.supply!=null&&Survival.original.containsKey(Survival.supply))Survival.supply=null;
  anchor=new BlockPos(next.x(),next.y(),next.z())+" "+net.minecraft.core.Direction.m_122378_(next.dx(),0,next.dz());
  release();released=false;Creative.note="";update(mc);
 }
 static int shortage;
 static int tick,done,blocked,unloaded,delay;
 static long stopped;
 static boolean last,held;
 static Object world,player;
 static String name="",anchor="";
 static void clear(){pivot=reference=null;following=toggleLock=false;Survival.reset();pendingX=pendingZ=offsetX=offsetZ=showOffset=0;release();conflicts.clear();Creative.reset();Creative.note="";plan.clear();nearby.clear();left.clear();done=blocked=unloaded=0;name=anchor="";held=false;}
 static void msg(String s){Minecraft.m_91087_().f_91074_.m_5661_(Component.m_237113_("ArchiCraft | "+s),true);}
 static String key(ItemStack stack){
 if(stack.m_41619_()||!(stack.m_41720_() instanceof BlockItem bi))return "";
 var id=BuiltInRegistries.f_256975_.m_7981_(bi.m_40614_());
 if(!BuiltInRegistries.f_257033_.m_7981_(stack.m_41720_()).m_135827_().equals("minecraft"))return ""; return id.m_135827_().equals("minecraft")?id.m_135815_():"";
 }
 static void update(Minecraft mc)throws Exception{
 conflicts.clear();inventory.clear();left.clear();nearby.clear();done=blocked=unloaded=0;
 var p=mc.f_91074_;
 for(var stack:p.m_150109_().f_35974_){String id=key(stack);if(!id.isEmpty()&&!stack.m_41782_())inventory.merge(id,stack.m_41613_(),Integer::sum);}
 double best=Double.MAX_VALUE;BlockPos nearest=null;
 for(var e:plan.entrySet()){
 var pos=e.getKey();
 if(!mc.f_91073_.m_46805_(pos)){unloaded++;continue;}
 var state=mc.f_91073_.m_8055_(pos);
 if(!state.m_60795_()&&!Survival.partial(pos)){
 if(BuiltInRegistries.f_256975_.m_7981_(state.m_60734_()).toString().equals("minecraft:"+e.getValue())&&
 Survival.sameShape(pos,state))done++;else {blocked++;conflicts.add(pos);}
 continue;}
 left.merge(e.getValue(),Survival.required(pos),Integer::sum);
 double dist=p.m_20182_().m_82557_(Vec3.m_82512_(pos));
 if(dist<best){best=dist;nearest=pos;}
 if(dist<=256)nearby.add(pos);
 }
 if(nearby.isEmpty()&&nearest!=null)nearby.add(nearest);
 Map<String,Integer> missing=new TreeMap<>();
 shortage=0;
 if(!p.m_7500_())for(var e:left.entrySet()){
 int deficit=e.getValue()-inventory.getOrDefault(e.getKey(),0);
 if(deficit>0){missing.put(e.getKey(),deficit);shortage+=deficit;}
 }
 Map<String,Object> out=new LinkedHashMap<>();
 out.put("skipMissing",Creative.skipMissing);out.put("online",true);out.put("version","0.5.18");out.put("creativeLocal",Creative.allowed(mc));out.put("building",Creative.job!=null||Survival.active);out.put("survival",Survival.status);out.put("supply",Survival.xyz(Survival.supply));out.put("scaffoldChoice",Creative.propChoice==0?"auto":Survival.pillarBlocks.get(Creative.propChoice-1));out.put("scaffoldNeed",Survival.scaffoldNeed);out.put("temporary",Survival.props.size());out.put("result",Creative.note);out.put("time",System.currentTimeMillis());out.put("inventory",inventory);out.put("position",p.m_20183_().toString());out.put("anchor",anchor);out.put("following",following);out.put("offsetX",offsetX);out.put("offsetZ",offsetZ);out.put("file",name);out.put("total",plan.size());out.put("done",done);out.put("blocked",blocked);out.put("conflicts",conflicts.stream().limit(50).map(b->b.toString()).toList());out.put("unloaded",unloaded);out.put("remaining",left);out.put("missing",missing);
 Files.createDirectories(root);Files.writeString(root.resolve("status.tmp"),gson.toJson(out));Files.move(root.resolve("status.tmp"),root.resolve("status.json"),StandardCopyOption.REPLACE_EXISTING);
 }
 static BlockPos target(Minecraft mc){
 if(mc.f_91077_ instanceof BlockHitResult hit && hit.m_6662_()==HitResult.Type.BLOCK)return hit.m_82425_().m_121945_(hit.m_82434_());
 return null;
 }
 static void place(Minecraft mc,BlockPos pos,String id){
 var p=mc.f_91074_;var stack=p.m_21205_();
 if(!safe.contains(id)||!key(stack).equals(id)||stack.m_41782_()||!mc.f_91073_.m_8055_(pos).m_60795_())return;
 if(!(mc.f_91077_ instanceof BlockHitResult hit)||mc.f_91073_.m_8055_(hit.m_82425_()).m_247087_())return;
 if(BlockRules.canPlace(mc,pos,hit)&&mc.f_91072_.m_233732_(p,InteractionHand.MAIN_HAND,hit).m_19077_())p.m_6674_(InteractionHand.MAIN_HAND);
 delay=6;
 }
 @SubscribeEvent public static void onTick(TickEvent.ClientTickEvent ev){
 if(ev.phase!=TickEvent.Phase.END)return;
 var mc=Minecraft.m_91087_();var p=mc.f_91074_;
 if(world!=mc.f_91073_||player!=p){clear();Materials.ready=false;world=mc.f_91073_;player=p;}
 if(p==null||world==null||mc.f_91072_==null)return;
 try{
 if(!Materials.ready)BlockRules.refresh();
 tick++;if(delay>0)delay--;
 long win=mc.m_91268_().m_85439_();
 if(!plan.isEmpty()&&Survival.mc!=null&&Survival.survival()!=!Survival.original.isEmpty()&&(Survival.survival()||Creative.allowed(mc))){
  clear();msg("模式已变化 · 请 F6 重新定位");return;
 }
 boolean ready=mc.f_91080_==null&&GLFW.glfwGetWindowAttrib(win,GLFW.GLFW_FOCUSED)==1;
 boolean f6=GLFW.glfwGetKey(win,295)==1;
 boolean load=ready&&f6&&!last;last=f6;
 boolean down=GLFW.glfwGetKey(win,296)==1, press=down&&!Creative.f7;Creative.f7=down;
 if(load&&Creative.job==null){if(Survival.active||!Survival.props.isEmpty()){msg("请先 F7 暂停并回收垫脚");return;}BlockRules.refresh();mc.m_91152_(new Creative());return;}
 if(load||tick%10==0){
 Path stop=root.resolve("stop.json");long time=Files.exists(stop)?Files.getLastModifiedTime(stop).toMillis():0;
 if(time!=stopped){stopped=time;if(!load)clear();}
 update(mc);}
 boolean tapped=Survival.pressed;Survival.pressed=false;
 if(!Creative.allowed(mc)&&(!ready||Survival.active)){
  if(ready&&GLFW.glfwGetKey(win,298)==1){clear();msg("施工已停止 · 已放方块保留");return;}
  Survival.run(mc,press||tapped,ready);return;
 }
 if(Creative.allowed(mc)&&Survival.active)Survival.halt("已离开生存模式");
 if(!ready){pendingX=pendingZ=0;release();return;}
 if(GLFW.glfwGetKey(win,298)==1){clear();msg("已取消投影");return;}
 if(plan.isEmpty())return;
 follow(mc,press||tapped||GLFW.glfwGetKey(win,GLFW.GLFW_KEY_HOME)==1);
 if(showOffset>0&&!down&&!tapped&&GLFW.glfwGetKey(win,GLFW.GLFW_KEY_HOME)!=1){
 showOffset--;if(showOffset%4==3)msg(followLabel()+" · 横移 "+(-offsetX)+"  前移 "+offsetZ+"  |  冲突 "+blocked+"  未加载 "+unloaded);return;}
 showOffset=0;
 if(tryClear(mc,!down&&GLFW.glfwGetKey(win,GLFW.GLFW_KEY_HOME)==1))return;
 if(Creative.allowed(mc)){
 if((press||tapped)&&delay<=0)Creative.start(mc);
 var j=Creative.job;
 if(tick%4==0)msg(j!=null?(j.checked<j.cells.size()?"检查场地 "+j.checked:"施工 "+j.cursor)+"/"+j.cells.size():Creative.note.isEmpty()?followLabel()+" · "+name+"  "+done+"/"+plan.size()+" 冲突 "+blocked+" | F7 建造":Creative.note+" | Home 清障 F7 补建");
 return;}
 if(p.m_7500_()){
  var pos=target(mc);var id=plan.get(pos);
  if(id!=null&&down&&p.m_6144_()&&delay==0)place(mc,pos,id);
  if(tick%10==0)msg("联机创造 · 潜行+F7 辅助放置");
  return;
 }
 Survival.run(mc,press||tapped,ready);
 }catch(Exception e){clear();if(tick%100==1||last){msg("加载失败 "+e.getMessage());e.printStackTrace();}}
 }
 @SubscribeEvent public static void server(TickEvent.ServerTickEvent ev){
 var j=Creative.job;if(j==null||ev.phase!=TickEvent.Phase.END||ev.getServer()!=j.srv)return;
 try{j.run();}catch(Exception e){j.finish("施工中断");e.printStackTrace();}
 }
 @SubscribeEvent public static void render(RenderLevelStageEvent e){
 if((Survival.supply==null&&conflicts.isEmpty()&&nearby.isEmpty()&&Creative.shell.isEmpty())||e.getStage()!=RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS)return;
 var mc=Minecraft.m_91087_();var cam=e.getCamera().m_90583_();var ps=e.getPoseStack();
 var src=mc.m_91269_().m_110104_();var type=RenderType.m_110504_();var buf=src.m_6299_(type);
 var focus=target(mc);
 ps.m_85836_();try{
 ps.m_85837_(-cam.f_82479_,-cam.f_82480_,-cam.f_82481_);
 int count=0;
 boolean full=Creative.allowed(mc);
 for(var pos:full?Creative.shell:nearby){if(pos.equals(focus))continue;if(++count>(full?20000:420))break;
 if(full&&!mc.f_91073_.m_8055_(pos).m_60795_())continue;
 boolean enough=full||inventory.getOrDefault(plan.get(pos),0)>=Survival.required(pos);
 LevelRenderer.m_109646_(ps,buf,SlabPlacement.bounds(pos,Creative.states.get(pos)).m_82406_(.025),enough?.15f:1f,enough?.95f:.5f,enough?.85f:.18f,.42f);}
 int red=0;for(var pos:conflicts){if(red>=3000)break;if(cam.m_82557_(Vec3.m_82512_(pos))>4096)continue;red++;
 LevelRenderer.m_109646_(ps,buf,new AABB(pos).m_82400_(.018),1f,.02f,.03f,1f);
 LevelRenderer.m_109646_(ps,buf,new AABB(pos).m_82400_(.045),1f,.06f,.04f,.95f);}
 if(focus!=null&&!conflicts.contains(focus)&&plan.containsKey(focus))LevelRenderer.m_109646_(ps,buf,SlabPlacement.bounds(focus,Creative.states.get(focus)),1f,1f,.2f,1f);
 var box=Survival.supply;
 if(box!=null&&Survival.survival()&&!plan.isEmpty()&&!Creative.skipMissing){
  for(double pad:new double[]{.012,.038,.064})
   LevelRenderer.m_109646_(ps,buf,new AABB(box).m_82400_(pad),1f,1f,1f,1f);
  if(shortage>0){
   double bx=Survival.x(box)+.5,by=Survival.y(box)+1,bz=Survival.z(box)+.5;
   double top=by+3+.18*Math.sin(System.nanoTime()/230000000.0);
   LevelRenderer.m_109646_(ps,buf,new AABB(bx-.045,by,bz-.045,bx+.045,top,bz+.045),1f,1f,1f,1f);
   for(int i=0;i<4;i++){
    double r=.1+i*.08,h=by+.16+i*.11;
    LevelRenderer.m_109646_(ps,buf,new AABB(bx-r,h,bz-r,bx+r,h+.025,bz+r),1f,1f,1f,1f);
   }
  }
 }
 src.m_109912_(type);
 }finally{ps.m_85849_();}
 }
 }
}



