package archicraft;
import java.util.*;
class Heights { static boolean searchedProps; static boolean usePack(){return false;} static void inspectSupply(boolean pack){throw new AssertionError();}
 record BlockPos(int x,int y,int z){
  BlockPos m_7918_(int a,int b,int c){return new BlockPos(x+a,y+b,z+c);}
  BlockPos m_7495_(){return m_7918_(0,-1,0);}
  BlockPos m_7494_(){return m_7918_(0,1,0);}
  BlockPos m_6630_(int n){return m_7918_(0,n,0);}
 }
 record Vec3(double x,double y,double z){
  Vec3 m_82520_(double a,double b,double c){return new Vec3(x+a,y+b,z+c);}
  static Vec3 m_82512_(BlockPos p){return new Vec3(p.x+.5,p.y+.5,p.z+.5);}
 }
 record AABB(BlockPos p){}
 record BlockHitResult(){Vec3 m_82450_(){return null;}}
 static int x(BlockPos p){return p.x;}static int y(BlockPos p){return p.y;}static int z(BlockPos p){return p.z;}
 static Map<BlockPos,String> plan=new LinkedHashMap<>(),original=plan,props=new HashMap<>(),world=new HashMap<>();
 static Set<BlockPos> available=new LinkedHashSet<>(),failed=new HashSet<>();
 static String k="cobblestone",status="",propId=k;
 static Map<String,Integer> left=new HashMap<>();static Set<String> safe=Materials.allowed;
 static int stuck,blocked,placed,removed,flights,peak,steps,wait;
 static boolean descending,wasJumping,running,tools;
 static BlockPos pending,climbGoal,stand,supply,feet;
 static double jump;
 static int stock=120;static class Creative{static boolean skipMissing;static Map<String,Integer> bag(Object mc){return Map.of(k,stock);}}
 static class Direction{static int UP=1;}
 static class MC{
  MC f_91074_=this,f_91073_=this,f_91066_=this,f_92089_=this;
  void m_7249_(boolean pressed){wasJumping=pressed;}
  boolean m_20096_(){return jump==0;}
  double m_20185_(){return feet.x+.5;}double m_20189_(){return feet.z+.5;}double m_20186_(){return feet.y+jump;}
  Vec3 m_146892_(){return eyes(feet).m_82520_(0,jump,0);}
  boolean m_45772_(AABB b){return room(feet,b.p);}
  String m_21205_(){return k;}
 }
 static MC mc=new MC();
 static String key(String s){return s;}static String label(String s){return s;}
 static boolean clearSpace(BlockPos p){return mc.m_45772_(new AABB(p));}
 static boolean openCell(BlockPos p){return air(p);} static boolean buildable(BlockPos p,String k){return Materials.automatic(k);}static int required(BlockPos p){return 1;} static boolean air(BlockPos p){return p.y>=0&&!world.containsKey(p);}
 static boolean floor(BlockPos p){return !air(p);}
 static boolean valid(BlockPos p){return true;}
 static boolean accessible(BlockPos p){return air(p)&&air(p.m_7494_())&&floor(p.m_7495_());}
 static String state(BlockPos p){return world.get(p);}
 static BlockPos feet(){return feet;}
 static Vec3 eyes(BlockPos p){return new Vec3(p.x+.5,p.y+1.62,p.z+.5);}
 static List<String> candidates(){return List.of(k);}static int scaffoldNeed;static int slot(String id){return 0;}static int tool(String id,int n){return tools?1:-1;}
 static String pickProp(int n){return tools?k:null;}
 static boolean equip(int n){return true;}
 static void stopMotion(){wasJumping=false;}
 static void face(Vec3 p){}
 static boolean centered(BlockPos p){return feet.x==p.x&&feet.z==p.z;}
 static void halt(String reason){running=false;status=reason;}
 static BlockHitResult trace(Vec3 e,BlockPos p,int side){return new BlockHitResult();}
 static double dist(BlockPos p){return Math.pow(feet.x-p.x,2)+Math.pow(feet.z-p.z,2)+Math.pow(feet.y-p.y,2);}
 static boolean hasSupport(BlockPos p){return floor(p.m_7495_())||floor(p.m_7494_())||floor(p.m_7918_(1,0,0))||floor(p.m_7918_(-1,0,0));}
 static BlockHitResult support(Vec3 eye,BlockPos p){
  if(Math.pow(eye.x-p.x-.5,2)+Math.pow(eye.z-p.z-.5,2)+Math.pow(eye.y-p.y,2)>19.8)return null;
  if(floor(p.m_7495_())&&eye.y>p.y||floor(p.m_7494_())&&eye.y<p.y+1||floor(p.m_7918_(1,0,0))&&eye.x<p.x+1||floor(p.m_7918_(-1,0,0))&&eye.x>p.x)return new BlockHitResult();
  return null;
 }
 static BlockPos bp(Route.Cell a){return new BlockPos(a.x(),a.y(),a.z());}
 static boolean goTo(java.util.function.Predicate<BlockPos> goal){
  var r=Route.find(new Route.Cell(feet.x,feet.y,feet.z),a->air(bp(a)),a->floor(bp(a)),a->goal.test(bp(a)),250);
  if(r==null)return false;if(!r.isEmpty()){feet=bp(r.get(r.size()-1));if(feet.y>0)steps++;}
  return true;
 }
 static void placeAt(BlockPos q,String id,BlockHitResult hit,boolean temp){
  assert hit!=null&&air(q);world.put(q,id);pending=q;
  if(temp){props.put(q,id);feet=q.m_7494_();placed++;peak=Math.max(peak,props.size());}
  else{stock--;available.remove(q);if(jump>0)flights++;}
 }
 static void descend(){
  if(props.isEmpty()){descending=false;stand=null;return;}
  assert available.isEmpty():"premature teardown: "+available;
  feet=feet.m_7495_();assert props.remove(feet)!=null;world.remove(feet);removed++;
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
  todo.sort(Comparator.comparingDouble(Heights::dist));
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

 static void run(int height,boolean gate){
  plan.clear();world.clear();available.clear();props.clear();missedJump.clear();failed.clear();
  jumpGoal=climbGoal=stand=null;tools=!gate;wasJumping=descending=false;stuck=placed=removed=peak=steps=flights=0;
  feet=new BlockPos(0,0,-3);running=true;
  for(int i=0;i<height;i++){plan.put(new BlockPos(gate?-2:0,i,0),k);if(gate)plan.put(new BlockPos(2,i,0),k);}
  if(gate)for(int x=-1;x<=1;x++)plan.put(new BlockPos(x,3,0),k);
  available.addAll(plan.keySet());
  for(int t=0;t<160&&running;t++){jump=wasJumping?1.16:0;pending=null;work();}
  System.out.println((gate?"gate":"tower")+height+" placed="+placed+" removed="+removed+" peak="+peak+" air="+flights+" steps="+steps+" status="+status);
  assert !running&&available.isEmpty()&&world.equals(plan)&&peak==placed&&removed==placed;
  if(gate)assert placed==0&&steps>0;else assert placed==height-3;
 }
 public static void main(String[] args){run(4,true);run(4,false);run(8,false);
  k="jungle_log";run(4,true);
  plan.clear();world.clear();available.clear();failed.clear();feet=new BlockPos(0,0,-3);
  running=true;stock=1;jumpGoal=climbGoal=null;jump=0;
  plan.put(new BlockPos(0,0,0),k);plan.put(new BlockPos(1,0,0),k);plan.put(new BlockPos(2,0,0),"oak_slab");
  available.addAll(plan.keySet());
  for(int t=0;t<20&&running;t++){pending=null;work();}
  assert !running&&world.size()==1&&stock==0&&world.containsValue(k):status;
  System.out.println("Partial jungle log placement + skipped slab OK");
 }
}