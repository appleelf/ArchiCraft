package archicraft;
import static archicraft.ArchiCraft.Client.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.*;
import org.lwjgl.glfw.GLFW;

final class Survival {
 static Minecraft mc;
 static boolean active,pressed,wasMoving,wasJumping,mining,started,fetch,waitingChest;
 static boolean lost;
 static final Set<BlockPos> available=new LinkedHashSet<>();
 static final List<String> pillarBlocks=List.of("dirt","cobblestone","oak_planks","spruce_planks","birch_planks","dark_oak_planks","jungle_planks","oak_log","birch_log","spruce_log","dark_oak_log","jungle_log","grass_block");
 static final int MAX_RANGE=6000;
 static int equipTries;
 static int fx,fz,mode,wait,clock,opened,originalSlot=-1,stuck;
 static float health;
 static String status="",baseName="",replacement="";
 static BlockPos supply;
 static Map<BlockPos,String> original=new LinkedHashMap<>();
 static final Set<BlockPos> failed=new HashSet<>();
 static final List<Route.Cell> path=new ArrayList<>();
 static final Map<String,Integer> chestStock=new TreeMap<>();
 static final Map<String,Integer> pull=new LinkedHashMap<>();
 static final Map<BlockPos,BlockState> props=new LinkedHashMap<>();
 static final Map<BlockPos,BlockState> halves=new HashMap<>();
 static SlabType pendingHalf;
 static BlockPos pending,climbGoal,stand,breaking;
 static String pendingId,propId;
 static int before,attempts,breakTicks;
 static boolean temporary,descending;
 static AbstractContainerMenu ownedMenu;
 static boolean packTrip;
 static boolean searchedProps; static int scaffoldNeed;
 static boolean usePack(){return Creative.usePack&&Pack.present();}
 static void inspectSupply(boolean pack){
  packTrip=pack;pull.clear();chestStock.clear();begin(true);
 }
 static int pulledSlot=-1,pulledCount;
 static String pulledId="";
 static String label(String id){return Component.m_237115_("block.minecraft."+id).getString();}
 static String xyz(BlockPos b){return b==null?"无安全空位":x(b)+" "+y(b)+" "+z(b);}
 static int x(BlockPos b){return b.m_123341_();}
 static int y(BlockPos b){return b.m_123342_();}
 static int z(BlockPos b){return b.m_123343_();}
 static BlockPos feet(){return mc.f_91074_.m_20183_();}
 static Route.Cell cell(BlockPos p){return new Route.Cell(x(p),y(p),z(p));}
 static BlockPos pos(Route.Cell p){return new BlockPos(p.x(),p.y(),p.z());}
 static String id(BlockState s){var k=BuiltInRegistries.f_256975_.m_7981_(s.m_60734_());return k.m_135827_().equals("minecraft")?k.m_135815_():"";}
 static BlockState state(BlockPos p){return mc.f_91073_.m_8055_(p);}
 static boolean valid(BlockPos p){return p!=null&&!mc.f_91073_.m_151570_(p)&&mc.f_91073_.m_46805_(p)&&mc.f_91073_.m_6857_().m_61937_(p);}
 static boolean air(BlockPos p){return valid(p)&&state(p).m_60795_();}
 static final Set<String> danger=Set.of("magma_block","cactus","powder_snow","slime_block","honey_block","ice","blue_ice","packed_ice","frosted_ice","tnt");
 static boolean floor(BlockPos p){
  if(!valid(p))return false;
  var s=state(p);String k=id(s);
  return !k.isEmpty()&&!s.m_155947_()&&s.m_60838_(mc.f_91073_,p)&&s.m_60819_().m_76178_()&&!danger.contains(k);
 }
 static boolean survival(){return mc!=null&&mc.f_91074_!=null&&mc.f_91072_!=null&&mc.f_91072_.m_105295_()==GameType.SURVIVAL;}
 static void initialize(Minecraft game,BlockPos base,int dx,int dz,int selected,String title){
  mc=game;fx=dx;fz=dz;mode=selected;baseName=title;
  if(!survival())return;
  selectSupply(base,dx,dz);
 }
 static void selectSupply(BlockPos base,int dx,int dz){
  supply=null;
  for(int r:new int[]{3,4,2,5,6})for(int sign:new int[]{1,-1}){
   var b=base.m_7918_(sign*r*dz,0,-sign*r*dx);
   if(!original.containsKey(b)&&air(b)&&air(b.m_7494_())&&floor(b.m_7495_())){
    supply=b;return;
   }
  }
 }
 static void move(int dx,int dz){
  if(original.isEmpty())return;
  Map<BlockPos,String> moved=new LinkedHashMap<>();
  original.forEach((p,id)->moved.put(p.m_7918_(dx,0,dz),id));
  original.clear();original.putAll(moved);
  if(survival()&&(supply==null||original.containsKey(supply)))selectSupply(feet(),fx,fz);
 }
 static void stopMotion(){
  if(mc!=null){
   if(wasMoving)mc.f_91066_.f_92085_.m_7249_(false);
   if(wasJumping)mc.f_91066_.f_92089_.m_7249_(false);
   if(mining&&mc.f_91072_!=null)mc.f_91072_.m_105276_();
  }
  wasMoving=wasJumping=mining=false;
 }
 static void halt(String why){
  stopMotion();reviewAfterRecovery=false;active=false;waitingChest=false;opened=0;ownedMenu=null;pulledSlot=-1;
  if(mc!=null&&mc.f_91074_==player&&originalSlot>=0)mc.f_91074_.m_150109_().f_35977_=originalSlot;
  equipTries=0;originalSlot=-1;path.clear();stuck=0;status=why;wait=0;breakTicks=0;attempts=0;
  jumpGoal=jumpBase=null;missedJump.clear();climbGoal=stand=breaking=null;descending=!props.isEmpty();
 }
 static void reset(){
  halves.clear();pendingHalf=null;
  searchedProps=false;scaffoldNeed=0;packTrip=false;smartOverrides.clear();available.clear();
  halt("");original.clear();props.clear();supply=pending=null;pendingId=null;pressed=started=fetch=lost=descending=false;
  replacement="";mode=0;chestStock.clear();pull.clear();failed.clear();mc=null;
 }
 static boolean checkStock,reviewAfterRecovery;
 static void begin(boolean trip){
  checkStock=true;includeTrim=false;checkedExit=false;
  available.clear();available.addAll(plan.keySet());
  active=started=true;fetch=trip;status=trip?(packTrip?"读取精妙背包":"前往白色补给箱"):"施工中";clock=0;wait=2;failed.clear();
  originalSlot=mc.f_91074_.m_150109_().f_35977_;health=mc.f_91074_.m_21223_();stuck=0;path.clear();
 }
 static boolean supplyId(String key){
  if(key.equals("minecraft:chest")||key.equals("minecraft:barrel"))return true;
  return (key.startsWith("quark:")||key.startsWith("woodworks:"))&&key.endsWith("_chest")&&!key.contains("trapped");
 }
 static boolean chestAt(BlockPos p){
  return valid(p)&&supplyId(BuiltInRegistries.f_256975_.m_7981_(state(p).m_60734_()).toString());
 }
 static boolean chest(){return chestAt(supply);}
 static String missingText(){
  if(left.isEmpty())return "";
  String best="";int max=0;
  for(var e:left.entrySet()){int d=e.getValue()-inventory.getOrDefault(e.getKey(),0);if(d>max){max=d;best=e.getKey();}}
  return max==0?"":"缺 "+label(best)+" ×"+max;
 }
 static void report(){
  if(tick%6!=0)return;
  String s=active?status+"  "+done+"/"+plan.size()+" · F7 暂停":status.isEmpty()?followLabel()+" · F7 材料确认":status;
  msg(Creative.skipMissing?s:s+"   "+missingText());
 }
 static void prompt(boolean fromChest){
  stopMotion();active=false;
  mc.m_91152_(new Review(fromChest));
 }
 static void onPress(){
  if(active){halt("已暂停 · F7 继续");return;}
  if(!survival()){msg("自动施工仅限生存模式");return;}
  if(!props.isEmpty()||pending!=null){begin(false);reviewAfterRecovery=true;descending=true;return;}
  boolean aimed=mc.f_91077_ instanceof BlockHitResult hit&&hit.m_6662_()==HitResult.Type.BLOCK&&chestAt(hit.m_82425_())&&!original.containsKey(hit.m_82425_());
  if(aimed)supply=((BlockHitResult)mc.f_91077_).m_82425_();
  if(aimed){inspectSupply(false);return;}
  if(started&&(!Creative.skipMissing&&shortage>0||scaffoldNeed>0)){
   if(usePack()){inspectSupply(true);return;}
   if(chest()){inspectSupply(false);return;}
  }
  packTrip=false;prompt(false);
 }
 static void face(Vec3 point){
  var eyes=mc.f_91074_.m_146892_();
  double dx=point.f_82479_-eyes.f_82479_,dz=point.f_82481_-eyes.f_82481_,dy=point.f_82480_-eyes.f_82480_;
  mc.f_91074_.m_146922_((float)Math.toDegrees(Math.atan2(-dx,dz)));
  mc.f_91074_.m_146926_((float)-Math.toDegrees(Math.atan2(dy,Math.hypot(dx,dz))));
 }
 static BlockHitResult trace(Vec3 from,BlockPos support,Direction side){
  Vec3 point=Vec3.m_82512_(support).m_231075_(side,.499);
  if(from.m_82557_(point)>Math.pow(Math.min(4.45,mc.f_91072_.m_105286_()),2))return null;
  var h=mc.f_91073_.m_45547_(new ClipContext(from,point,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,mc.f_91074_));
  return h.m_6662_()==HitResult.Type.BLOCK&&support.equals(h.m_82425_())&&side==h.m_82434_()?h:null;
 }
 static BlockHitResult support(Vec3 from,BlockPos target){
  if(Materials.slabs.contains(plan.get(target))){
   return SlabPlacement.find(mc.f_91073_,mc.f_91074_,from,target,SlabPlacement.dry(Creative.states.get(target)),
     partial(target)?SlabPlacement.dry(halves.get(target)):null,Math.min(4.45,mc.f_91072_.m_105286_()),Survival::valid,Survival::floor);
  }
  for(Direction d:Direction.values()){
   var p=target.m_121945_(d);
   if(!floor(p))continue;
   var h=trace(from,p,d.m_122424_());
   if(h!=null)return h;
  }
  return null;
 }
 static boolean equip(int slot){
  var p=mc.f_91074_;var inv=p.m_150109_();
  if(slot<0||slot>=36||p.f_36096_!=p.f_36095_||!p.f_36096_.m_142621_().m_41619_())return false;
  if(++equipTries>12){halt("换栏失败 · 请检查背包");equipTries=0;return false;}
  if(slot>=9){
   mc.f_91072_.m_171799_(p.f_36095_.f_38840_,slot,inv.f_35977_,ClickType.SWAP,p);
   wait=4;return false;
  }
  if(inv.f_35977_!=slot){inv.f_35977_=slot;wait=2;return false;}
  equipTries=0;return true;
 }
 static int slot(String k){
  var inv=mc.f_91074_.m_150109_();
  for(int n=-1;n<36;n++){
   int i=n==-1?inv.f_35977_:n;var s=inv.m_8020_(i);
   if(!s.m_41782_()&&key(s).equals(k))return i;
  }
  return -1;
 }
 static int tool(String k,int reserve){
  if((k.equals("dirt")||k.equals("grass_block"))){
   var inv=mc.f_91074_.m_150109_();
   for(int i=0;i<9;i++)if(inv.m_8020_(i).m_41619_())return i;
   for(int i=0;i<9;i++)if(!inv.m_8020_(i).m_41763_())return i;
   return -1;
  }
  for(int i=0;i<36;i++){
   var s=mc.f_91074_.m_150109_().m_8020_(i);
   if((k.equals("cobblestone")?s.m_41720_() instanceof PickaxeItem:s.m_41720_() instanceof AxeItem)
    &&s.m_41763_()&&s.m_41776_()-s.m_41773_()>reserve+1)return i;
  }return -1;
 }
 static boolean partial(BlockPos p){
  var prior=halves.get(p);
  return prior!=null&&valid(p)&&prior==state(p)&&id(prior).equals(plan.get(p))
     &&SlabPlacement.dry(Creative.states.get(p))==SlabType.DOUBLE;
 }
 static boolean openCell(BlockPos p){return air(p)||partial(p);}
 static boolean clearSpace(BlockPos p){
  // During the second click the first half already occupies part of the cell.
  if(partial(p)){
   var free=SlabPlacement.dry(halves.get(p))==SlabType.BOTTOM?SlabType.TOP:SlabType.BOTTOM;
   return mc.f_91073_.m_45772_(SlabPlacement.bounds(p,free));
  }
  return mc.f_91073_.m_45772_(new AABB(p));
 }
 static boolean buildable(BlockPos p,String k){
  return safe.contains(k)||Materials.slabs.contains(k)&&SlabPlacement.dry(Creative.states.get(p))!=null;
 }
 static int required(BlockPos p){return partial(p)?1:Materials.units(original.getOrDefault(p,""));}
 static boolean sameShape(BlockPos p,BlockState actual){
  return !(actual.m_60734_() instanceof SlabBlock)||SlabPlacement.sameShape(Creative.states.get(p),actual);
 }
 static void placeAt(BlockPos p,String k,BlockHitResult hit,boolean prop){
  var who=mc.f_91074_;
  if(hit==null||!clearSpace(p))return;
  boolean merge=!prop&&partial(p);
  if(merge?!p.equals(hit.m_82425_()):!air(p)||!p.equals(hit.m_82425_().m_121945_(hit.m_82434_())))return;
  SlabType expected=null;
  if(!prop&&Materials.slabs.contains(k)){
   var want=SlabPlacement.dry(Creative.states.get(p));
   expected=SlabPlacement.result(p,hit);
   if(want==null||!k.equals(plan.get(p))||want!=SlabType.DOUBLE&&expected!=want
     ||merge!=(expected==SlabType.DOUBLE)||Creative.bag(mc).getOrDefault(k,0)<required(p))return;
  }else if(!safe.contains(k)||merge)return;
  int i=slot(k);if(i<0){halt("缺 "+label(k)+" · 白框放补给箱后 F7");return;}
  if(!equip(i))return;
  var item=who.m_21205_();
  if(!key(item).equals(k)||item.m_41782_())return;
  face(hit.m_82450_());
  if(!BlockRules.canPlace(mc,p,hit,expected)){
   if(prop)halt("垫脚位置不满足放置条件");else failed.add(p);
   return;
  }
  before=item.m_41613_();int total=Creative.bag(mc).getOrDefault(k,0);
  if(mc.f_91072_.m_233732_(who,InteractionHand.MAIN_HAND,hit).m_19077_()){
   who.m_6674_(InteractionHand.MAIN_HAND);
   pending=p;pendingId=k;pendingHalf=expected;temporary=prop;before=total;attempts=0;wait=6;
  }else if(prop)halt("垫脚放置失败 · 已暂停");
  else{failed.add(p);wait=5;}
 }
 static void verify(){
  if(!valid(pending)){halt("放置位置未加载");pending=null;return;}
  var actual=state(pending);
  boolean ok=id(actual).equals(pendingId);
  if(ok&&pendingHalf!=null&&SlabPlacement.dry(actual)!=pendingHalf){
   String where=xyz(pending);pending=null;halt("半砖层位不符 · 已暂停 "+where);return;
  }
  if(ok&&Creative.bag(mc).getOrDefault(pendingId,0)<before){
   if(temporary){searchedProps=false;props.put(pending,state(pending));missedJump.clear();}
   else {
    failed.clear();missedJump.clear();includeTrim=false;
    if(pendingHalf==null)checkedExit=false;
    if(pendingHalf!=null&&pendingHalf!=SlabType.DOUBLE&&SlabPlacement.dry(Creative.states.get(pending))==SlabType.DOUBLE){
     halves.put(pending,actual);available.add(pending);
    }else{halves.remove(pending);available.remove(pending);}
   }
   pending=null;attempts=0;return;
  }
  if(++attempts>16){pending=null;halt("未确认放置 · 请检查权限和材料");}
 }
 static boolean accessible(BlockPos p){return valid(p)&&air(p)&&air(p.m_7494_())&&floor(p.m_7495_());}
 static Vec3 eyes(BlockPos p){return Vec3.m_82512_(p).m_82520_(0,1.12,0);}
 static double dist(BlockPos p){return mc.f_91074_.m_20182_().m_82557_(Vec3.m_82512_(p));}
 static boolean goTo(java.util.function.Predicate<BlockPos> goal){
  // The first course can serve as a step. A second climb onto an unfinished wall can
  // strand the player when the eaves close, beyond the one-block safe descent.
  var result=Route.find(cell(feet()),c->air(pos(c)),c->{
   BlockPos p=pos(c);
   return floor(p)&&!(plan.containsKey(p)&&plan.containsKey(p.m_7495_())&&plan.containsKey(p.m_7494_()));
  },c->goal.test(pos(c)),MAX_RANGE);
  if(result==null)return false;
  if(result.isEmpty())path.add(cell(feet()));else path.addAll(result);
  stuck=0;return true;
 }
 static boolean centered(BlockPos p){
  var who=mc.f_91074_;return Math.hypot(who.m_20185_()-x(p)-.5,who.m_20189_()-z(p)-.5)<.225;
 }
 static void walk(){
  var p=mc.f_91074_;var next=pos(path.get(0));
  if(!accessible(next)||dist(next)>10||++stuck>42){halt("路线被挡 · 移到空地后 F7");return;}
  if(centered(next)&&feet().equals(next)&&p.m_20096_()){
   stopMotion();path.remove(0);stuck=0;wait=2;return;
  }
  if(!p.m_20096_()&&centered(next)){stopMotion();return;}
  face(Vec3.m_82512_(next).m_82520_(0,1.1,0));p.m_6858_(false);
  mc.f_91066_.f_92085_.m_7249_(true);wasMoving=true;
  wasJumping=y(next)>y(feet())&&p.m_20096_();mc.f_91066_.f_92089_.m_7249_(wasJumping);
  status=fetch?"前往补给箱":"自动走位";
 }
 static boolean near(BlockPos a,BlockPos b){
  return Math.abs(x(a)-x(b))<=5&&Math.abs(z(a)-z(b))<=5&&Math.abs(y(a)-y(b))<=5;
 }
 static boolean room(BlockPos a,BlockPos dest){return !dest.equals(a)&&!dest.equals(a.m_7494_());}
 static boolean underRoof(BlockPos a){
  for(int n=2;n<=5;n++){
   String k=plan.get(a.m_6630_(n));
   if(k!=null&&Materials.slabs.contains(k))return true;
  }
  return false;
 }
 static boolean outside(BlockPos a){
  for(int n=-1;n<=5;n++)if(plan.containsKey(a.m_7918_(0,n,0)))return false;
  return true;
 }
 static boolean hasSupport(BlockPos q){
  if(Materials.slabs.contains(plan.get(q)))return partial(q)||SlabPlacement.connected(mc.f_91073_,q,
    SlabPlacement.dry(Creative.states.get(q)),Survival::valid,Survival::floor);
  for(Direction d:Direction.values())if(floor(q.m_121945_(d)))return true;
  return false;
 }
 static BlockPos jumpGoal,jumpBase;
 static boolean includeTrim,checkedExit;
 static int jumpTicks;
 static final Set<BlockPos> missedJump=new HashSet<>();
 static boolean clearJump(BlockPos a,BlockPos q){
  return (x(a)!=x(q)||z(a)!=z(q))&&air(a.m_6630_(2))&&air(a.m_6630_(3));
 }
 static boolean jumpReach(Vec3 eye,BlockPos a,BlockPos q){
  return y(q)>=y(a)+1&&near(a,q)&&!missedJump.contains(q)&&clearJump(a,q)
    &&support(eye.m_82520_(0,1.15,0),q)!=null;
 }
 static void tryAir(){
  var p=mc.f_91074_;var goal=jumpGoal;
  stopMotion();
  if(++jumpTicks>18||!openCell(goal)||!floor(jumpBase.m_7495_())||!clearJump(jumpBase,goal)||!centeredEnough(jumpBase)){
   missedJump.add(goal);jumpGoal=null;return;
  }
  if(p.m_20096_()){
   if(jumpTicks>3){missedJump.add(goal);jumpGoal=null;return;}
   mc.f_91066_.f_92089_.m_7249_(true);wasJumping=true;return;
  }
  var hit=support(p.m_146892_(),goal);
  if(hit==null||!clearSpace(goal))return;
  String k=plan.get(goal);
  if(k==null||!key(p.m_21205_()).equals(k)){jumpGoal=null;return;}
  jumpGoal=null;placeAt(goal,k,hit,false);
  if(pending==null)missedJump.add(goal);
 }
 static boolean centeredEnough(BlockPos b){
  var p=mc.f_91074_;
  return Math.abs(p.m_20185_()-x(b)-.5)<.51&&Math.abs(p.m_20189_()-z(b)-.5)<.51;
 }
 static boolean useStep(BlockPos at,BlockPos low,Map<String,Integer> bag){
  if(!props.isEmpty()||Materials.slabs.contains(plan.get(low))||underRoof(low)||y(low)!=y(at)+1||!floor(low.m_7495_())||!plan.containsKey(low.m_7495_())
     ||!available.contains(low.m_7494_())||!accessible(low)||!air(low.m_6630_(2)))return false;
  // Keep the last low step open while a taller neighbouring column needs its height.
  for(BlockPos q:available){
   if(y(q)!=y(low)+1||!near(low,q)||!room(low,q)||!air(q)||failed.contains(q)
      ||!available.contains(q.m_7494_())||!floor(q.m_7495_())||!safe.contains(plan.get(q))
      ||bag.getOrDefault(plan.get(q),0)<1||support(eyes(low),q)==null)continue;
   return goTo(a->a.equals(low));
  }
  return false;
 }
 // Number of additional blocks needed above this exact footprint. No movement or mining here.
 static int extraRise(BlockPos a,BlockPos dest,int max){
  if(max<=0||y(dest)<=y(a)||Math.abs(x(a)-x(dest))>3||Math.abs(z(a)-z(dest))>3)return -1;
  int end=Math.min(max,y(dest)-y(a));
  for(int i=1;i<=end;i++){
   var step=a.m_7918_(0,i-1,0);
   if(original.containsKey(step)||step.equals(supply)||!air(step)||!air(step.m_7494_())||!air(step.m_6630_(2))||!air(step.m_6630_(3)))return -1;
   var above=step.m_7494_();
   if(!room(above,dest)||y(dest)-y(above)>5)continue;
   if(support(eyes(above),dest)!=null||jumpReach(eyes(above),above,dest))return i;
  }
  return -1;
 }
 static boolean extend(BlockPos at,Map<String,Integer> bag){
  if(stand==null||!at.equals(stand.m_7918_(0,props.size(),0))||!centered(at)
     ||state(at.m_7495_())!=props.get(at.m_7495_()))return false;
  int cap=Math.min(24-props.size(),bag.getOrDefault(propId,0)-left.getOrDefault(propId,0));
  if(cap<=0)return false;
  BlockPos next=null;int cost=cap+1;
  for(var q:available){
   if(y(q)<=y(at)||y(q)>y(at)+cap+5||Math.abs(x(q)-x(at))>3||Math.abs(z(q)-z(at))>3)continue;
   String k=plan.get(q);
   if(!buildable(q,k)||failed.contains(q)||bag.getOrDefault(k,0)<required(q)||!openCell(q)||!hasSupport(q)||!clearSpace(q))continue;
   int rise=extraRise(at,q,cost-1);
   if(rise>0&&tool(propId,props.size()+rise)>=0){next=q;cost=rise;if(cost==1)break;}
  }
  if(next==null)return false;
  climbGoal=next;stuck=0;status="沿原垫柱加高 "+cost+" 格";return true;
 }
 static int towerCapacity;
 static boolean chooseTower(BlockPos dest){
  return goTo(a->{
   int rise=extraRise(a,dest,24);
   if(rise<1)return false;
   if(rise>towerCapacity){
    if(scaffoldNeed==0||rise<scaffoldNeed)scaffoldNeed=rise;
    return false;
   }
   scaffoldNeed=0;
   stand=a;climbGoal=dest;return true;
  });
 }
 static List<String> candidates(){
  return Creative.propChoice==0?pillarBlocks:List.of(pillarBlocks.get(Creative.propChoice-1));
 }
 static String scaffold(Map<String,Integer> bag,Map<String,Integer> reserved,int height){
  for(String k:candidates())if(bag.getOrDefault(k,0)-reserved.getOrDefault(k,0)>=height&&tool(k,height)>=0)return k;
  return null;
 }
 static String pickProp(int height){
  var bag=Creative.bag(mc);
  return scaffold(bag,left,height);
 }
 static void climb(){
  var p=mc.f_91074_;status="临时垫脚 · "+props.size();
  var next=stand.m_7918_(0,props.size(),0);
  if(!centered(next)||!floor(next.m_7495_())||!air(next)||!air(next.m_7494_())||!air(next.m_6630_(2))||props.size()>24){
   halt("垫脚位置变化 · F7 回收");return;}
  if(!p.m_20096_()&&!wasJumping&&p.m_20186_()<y(next)+.05){if(++stuck>45)halt("等待落地超时");return;}
  var hit=support(p.m_146892_(),climbGoal);
  if(p.m_20096_()&&(hit!=null||jumpReach(p.m_146892_(),next,climbGoal))){climbGoal=null;stuck=0;return;}
  if(!openCell(climbGoal)||slot(plan.get(climbGoal))<0){climbGoal=null;stopMotion();return;}
  int need=extraRise(next,climbGoal,24-props.size());
  if(need<1){stopMotion();if(!props.isEmpty())descending=true;else failed.add(climbGoal);climbGoal=null;return;}
  if(props.isEmpty()&&p.m_20096_()){scaffoldNeed=need;propId=pickProp(need);if(propId!=null)scaffoldNeed=0;}
  if(propId==null||tool(propId,props.size()+need)<0||slot(propId)<0){
   halt("需额外垫脚 ×"+need+" · 泥土和草方块免工具，石需镐木需斧 · F7");return;}
  if(Creative.bag(mc).getOrDefault(propId,0)<=left.getOrDefault(propId,0)){halt("额外垫脚材料不足 · F7 回收");return;}
  if(!equip(slot(propId)))return;
  if(++stuck>55){halt("无法垫高 · F7 回收");return;}
  if(p.m_20096_()){
   face(Vec3.m_82512_(next.m_7495_()));mc.f_91066_.f_92089_.m_7249_(true);wasJumping=true;return;
  }
  stopMotion();
  if(p.m_20186_()>y(next)+1.01){
   placeAt(next,propId,trace(p.m_146892_(),next.m_7495_(),Direction.UP),true);stuck=0;
  }
 }
 static void descend(){
  var p=mc.f_91074_;status="回收临时垫脚 · "+props.size();
  if(props.isEmpty()){descending=false;climbGoal=null;stand=null;return;}
  var top=props.keySet().stream().max(Comparator.comparingInt(Survival::y)).orElseThrow();
  if(!valid(top)||!floor(top.m_7495_())||!centered(top)||!air(top.m_7494_())){
   halt("无法安全回收 · 保留垫脚");return;
  }
  if(breaking!=null&&air(top)){
   stopMotion();props.remove(top);breaking=null;breakTicks=0;wait=8;return;}
  if(!p.m_20096_()){if(++breakTicks>120)halt("请站稳后再回收");return;}
  if(!feet().equals(top.m_7494_())||props.get(top)!=state(top)||state(top).m_155947_()){
   halt("垫脚已变化 · 拒绝拆除");return;}
  int slot=tool(id(state(top)),props.size());
  if(slot<0){halt("缺少回收工具或耐久不足");return;}
  if(!equip(slot))return;
  var hit=trace(p.m_146892_(),top,Direction.UP);
  if(hit==null||++breakTicks>120){halt("回收受阻 · 保留垫脚");return;}
  face(hit.m_82450_());mining=true;breaking=top;
  if(!mc.f_91072_.m_105296_())mc.f_91072_.m_105269_(top,Direction.UP);
  else mc.f_91072_.m_105283_(top,Direction.UP);
  p.m_6674_(InteractionHand.MAIN_HAND);
 }
 static void work(){
  var p=mc.f_91074_;
  if(jumpGoal!=null){tryAir();return;}
  if(descending){descend();return;}
  if(climbGoal!=null){climb();return;}
  if(!p.m_20096_()){if(++stuck>60)halt("请在地面继续");return;}
  var eyes=p.m_146892_();var bag=Creative.bag(mc);BlockPos best=null,hop=null;BlockHitResult hit=null;
  int manualLeft=0;boolean missing=false,special=false,unseen=false,occupied=false;
  // Preserve walking space at the doorway and lines of sight to the roof core.
  // Retry all shapes if no supported full block can be reached.
  boolean frameFirst=props.isEmpty()&&!includeTrim;
  if(frameFirst){
   frameFirst=false;
   for(BlockPos q:available){
    String k=plan.get(q);
    if(k!=null&&safe.contains(k)&&bag.getOrDefault(k,0)>0&&!failed.contains(q)&&air(q)&&hasSupport(q)){
     frameFirst=true;break;
    }
   }
  }
  List<BlockPos> todo=new ArrayList<>();
  var at=feet();
  if(!frameFirst&&!checkedExit&&props.isEmpty()&&!includeTrim&&!outside(at)){
   checkedExit=true;
   // Leave the doorway before placing a half-height threshold that may close the route.
   if(available.stream().anyMatch(q->Materials.slabs.contains(plan.get(q))&&air(q)&&bag.getOrDefault(plan.get(q),0)>0)
      &&goTo(a->outside(a)))return;
  }
  for(BlockPos q:available){
   String k=plan.get(q);if(k==null)continue;
   if(frameFirst&&Materials.slabs.contains(k))continue;
   if(!near(at,q))continue;
   if(!buildable(q,k)||bag.getOrDefault(k,0)<required(q)||failed.contains(q)||!room(at,q)||!openCell(q))continue;
   if(best!=null&&(y(best)<y(q)||y(best)==y(q)&&dist(best)<=dist(q)))continue;
   if(!clearSpace(q))continue;
   var h=support(eyes,q);if(h!=null){best=q;hit=h;}
   else if(best==null&&(hop==null||y(q)<y(hop)||y(q)==y(hop)&&dist(q)<dist(hop))&&jumpReach(eyes,at,q))hop=q;
  }
  if(best!=null&&useStep(at,best,bag))return;
  if(best!=null){status="放置 "+label(plan.get(best));placeAt(best,plan.get(best),hit,false);return;}
  if(hop!=null){
   if(!equip(slot(plan.get(hop))))return;
   jumpGoal=hop;jumpBase=at;jumpTicks=0;status="跳放 "+label(plan.get(hop));tryAir();return;
  }
  if(!props.isEmpty()){if(!extend(at,bag))descending=true;return;}
  for(var entry:plan.entrySet()){
   var q=entry.getKey();String k=entry.getValue();
   if(!valid(q)){unseen=true;continue;}
   if(!openCell(q)||failed.contains(q))continue;
   if(!buildable(q,k)){special=true;manualLeft++;continue;}
   if(bag.getOrDefault(k,0)<required(q)){missing=true;continue;}
   if(near(at,q)&&room(at,q)&&!clearSpace(q)){occupied=true;continue;}
   todo.add(q);
  }
  available.clear();available.addAll(todo);
  boolean deferred=frameFirst&&todo.removeIf(q->Materials.slabs.contains(plan.get(q)));
  if(deferred&&todo.isEmpty()){includeTrim=true;return;}
  if(todo.isEmpty()){
   scaffoldNeed=0;
   halt(missing&&Creative.skipMissing?"已跳过缺料位置"+(special?" · 另有 "+manualLeft+" 格需手放":" · 本轮结束"):missing?"可建部分已完成 · 补料后 F7":special?"剩余 "+manualLeft+" 格需手放 · 含水台阶或特殊方块":unseen?"有未加载位置 · 请靠近":occupied||!failed.isEmpty()?"放置受阻 · F7 重试":blocked>0?"已建可用位置 · 冲突 "+blocked:"本轮完成");
   return;
  }
  todo.removeIf(q->!hasSupport(q));
  if(todo.isEmpty()){if(deferred){includeTrim=true;return;}halt("没有支撑面 · 请先补一个连接方块");return;}
  todo.sort(Comparator.comparingDouble(Survival::dist));
  var choices=todo.subList(0,Math.min(32,todo.size()));
  java.util.function.Predicate<BlockPos> approach=a->{
   if(a.equals(feet())&&centered(a))return false;
   for(var q:choices)if(near(a,q)&&room(a,q)&&(support(eyes(a),q)!=null||jumpReach(eyes(a),a,q)))return true;
   return false;
  };
  // Prefer an exterior working position before walking under a low roof.
  if(goTo(a->!underRoof(a)&&!plan.containsKey(a.m_7495_())&&approach.test(a))||goTo(approach))return;
  scaffoldNeed=0;towerCapacity=0;
  for(String k:candidates()){
   int spare=Math.min(24,bag.getOrDefault(k,0)-left.getOrDefault(k,0));
   while(spare>towerCapacity&&tool(k,spare)<0)spare--;
   towerCapacity=Math.max(towerCapacity,spare);
  }
  int tried=0;
  for(var q:choices)if(y(q)>y(feet())+1&&tried++<3&&chooseTower(q))return;
  if(deferred){includeTrim=true;return;}
  if(scaffoldNeed>0&&usePack()&&!searchedProps&&props.isEmpty()&&mc.f_91074_.m_20096_()){halt("");searchedProps=true;inspectSupply(true);return;}
  if(scaffoldNeed>0){halt("下一处垫脚需 "+scaffoldNeed+" 块 · 检查工具或 F7 补给");return;}
  halt(missing?"可达部分已建 · 补料或补支撑后 F7":"无可达支撑面 · 靠近或补支撑后 F7");
 }
 static void supplyTick(){
  var p=mc.f_91074_;
  if(packTrip&&!waitingChest){
   if(!usePack()||mc.f_91080_!=null||!Pack.open()){halt("精妙背包无法打开 · 请检查装备或改用补给箱");return;}
   waitingChest=true;opened=0;ownedMenu=null;return;
  }
  if(!packTrip&&!chest()){halt("白框内需要普通箱、木制箱或木桶");return;}
  if(waitingChest){
   if(++opened>100){halt(packTrip?"背包无响应 · 检查背饰或 F6 关闭背包补给":"补给箱无响应 · F7 重试");return;}
   if(mc.f_91080_==null&&ownedMenu==null&&opened<40)return;
   var m=p.f_36096_;
   int slots=Pack.slots(m,mc.f_91080_,packTrip);
   if(slots<=0||!packTrip&&dist(supply)>30||!m.m_142621_().m_41619_()||ownedMenu!=null&&ownedMenu!=m){
    if(packTrip&&mc.f_91080_==null){halt("未打开背包 · 检查背饰");packTrip=false;prompt(false);return;}
    halt(packTrip?"未识别精妙背包 · 检查背饰或关闭背包补给":"补给操作停止");return;}
   ownedMenu=m;
   if(opened<9)return;
   if(pulledSlot>=0){
    if(pulledSlot>=slots){halt("储物格已变化");return;}
    var item=m.m_38853_(pulledSlot).m_7993_();
    if(!item.m_41619_()&&key(item).equals(pulledId)&&item.m_41613_()>=pulledCount)return;
    int got=pulledCount-(key(item).equals(pulledId)?item.m_41613_():0);
    pull.merge(pulledId,-got,Integer::sum);pulledSlot=-1;opened=9;
   }
   if(!pull.isEmpty()){
    for(int i=0;i<slots;i++){
     if(!Pack.readable(m,i,packTrip))continue;
     var item=m.m_38853_(i).m_7993_();String k=key(item);
     if(!Materials.supply(k)||item.m_41782_()||pull.getOrDefault(k,0)<=0)continue;
     boolean space=false;
     for(int j=0;j<36;j++){
      var existing=p.m_150109_().m_8020_(j);
      if(existing.m_41619_()||ItemStack.m_150942_(existing,item)&&existing.m_41613_()<existing.m_41741_()){space=true;break;}
     }
     if(!space)continue;
     pulledSlot=i;pulledCount=item.m_41613_();pulledId=k;
     mc.f_91072_.m_171799_(m.f_38840_,i,0,ClickType.QUICK_MOVE,p);wait=5;return;
    }
    boolean incomplete=pull.values().stream().anyMatch(n->n>0);
    p.m_6915_();pull.clear();fetch=waitingChest=false;ownedMenu=null;wait=6;
    if(incomplete){halt("未取足 · 检查物品栏空位和补给库存后 F7");return;}
    status="补给结束 · 继续施工";return;
   }
   chestStock.clear();
   for(int i=0;i<slots;i++){
     if(!Pack.readable(m,i,packTrip))continue;
    var item=m.m_38853_(i).m_7993_();String k=key(item);
    if(Materials.supply(k)&&!item.m_41782_())chestStock.merge(k,item.m_41613_(),Integer::sum);
   }
   p.m_6915_();halt("");prompt(true);return;
  }
  if(!path.isEmpty()){walk();return;}
  if(!p.m_20096_()){if(++stuck>50)halt("请站稳后补给");return;}
  var target=Vec3.m_82512_(supply);
  var h=mc.f_91073_.m_45547_(new ClipContext(p.m_146892_(),target,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p));
  if(p.m_146892_().m_82557_(target)>16||h.m_6662_()!=HitResult.Type.BLOCK||!supply.equals(h.m_82425_())){
   if(!goTo(a->{
    if(a.equals(feet())||eyes(a).m_82557_(target)>14)return false;
    var ray=mc.f_91073_.m_45547_(new ClipContext(eyes(a),target,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p));
    return ray.m_6662_()==HitResult.Type.BLOCK&&supply.equals(ray.m_82425_());
   }))halt("补给箱不可达 · 请靠近后 F7");
   return;
  }
  if(p.m_6144_()||!id(state(supply)).equals("barrel")&&!air(supply.m_7494_())){halt("请松开潜行，保持箱盖上方畅通");return;}
  face(target);waitingChest=true;opened=0;ownedMenu=null;
  mc.f_91072_.m_233732_(p,InteractionHand.MAIN_HAND,h);
 }
 static void run(Minecraft game,boolean press,boolean ready){
  mc=game;
  if(lost){if(active)halt("垫脚已变化 · 已锁定拆除，请手动检查后 F9");if(ready)msg("垫脚发生变化 · 请手动检查后 F9");return;} if(!survival()){if(active)halt("已停止");return;}
  if(press&&ready&&!plan.isEmpty()){onPress();return;}
  if(!active){if(ready&&!plan.isEmpty())report();return;}
  var p=mc.f_91074_;
  if(!mc.m_91302_()||(!ready&&!waitingChest)||!p.m_6084_()||p.m_21223_()<health||p.m_20159_()||p.m_20072_()||p.m_20077_()||p.m_6060_()||p.m_6117_()||mc.f_91066_.f_92096_.m_90857_()||mc.f_91066_.f_92095_.m_90857_()){
   halt("施工暂停 · 检查周围后 F7");return;
  }
  if(!waitingChest&&(p.f_36096_!=p.f_36095_||!p.f_36096_.m_142621_().m_41619_())){halt("背包操作中 · 已暂停");return;}
  if(++clock>20*60*20){halt("施工超时 · F7 继续");return;}
  if(!waitingChest)report();
  health=Math.max(health,p.m_21223_());
  if(!props.isEmpty()){
   for(var e:props.entrySet())if(!valid(e.getKey())||(state(e.getKey())!=e.getValue()&&!(e.getKey().equals(breaking)&&air(e.getKey())))){
    lost=true;halt("垫脚变化 · 停止回收");return;
   }
  }
  if(wait>0){wait--;return;}
  if(pending!=null){verify();return;}
  if(reviewAfterRecovery&&props.isEmpty()&&pending==null&&p.m_20096_()){
   halt("");packTrip=false;prompt(false);return;
  }
  if(reviewAfterRecovery&&props.isEmpty())return;
  if(fetch){supplyTick();return;}
  if(!Creative.skipMissing&&props.isEmpty()&&!descending&&jumpGoal==null&&climbGoal==null&&(checkStock||shortage>0)){
   try{update(mc);}catch(Exception ex){halt("库存核对失败 · F7 重试");return;}
   checkStock=false;
   if(shortage>0){
    halt(supply==null?"缺料 · 背包补齐后 F7":chest()?"缺料 · 白框箱补齐后 F7":"缺料 · 白框放普通箱并补料后 F7");return;
   }
  }
  if(!path.isEmpty()){walk();return;}
  work();
 }
 static final Map<String,String> overrides=new HashMap<>();
 static final Map<String,String> smartOverrides=new HashMap<>();
 static final class Review extends Screen {
  final boolean fromChest;
  final List<BlockPos> places=new ArrayList<>();
  final List<String> inputs=new ArrayList<>();
  final Map<String,Integer> bag,stock;
  final Materials.Table table=new Materials.Table(); final Map<String,String> manual=new HashMap<>(overrides);
  final boolean fromPack;
  String extra;int extraCount;
  boolean pickingProp;
  int spare(String k){return Math.max(0,stock.getOrDefault(k,0)-recipe.need.getOrDefault(k,0));}
  String propName(){return Creative.propChoice==0?"智能选择":label(pillarBlocks.get(Creative.propChoice-1));}
  void chooseProp(int index){
   if(index<0||index>pillarBlocks.size())return;
   Creative.propChoice=index;pickingProp=false;refreshProp();
  }
  final Map<String,String> pins=new HashMap<>(smartOverrides);
  int selected,scroll,skips,fulfilled,unknown;

  Materials recipe;
  Review(boolean box){
   super(Component.m_237113_("施工确认"));
   fromChest=box;fromPack=box&&packTrip;bag=Creative.bag(mc);stock=new TreeMap<>(bag);
   if(box)chestStock.forEach((k,v)->stock.merge(k,v,Integer::sum));
   for(var e:original.entrySet()){
    var q=e.getKey();
    if(!valid(q)){unknown++;continue;}
    if(air(q)){places.add(q);inputs.add(e.getValue());}
    else if(partial(q)){places.add(q);inputs.add(plan.get(q)+"#finish");}
    else if((Objects.equals(plan.get(q),id(state(q)))||Materials.base(e.getValue()).equals(id(state(q))))&&sameShape(q,state(q)))fulfilled++;
    else skips++;
   }
   selected=mode;
   if(selected==0&&new Materials(inputs,stock,0).shortage>0&&stock.keySet().stream().anyMatch(Materials::supply))selected=1;
   refresh();
  }
  void refresh(){
   recipe=selected==1?new Materials(inputs,stock,1,"cobblestone",pins):Materials.plan(inputs,stock,selected,manual);table.load(inputs,recipe);
   scroll=Math.max(0,Math.min(scroll,table.size()-1));
   refreshProp();
  }
  void refreshProp(){
   extra=null;extraCount=0;
   if(scaffoldNeed>0){
    extra=scaffold(bag,recipe.need,scaffoldNeed);
    if(extra==null)extra=scaffold(stock,recipe.need,scaffoldNeed);
    if(extra!=null)extraCount=Math.max(0,recipe.need.getOrDefault(extra,0)+scaffoldNeed-bag.getOrDefault(extra,0));
   }
  }
  void commit(){
   if(recipe.total==0||unknown>0){halt("无可施工位置或区块未加载");m_7379_();return;}
   if(!bag.equals(Creative.bag(mc))){halt("背包有变化 · F7 重新确认");m_7379_();return;}
   mode=selected;smartOverrides.clear();if(mode==1)smartOverrides.putAll(pins);overrides.clear();if(mode==2)overrides.putAll(manual);
   for(int i=0;i<places.size();i++){
    var q=places.get(i);if(!air(q))continue;
    String k=recipe.targets[i];if(k==null)plan.remove(q);else plan.put(q,k);
   }
   name=baseName+" · "+Materials.labels[mode];
   pull.clear();
   if(fromChest)for(var e:recipe.need.entrySet()){
    String k=e.getKey();int n=e.getValue()-bag.getOrDefault(k,0);
    if(n>0&&chestStock.getOrDefault(k,0)>0&&Materials.supply(k))pull.put(k,n);
   }
   if(fromChest&&extra!=null&&extraCount>0)pull.put(extra,extraCount);
   packTrip=fromPack;
   m_7379_();begin(!pull.isEmpty());wait=6;
  }
  int width(){return Math.min(f_96543_-12,470);}
  int height(){return Math.min(f_96544_-10,340);}
  int rows(){return Math.max(1,(height()-135)/20);}
  void line(GuiGraphics g,String s,int x,int y,int w,int col){g.m_280056_(f_96547_,f_96547_.m_92834_(s,w),x,y,col,false);}
  boolean btn(GuiGraphics g,int x,int y,int w,String t,boolean sel,double mx,double my){
   boolean hot=mx>=x&&mx<x+w&&my>=y&&my<y+19;
   if(g!=null){
    g.m_280509_(x,y,x+w,y+19,sel?Creative.mint:hot?0xff446580:0xff283e56);
    line(g,t,x+Math.max(3,(w-f_96547_.m_92895_(t))/2),y+5,w-4,sel?0xff10242b:Creative.white);
   }
   return hot;
  }
  void propMenu(GuiGraphics g,double mx,double my,int x,int y,int w,int h){
   int cell=(w-22)/2,step=Math.min(32,(h-81)/(pillarBlocks.size()/2+1));
   if(g!=null){
    g.m_280509_(x,y,x+w,y+h,0xff101c2b);
    line(g,"选择垫脚材料  /  "+propName(),x+10,y+9,w-20,Creative.mint);
    line(g,"可用数量已扣除建筑预留 · "+(scaffoldNeed>0?"本次需要 "+scaffoldNeed+" 块":"按需垫高"),x+10,y+25,w-20,Creative.sub);
   }
   String hint="选中即生效 · 返回施工页确认后才会取料";
   for(int i=0;i<=pillarBlocks.size();i++){
    int a=x+9+(i%2)*(cell+4),b=y+41+i/2*step;
    boolean hot=mx>=a&&mx<a+cell&&my>=b&&my<b+step-2;
    if(g==null){if(hot){chooseProp(i);return;}continue;}
    boolean chosen=i==Creative.propChoice;
    g.m_280509_(a,b,a+cell,b+step-2,chosen?0xff195049:hot?0xff36566c:0xff23364b);
    int cy=b+step/2-5;
    if(i==0){line(g,"智能选择 · 泥土优先",a+6,cy,cell-10,Creative.mint);continue;}
    String k=pillarBlocks.get(i-1);
    int n=spare(k),need=Math.max(1,scaffoldNeed);
    boolean ok=tool(k,need)>=0;
    String req=(k.equals("dirt")||k.equals("grass_block"))?"徒手":k.equals("cobblestone")?"镐":"斧";
    if(k.equals("grass_block")&&ok)req="掉泥土";String stat="余"+n+" "+(ok?req:(k.equals("dirt")||k.equals("grass_block"))?"需空栏":"缺"+req);
    int sw=f_96547_.m_92895_(stat);
    MaterialView.icon(g,k,a+2,cy-4);
    line(g,label(k),a+21,cy,cell-sw-28,Creative.white);
    line(g,stat,a+cell-sw-4,cy,sw+1,ok&&n>=need?Creative.mint:0xffffb480);
    if(hot)hint=label(k)+" · 库存 "+stock.getOrDefault(k,0)+" · 预留 "+recipe.need.getOrDefault(k,0)+" · 可用 "+n+(ok?"":" · 检查工具或耐久");
   }
   if(g!=null)line(g,hint,x+10,y+h-37,w-20,Creative.sub);
   if(btn(g,x+9,y+h-25,70,"返回",false,mx,my)&&g==null)pickingProp=false;
  }
  void draw(GuiGraphics g,double mx,double my){
   int w=width(),h=height(),x=(f_96543_-w)/2,y=(f_96544_-h)/2,b=y+h,tw=(w-24)/3;
   if(pickingProp){propMenu(g,mx,my,x,y,w,h);return;}
   if(g!=null){
    g.m_280509_(x,y,x+w,b,0xff101c2b);
    line(g,(fromPack?"精妙背包 · 换料":fromChest?"补给箱 · 换料":"生存施工确认")+"  /  "+baseName,x+10,y+9,w-155,Creative.mint);
    line(g,"待建 "+recipe.total+"  省略 "+recipe.skipped+"  冲突 "+skips,x+10,y+26,154,Creative.white);
    line(g,recipe.shortageText(Survival::label,w<400?1:2),x+165,y+26,w-175,recipe.shortage>0?MaterialView.red:MaterialView.green);
    MaterialView.render(g,f_96547_,table,recipe,selected,x+9,y+80,w-18,rows(),scroll,mx,my,false,fromChest);
    int start=table.pick==null?scroll:table.offset;
    line(g,(table.size()>rows()?"滚轮 "+(start+1)+"/"+table.size()+"   ":"")+(unknown>0?"未加载 "+unknown+" 格":table.pick!=null?(selected==1?"首行恢复智能替代 · 返回取消":"首行恢复原料 · 返回取消"):selected==2?"点击原料换同类方块 · 已建部分保留":selected==1?"点击原料调整替补 · 半砖按图纸层位放置":"末列为备料状态 · 半砖按图纸层位放置"),x+10,b-49,w-20,Creative.sub);
    String from=fromPack?"物品栏 + 精妙背包":fromChest?"物品栏 + 箱子":"物品栏";
    String aux=scaffoldNeed==0?(Creative.propChoice==0?"垫脚按需使用":propName()+" · 可用 "+spare(pillarBlocks.get(Creative.propChoice-1))):("本次垫脚 ×"+scaffoldNeed+" "+(extra==null?"缺额外材料或工具":label(extra)+(extraCount>0?" 取"+extraCount:"")));
    line(g,from+" · "+aux+(fromChest?" · 按整组取料":""),x+10,b-38,w-20,extra==null&&scaffoldNeed>0?0xffffb480:Creative.mint);
   }
   if(btn(g,x+w-146,y+3,137,"垫脚 · "+propName()+" ▾",true,mx,my)&&g==null){pickingProp=true;return;}
   if(g==null&&selected!=0&&mx>=x+9&&mx<x+w-9&&my>=y+80&&my<y+80+rows()*20){
    if(table.click((table.pick==null?scroll:table.offset)+(int)(my-y-80)/20,selected==1?pins:manual,recipe))refresh();
    return;
   }
   for(int i=0;i<3;i++){
    String t=Materials.labels[i];
    if(btn(g,x+9+i*(tw+3),y+42,tw,t,selected==i,mx,my)&&g==null){
     scroll=0;
     selected=i;refresh();return;
    }
   }
   if(btn(g,x+9,b-26,57,table.pick==null?"取消":"返回",false,mx,my)&&g==null){if(table.pick!=null)table.pick=null;else m_7379_();return;}
   if(table.pick!=null)return;
   int unit=(w-24)/4;
   if(chest()&&btn(g,x+9+unit,b-26,unit-3,fromChest&&!fromPack?"重读箱子":"补给箱",false,mx,my)&&g==null){
    m_7379_();inspectSupply(false);return;}
   if(usePack()&&btn(g,x+9+unit*2,b-26,unit-3,fromPack?"重读背包":"精妙背包",false,mx,my)&&g==null){
    m_7379_();inspectSupply(true);return;}
   if(btn(g,x+9+unit*3,b-26,unit,fromChest?"取料并继续":"确认开工",recipe.total>0&&unknown==0,mx,my)&&g==null)commit();
  }
  @Override public boolean m_6050_(double x,double y,double d){if(pickingProp)return true;if(table.pick!=null){table.move(-(int)Math.signum(d),rows());return true;}scroll=Math.max(0,Math.min(table.size()-rows(),scroll-(int)Math.signum(d)));return true;}
  @Override public boolean m_6375_(double x,double y,int button){if(button==0)draw(null,x,y);return true;}
  @Override public void m_88315_(GuiGraphics g,int mx,int my,float dt){m_280273_(g);draw(g,mx,my);}
 }
}



