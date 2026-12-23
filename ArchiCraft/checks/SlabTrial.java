package archicraft;
import java.util.*;
import java.nio.file.*;
import com.google.gson.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.*;
import net.minecraft.resources.ResourceLocation;
import static net.minecraft.world.level.block.state.properties.SlabType.*;

class SlabTrial {
 static final Map<BlockPos,BlockState> world=new HashMap<>(),props=new LinkedHashMap<>(),halves=new HashMap<>();
 static final Map<BlockPos,String> plan=new LinkedHashMap<>(),original=new LinkedHashMap<>();
 static final Set<BlockPos> available=new LinkedHashSet<>(),failed=new HashSet<>();
 static final Set<String> safe=Materials.allowed;
 static final Map<String,Integer> left=new HashMap<>(),stock=new HashMap<>();
 static final List<Route.Cell> path=new ArrayList<>();
 static final int MAX_RANGE=6000;
 static BlockPos feet,pending,climbGoal,stand,supply;
 static SlabType pendingHalf;
 static String status,propId,pendingId,selected;
 static int before,attempts,stuck,wait,blocked,scaffoldNeed,placed,peak,removed,clicks;
 static boolean wasJumping,descending,running,temporary,searchedProps;
 static double jump;
 static Level level;
 static BlockState airState,stone,oak;
 static class Creative{
  static boolean skipMissing=true;
  static Map<BlockPos,BlockState> states=new HashMap<>();
  static Map<String,Integer> bag(Object o){return stock;}
 }
 static class Grid implements BlockGetter{
  Grid f_91073_=this,f_91074_=this,f_91066_=this,f_92089_=this;
  public int m_141928_(){return 384;}public int m_141937_(){return -64;}
  public BlockEntity m_7702_(BlockPos p){return null;}
  public BlockState m_8055_(BlockPos p){return world.getOrDefault(p,y(p)<-60?stone:airState);}
  public FluidState m_6425_(BlockPos p){return m_8055_(p).m_60819_();}
  void m_7249_(boolean pressed){wasJumping=pressed;}
  boolean m_20096_(){return jump==0;}
  double m_20185_(){return x(feet)+.5;}double m_20189_(){return z(feet)+.5;}double m_20186_(){return y(feet)+jump;}
  Vec3 m_146892_(){return eyes(feet).m_82520_(0,jump,0);}
  Vec3 m_20182_(){return new Vec3(m_20185_(),m_20186_(),m_20189_());}
  BlockPos m_20183_(){return feet;}
  boolean m_45772_(AABB box){
   for(var e:world.entrySet())if(box.m_82381_(SlabPlacement.bounds(e.getKey(),e.getValue())))return false;
   return !box.m_82381_(new AABB(m_20185_()-.3,m_20186_(),m_20189_()-.3,m_20185_()+.3,m_20186_()+1.8,m_20189_()+.3));
  }
  String m_21205_(){return selected;}
 }
 static Grid mc=new Grid();
 static final class Context extends BlockPlaceContext{
  Context(ItemStack stack,BlockHitResult hit){super(level,null,InteractionHand.MAIN_HAND,stack,hit);}
 }
 static BlockState predict(BlockPos dest,BlockHitResult hit,Block block){
  var ctx=new Context(new ItemStack(block),hit);
  assert ctx.m_7059_()&&ctx.m_8083_().equals(dest):"wrong cell "+ctx.m_8083_()+" for "+dest;
  var actual=block.m_5573_(ctx);
  assert actual!=null&&actual.m_60710_(level,dest);
  assert SlabPlacement.dry(actual)==SlabPlacement.result(dest,hit):actual;
  return actual;
 }
 static boolean valid(BlockPos p){return p!=null&&y(p)>=-64&&y(p)<320;}
 static boolean floor(BlockPos p){return valid(p)&&state(p).m_60838_(mc,p);}
 static boolean air(BlockPos p){return valid(p)&&state(p).m_60795_();}
 static String key(String k){return k;}static String label(String k){return k;}
 static String xyz(BlockPos b){return b.toString();}
 static boolean equip(int i){return i>=0;}
 static int slot(String k){selected=k;return stock.getOrDefault(k,0)>0?0:-1;}
 static boolean usePack(){return false;}
 static void inspectSupply(boolean b){throw new AssertionError();}
 static List<String> candidates(){return List.of("grass_block");}
 static int tool(String k,int n){return 1;}
 static String pickProp(int n){return stock.getOrDefault("grass_block",0)>=n?"grass_block":null;}
 static void face(Vec3 p){}
 static void stopMotion(){wasJumping=false;}
 static void halt(String s){running=false;status=s;}
 static BlockHitResult trace(Vec3 eye,BlockPos p,Direction side){
  Vec3 point=Vec3.m_82512_(p).m_231075_(side,.499);
  if(eye.m_82557_(point)>4.45*4.45)return null;
  var h=mc.m_45547_(new ClipContext(eye,point,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,null));
  return h.m_6662_()==HitResult.Type.BLOCK&&p.equals(h.m_82425_())&&side==h.m_82434_()?h:null;
 }
 static void placeAt(BlockPos p,String k,BlockHitResult hit,boolean prop){
  assert hit!=null:"unreachable "+p;
  assert stock.getOrDefault(k,0)>0;
  var block=BuiltInRegistries.f_256975_.m_7745_(new ResourceLocation("minecraft",k));
  var result=block.m_49966_();
  pendingHalf=null;
  if(block instanceof SlabBlock){
   result=predict(p,hit,block);
   pendingHalf=SlabPlacement.dry(result);
   assert SlabPlacement.dry(Creative.states.get(p))==DOUBLE||sameShape(p,result);
   assert (pendingHalf==DOUBLE)==partial(p);
   clicks++;
  }else assert air(p);
  world.put(p,result);before=stock.get(k);stock.put(k,before-1);
  pendingId=k;pending=p;temporary=prop;
  verify();assert pending==null;
  if(prop){placed++;peak=Math.max(peak,props.size());feet=p.m_7494_();}
 }
 static void descend(){
  if(props.isEmpty()){descending=false;stand=null;return;}
  feet=feet.m_7495_();assert props.remove(feet)==world.remove(feet);removed++;
 }
  static int x(BlockPos b){return b.m_123341_();}
 static int y(BlockPos b){return b.m_123342_();}
 static int z(BlockPos b){return b.m_123343_();}
 static BlockPos feet(){return mc.f_91074_.m_20183_();}
 static Route.Cell cell(BlockPos p){return new Route.Cell(x(p),y(p),z(p));}
 static BlockPos pos(Route.Cell p){return new BlockPos(p.x(),p.y(),p.z());}
 static String id(BlockState s){var k=BuiltInRegistries.f_256975_.m_7981_(s.m_60734_());return k.m_135827_().equals("minecraft")?k.m_135815_():"";}
 static BlockState state(BlockPos p){return mc.f_91073_.m_8055_(p);}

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
    SlabPlacement.dry(Creative.states.get(q)),SlabTrial::valid,SlabTrial::floor);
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
  todo.sort(Comparator.comparingDouble(SlabTrial::dist));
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

 static BlockHitResult support(Vec3 from,BlockPos target){
  if(Materials.slabs.contains(plan.get(target))){
   return SlabPlacement.find(mc.f_91073_,null,from,target,SlabPlacement.dry(Creative.states.get(target)),
     partial(target)?SlabPlacement.dry(halves.get(target)):null,Math.min(4.45,4.5),SlabTrial::valid,SlabTrial::floor);
  }
  for(Direction d:Direction.values()){
   var p=target.m_121945_(d);
   if(!floor(p))continue;
   var h=trace(from,p,d.m_122424_());
   if(h!=null)return h;
  }
  return null;
 }

 static BlockState slab(SlabType t){return oak.m_61124_(SlabBlock.f_56353_,t);}
 static BlockHitResult find(Vec3 eye,BlockPos p,SlabType want,SlabType partial){
  return SlabPlacement.find(mc,null,eye,p,want,partial,4.45,SlabTrial::valid,SlabTrial::floor);
 }
 static void geometry(){
  BlockPos q=new BlockPos(-4,-57,-7);
  var c=Vec3.m_82512_(q);
  for(Direction d:Direction.values()){
   var p=q.m_121945_(d);var eye=c.m_231075_(d,-2);
   for(SlabType t:List.of(TOP,BOTTOM)){
    for(BlockState support:List.of(stone,slab(TOP),slab(BOTTOM),slab(DOUBLE))){
     world.clear();world.put(p,support);
     var s=SlabPlacement.type(support);
     boolean legal=d==Direction.DOWN?t==BOTTOM&&s!=BOTTOM:d==Direction.UP?t==TOP&&s!=TOP:s==null||s==DOUBLE||s==t;
     var hit=find(eye,q,t,null);
     assert legal==(hit!=null):d+" "+t+" "+s+" "+hit;
     if(legal)assert SlabPlacement.dry(predict(q,hit,oak.m_60734_()))==t;
    }
   }
  }
  for(var t:List.of(TOP,BOTTOM)){
   world.clear();world.put(q,slab(t));
   var eye=c.m_82520_(0,t==TOP?-2:2,0);
   assert find(eye,q,t,null)==null&&find(eye,q,DOUBLE,null)==null;
   var hit=find(eye,q,DOUBLE,t);assert hit!=null;
   assert SlabPlacement.dry(predict(q,hit,oak.m_60734_()))==DOUBLE;
   assert !SlabPlacement.sameShape(slab(t),slab(DOUBLE));
  }
  world.clear();world.put(q.m_7495_(),stone);
  assert find(c.m_82520_(0,6,0),q,BOTTOM,null)==null;
  world.put(q.m_7494_(),stone);assert find(c.m_82520_(0,2,0),q,BOTTOM,null)==null;
  assert SlabPlacement.dry(slab(TOP).m_61124_(SlabBlock.f_56354_,true))==null;
  assert !SlabPlacement.sameShape(slab(TOP),slab(BOTTOM));
  System.out.println("48 face/half/support cases, both merges, obstruction, water and reach OK");
 }
 static void clear(){
  world.clear();props.clear();halves.clear();plan.clear();original.clear();stock.clear();Creative.states.clear();
  path.clear();available.clear();failed.clear();missedJump.clear();
  jumpBase=jumpGoal=stand=climbGoal=pending=supply=null;
  wasJumping=descending=includeTrim=checkedExit=false;jump=0;running=true;stuck=placed=peak=removed=clicks=scaffoldNeed=0;
  feet=new BlockPos(0,-60,-5);
 }
 static void execute(){
  available.addAll(plan.keySet());
  for(int n=0;n<800&&running;n++){
   jump=wasJumping?1.16:0;
   if(!path.isEmpty()){feet=pos(path.remove(0));continue;}
   if(Boolean.getBoolean("detail"))System.out.println("at "+feet+" "+status+" remaining "+available.size()+" props "+props.size());
   work();
  }
  assert !running:"loop "+status+" "+available;
  assert props.isEmpty()&&placed==removed:"orphan props";
 }
 static void cottage(JsonArray cells,int turn,boolean fresh,int shortage){
  clear();
  stock.put("oak_slab",64);stock.put("grass_block",64);stock.put("jungle_planks",fresh?60-shortage:0);
  for(var el:cells){
   var a=el.getAsJsonArray();int x=a.get(0).getAsInt(),y=a.get(1).getAsInt(),z=a.get(2).getAsInt();
   for(int n=0;n<turn;n++){int v=x;x=-z;z=v;}
   BlockPos q=new BlockPos(x,y-60,z);String k=a.get(3).getAsString();
   boolean step=Materials.slabs.contains(k);
   var block=BuiltInRegistries.f_256975_.m_7745_(new ResourceLocation("minecraft",step?k:"jungle_planks"));
   if(!fresh&&!step)world.put(q,block.m_49966_());
   Creative.states.put(q,block.m_49966_());
   original.put(q,k);plan.put(q,step?"oak_slab":"jungle_planks");
  }
  execute();
  System.out.println("Cottage "+turn+" fresh="+fresh+" woodShort="+shortage+" slabs="+clicks+" grass="+placed+" peak="+peak+" status="+status);
  assert clicks==35&&stock.get("oak_slab")==29&&stock.get("jungle_planks")==0:available;
  int missing=0;
  for(var e:plan.entrySet()){
   if(air(e.getKey())&&e.getValue().equals("jungle_planks")){missing++;continue;}
   assert id(state(e.getKey())).equals(e.getValue())&&sameShape(e.getKey(),state(e.getKey())):e;
  }
  assert missing==shortage;
 }
 public static void main(String[] args)throws Exception{
  RealRegistry.main(args);
  level=(Level)Class.forName("archicraft.GridLevel").getConstructor(BlockGetter.class).newInstance(mc);
  stone=BuiltInRegistries.f_256975_.m_7745_(new ResourceLocation("minecraft","stone")).m_49966_();
  airState=BuiltInRegistries.f_256975_.m_7745_(new ResourceLocation("minecraft","air")).m_49966_();
  oak=BuiltInRegistries.f_256975_.m_7745_(new ResourceLocation("minecraft","oak_slab")).m_49966_();
  geometry();
  for(int n:new int[]{1,2}){
   clear();var q=new BlockPos(0,-60,0);plan.put(q,"oak_slab");original.put(q,"oak_slab#2");
   stock.put("oak_slab",n);Creative.states.put(q,slab(DOUBLE));execute();
   assert clicks==(n==2?2:0)&&halves.isEmpty()&&(n==1?air(q):SlabPlacement.dry(state(q))==DOUBLE);
  }
  clear();var q=new BlockPos(0,-58,0);
  plan.put(q,"oak_slab");original.put(q,"oak_slab");Creative.states.put(q,slab(TOP));
  world.put(q.m_7494_(),stone);stock.put("oak_slab",1);execute();assert clicks==1&&sameShape(q,state(q));
  var cells=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject().getAsJsonArray("cells");
  clear();
  Creative.states.put(q,slab(TOP));world.put(q,slab(BOTTOM));
  pending=q;pendingId="oak_slab";pendingHalf=TOP;before=64;stock.put(pendingId,63);available.add(q);
  verify();assert !running&&pending==null&&available.contains(q)&&status.contains("层位不符");
  for(boolean fresh:new boolean[]{false,true})for(int i=0;i<4;i++)cottage(cells,i,fresh,0);
  for(int i=0;i<4;i++)cottage(cells,i,true,1);
  System.out.println("Slab placement regression OK");
 }
}
