package archicraft;
import static archicraft.ArchiCraft.Client.*;
import java.util.*;

import org.lwjgl.glfw.GLFW;

final class Survival {
 static net.minecraft.class_310 mc;
 static boolean active,pressed,wasMoving,wasJumping,mining,started,fetch,waitingChest;
 static boolean lost;
 static final Set<net.minecraft.class_2338> available=new LinkedHashSet<>();
 static final List<String> pillarBlocks=List.of("dirt","cobblestone","oak_planks","spruce_planks","birch_planks","dark_oak_planks","jungle_planks","oak_log","birch_log","spruce_log","dark_oak_log","jungle_log","grass_block");
 static final int MAX_RANGE=6000;
 static int equipTries;
 static int fx,fz,mode,wait,clock,opened,originalSlot=-1,stuck;
 static float health;
 static String status="",baseName="",replacement="";
 static net.minecraft.class_2338 supply;
 static Map<net.minecraft.class_2338,String> original=new LinkedHashMap<>();
 static final Set<net.minecraft.class_2338> failed=new HashSet<>();
 static final List<Route.Cell> path=new ArrayList<>();
 static final Map<String,Integer> chestStock=new TreeMap<>();
 static final Map<String,Integer> pull=new LinkedHashMap<>();
 static final Map<net.minecraft.class_2338,net.minecraft.class_2680> props=new LinkedHashMap<>();
 static final Map<net.minecraft.class_2338,net.minecraft.class_2680> halves=new HashMap<>();
 static net.minecraft.class_2771 pendingHalf;
 static net.minecraft.class_2338 pending,climbGoal,stand,breaking;
 static String pendingId,propId;
 static int before,attempts,breakTicks;
 static boolean temporary,descending;
 static net.minecraft.class_1703 ownedMenu;
 static boolean packTrip;
 static boolean searchedProps; static int scaffoldNeed;
 static boolean usePack(){return Creative.usePack&&Pack.present();}
 static void inspectSupply(boolean pack){
  packTrip=pack;pull.clear();chestStock.clear();begin(true);
 }
 static int pulledSlot=-1,pulledCount;
 static String pulledId="";
 static String label(String id){return net.minecraft.class_2561.method_43471("block.minecraft."+id).getString();}
 static String xyz(net.minecraft.class_2338 b){return b==null?"无安全空位":x(b)+" "+y(b)+" "+z(b);}
 static int x(net.minecraft.class_2338 b){return b.method_10263();}
 static int y(net.minecraft.class_2338 b){return b.method_10264();}
 static int z(net.minecraft.class_2338 b){return b.method_10260();}
 static net.minecraft.class_2338 feet(){return mc.field_1724.method_24515();}
 static Route.Cell cell(net.minecraft.class_2338 p){return new Route.Cell(x(p),y(p),z(p));}
 static net.minecraft.class_2338 pos(Route.Cell p){return new net.minecraft.class_2338(p.x(),p.y(),p.z());}
 static String id(net.minecraft.class_2680 s){var k=net.minecraft.class_7923.field_41175.method_10221(s.method_26204());return k.method_12836().equals("minecraft")?k.method_12832():"";}
 static net.minecraft.class_2680 state(net.minecraft.class_2338 p){return mc.field_1687.method_8320(p);}
 static boolean valid(net.minecraft.class_2338 p){return p!=null&&!mc.field_1687.method_31606(p)&&mc.field_1687.method_22340(p)&&mc.field_1687.method_8621().method_11952(p);}
 static boolean air(net.minecraft.class_2338 p){return valid(p)&&state(p).method_26215();}
 static final Set<String> danger=Set.of("magma_block","cactus","powder_snow","slime_block","honey_block","ice","blue_ice","packed_ice","frosted_ice","tnt");
 static boolean floor(net.minecraft.class_2338 p){
  if(!valid(p))return false;
  var s=state(p);String k=id(s);
  return !k.isEmpty()&&!s.method_31709()&&s.method_26234(mc.field_1687,p)&&s.method_26227().method_15769()&&!danger.contains(k);
 }
 static boolean survival(){return mc!=null&&mc.field_1724!=null&&mc.field_1761!=null&&mc.field_1761.method_2920()==net.minecraft.class_1934.field_9215;}
 static void initialize(net.minecraft.class_310 game,net.minecraft.class_2338 base,int dx,int dz,int selected,String title){
  mc=game;fx=dx;fz=dz;mode=selected;baseName=title;
  if(!survival())return;
  selectSupply(base,dx,dz);
 }
 static void selectSupply(net.minecraft.class_2338 base,int dx,int dz){
  supply=null;
  for(int r:new int[]{3,4,2,5,6})for(int sign:new int[]{1,-1}){
   var b=base.method_10069(sign*r*dz,0,-sign*r*dx);
   if(!original.containsKey(b)&&air(b)&&air(b.method_10084())&&floor(b.method_10074())){
    supply=b;return;
   }
  }
 }
 static void move(int dx,int dz){
  if(original.isEmpty())return;
  Map<net.minecraft.class_2338,String> moved=new LinkedHashMap<>();
  original.forEach((p,id)->moved.put(p.method_10069(dx,0,dz),id));
  original.clear();original.putAll(moved);
  if(survival()&&(supply==null||original.containsKey(supply)))selectSupply(feet(),fx,fz);
 }
 static void stopMotion(){
  if(mc!=null){
   if(wasMoving)mc.field_1690.field_1894.method_23481(false);
   if(wasJumping)mc.field_1690.field_1903.method_23481(false);
   if(mining&&mc.field_1761!=null)mc.field_1761.method_2925();
  }
  wasMoving=wasJumping=mining=false;
 }
 static void halt(String why){
  stopMotion();reviewAfterRecovery=false;active=false;waitingChest=false;opened=0;ownedMenu=null;pulledSlot=-1;
  if(mc!=null&&mc.field_1724==player&&originalSlot>=0)mc.field_1724.method_31548().field_7545=originalSlot;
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
  originalSlot=mc.field_1724.method_31548().field_7545;health=mc.field_1724.method_6032();stuck=0;path.clear();
 }
 static boolean supplyId(String key){
  if(key.equals("minecraft:chest")||key.equals("minecraft:barrel"))return true;
  return (key.startsWith("quark:")||key.startsWith("woodworks:"))&&key.endsWith("_chest")&&!key.contains("trapped");
 }
 static boolean chestAt(net.minecraft.class_2338 p){
  return valid(p)&&supplyId(net.minecraft.class_7923.field_41175.method_10221(state(p).method_26204()).toString());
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
  String s=active?status+"  "+done+"/"+plan.size()+" · Del 暂停":status.isEmpty()?followLabel()+" · Del 材料确认":status;
  msg(Creative.skipMissing?s:s+"   "+missingText());
 }
 static void prompt(boolean fromChest){
  stopMotion();active=false;
  mc.method_1507(new Review(fromChest));
 }
 static void onPress(){
  if(active){halt("已暂停 · Del 继续");return;}
  if(!survival()){msg("自动施工仅限生存模式");return;}
  if(!props.isEmpty()||pending!=null){begin(false);reviewAfterRecovery=true;descending=true;return;}
  boolean aimed=mc.field_1765 instanceof net.minecraft.class_3965 hit&&hit.method_17783()==net.minecraft.class_239.class_240.field_1332&&chestAt(hit.method_17777())&&!original.containsKey(hit.method_17777());
  if(aimed)supply=((net.minecraft.class_3965)mc.field_1765).method_17777();
  if(aimed){inspectSupply(false);return;}
  if(started&&(!Creative.skipMissing&&shortage>0||scaffoldNeed>0)){
   if(usePack()){inspectSupply(true);return;}
   if(chest()){inspectSupply(false);return;}
  }
  packTrip=false;prompt(false);
 }
 static void face(net.minecraft.class_243 point){
  var eyes=mc.field_1724.method_33571();
  double dx=point.field_1352-eyes.field_1352,dz=point.field_1350-eyes.field_1350,dy=point.field_1351-eyes.field_1351;
  mc.field_1724.method_36456((float)Math.toDegrees(Math.atan2(-dx,dz)));
  mc.field_1724.method_36457((float)-Math.toDegrees(Math.atan2(dy,Math.hypot(dx,dz))));
 }
 static net.minecraft.class_3965 trace(net.minecraft.class_243 from,net.minecraft.class_2338 support,net.minecraft.class_2350 side){
  net.minecraft.class_243 point=net.minecraft.class_243.method_24953(support).method_43206(side,.499);
  if(from.method_1025(point)>Math.pow(Math.min(4.45,mc.field_1761.method_2904()),2))return null;
  var h=mc.field_1687.method_17742(new net.minecraft.class_3959(from,point,net.minecraft.class_3959.class_3960.field_17559,net.minecraft.class_3959.class_242.field_1348,mc.field_1724));
  return h.method_17783()==net.minecraft.class_239.class_240.field_1332&&support.equals(h.method_17777())&&side==h.method_17780()?h:null;
 }
 static net.minecraft.class_3965 support(net.minecraft.class_243 from,net.minecraft.class_2338 target){
  if(Materials.slabs.contains(plan.get(target))){
   return SlabPlacement.find(mc.field_1687,mc.field_1724,from,target,SlabPlacement.dry(Creative.states.get(target)),
     partial(target)?SlabPlacement.dry(halves.get(target)):null,Math.min(4.45,mc.field_1761.method_2904()),Survival::valid,Survival::floor);
  }
  for(net.minecraft.class_2350 d:net.minecraft.class_2350.values()){
   var p=target.method_10093(d);
   if(!floor(p))continue;
   var h=trace(from,p,d.method_10153());
   if(h!=null)return h;
  }
  return null;
 }
 static boolean equip(int slot){
  var p=mc.field_1724;var inv=p.method_31548();
  if(slot<0||slot>=36||p.field_7512!=p.field_7498||!p.field_7512.method_34255().method_7960())return false;
  if(++equipTries>12){halt("换栏失败 · 请检查背包");equipTries=0;return false;}
  if(slot>=9){
   mc.field_1761.method_2906(p.field_7498.field_7763,slot,inv.field_7545,net.minecraft.class_1713.field_7791,p);
   wait=4;return false;
  }
  if(inv.field_7545!=slot){inv.field_7545=slot;wait=2;return false;}
  equipTries=0;return true;
 }
 static int slot(String k){
  var inv=mc.field_1724.method_31548();
  for(int n=-1;n<36;n++){
   int i=n==-1?inv.field_7545:n;var s=inv.method_5438(i);
   if(!s.method_7985()&&key(s).equals(k))return i;
  }
  return -1;
 }
 static int tool(String k,int reserve){
  if((k.equals("dirt")||k.equals("grass_block"))){
   var inv=mc.field_1724.method_31548();
   for(int i=0;i<9;i++)if(inv.method_5438(i).method_7960())return i;
   for(int i=0;i<9;i++)if(!inv.method_5438(i).method_7963())return i;
   return -1;
  }
  for(int i=0;i<36;i++){
   var s=mc.field_1724.method_31548().method_5438(i);
   if((k.equals("cobblestone")?s.method_7909() instanceof net.minecraft.class_1810:s.method_7909() instanceof net.minecraft.class_1743)
    &&s.method_7963()&&s.method_7936()-s.method_7919()>reserve+1)return i;
  }return -1;
 }
 static boolean partial(net.minecraft.class_2338 p){
  var prior=halves.get(p);
  return prior!=null&&valid(p)&&prior==state(p)&&id(prior).equals(plan.get(p))
     &&SlabPlacement.dry(Creative.states.get(p))==net.minecraft.class_2771.field_12682;
 }
 static boolean openCell(net.minecraft.class_2338 p){return air(p)||partial(p);}
 static boolean clearSpace(net.minecraft.class_2338 p){
  // During the second click the first half already occupies part of the cell.
  if(partial(p)){
   var free=SlabPlacement.dry(halves.get(p))==net.minecraft.class_2771.field_12681?net.minecraft.class_2771.field_12679:net.minecraft.class_2771.field_12681;
   return mc.field_1687.method_18026(SlabPlacement.bounds(p,free));
  }
  return mc.field_1687.method_18026(new net.minecraft.class_238(p));
 }
 static boolean buildable(net.minecraft.class_2338 p,String k){
  return safe.contains(k)||Materials.slabs.contains(k)&&SlabPlacement.dry(Creative.states.get(p))!=null;
 }
 static int required(net.minecraft.class_2338 p){return partial(p)?1:Materials.units(original.getOrDefault(p,""));}
 static boolean sameShape(net.minecraft.class_2338 p,net.minecraft.class_2680 actual){
  return !(actual.method_26204() instanceof net.minecraft.class_2482)||SlabPlacement.sameShape(Creative.states.get(p),actual);
 }
 static void placeAt(net.minecraft.class_2338 p,String k,net.minecraft.class_3965 hit,boolean prop){
  var who=mc.field_1724;
  if(hit==null||!clearSpace(p))return;
  boolean merge=!prop&&partial(p);
  if(merge?!p.equals(hit.method_17777()):!air(p)||!p.equals(hit.method_17777().method_10093(hit.method_17780())))return;
  net.minecraft.class_2771 expected=null;
  if(!prop&&Materials.slabs.contains(k)){
   var want=SlabPlacement.dry(Creative.states.get(p));
   expected=SlabPlacement.result(p,hit);
   if(want==null||!k.equals(plan.get(p))||want!=net.minecraft.class_2771.field_12682&&expected!=want
     ||merge!=(expected==net.minecraft.class_2771.field_12682)||Creative.bag(mc).getOrDefault(k,0)<required(p))return;
  }else if(!safe.contains(k)||merge)return;
  int i=slot(k);if(i<0){halt("缺 "+label(k)+" · 白框放补给箱后 Del");return;}
  if(!equip(i))return;
  var item=who.method_6047();
  if(!key(item).equals(k)||item.method_7985())return;
  face(hit.method_17784());
  if(!BlockRules.canPlace(mc,p,hit,expected)){
   if(prop)halt("垫脚位置不满足放置条件");else failed.add(p);
   return;
  }
  before=item.method_7947();int total=Creative.bag(mc).getOrDefault(k,0);
  if(mc.field_1761.method_2896(who,net.minecraft.class_1268.field_5808,hit).method_23665()){
   who.method_6104(net.minecraft.class_1268.field_5808);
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
    if(pendingHalf!=null&&pendingHalf!=net.minecraft.class_2771.field_12682&&SlabPlacement.dry(Creative.states.get(pending))==net.minecraft.class_2771.field_12682){
     halves.put(pending,actual);available.add(pending);
    }else{halves.remove(pending);available.remove(pending);}
   }
   pending=null;attempts=0;return;
  }
  if(++attempts>16){pending=null;halt("未确认放置 · 请检查权限和材料");}
 }
 static boolean accessible(net.minecraft.class_2338 p){return valid(p)&&air(p)&&air(p.method_10084())&&floor(p.method_10074());}
 static net.minecraft.class_243 eyes(net.minecraft.class_2338 p){return net.minecraft.class_243.method_24953(p).method_1031(0,1.12,0);}
 static double dist(net.minecraft.class_2338 p){return mc.field_1724.method_19538().method_1025(net.minecraft.class_243.method_24953(p));}
 static boolean goTo(java.util.function.Predicate<net.minecraft.class_2338> goal){
  // The first course can serve as a step. A second climb onto an unfinished wall can
  // strand the player when the eaves close, beyond the one-block safe descent.
  var result=Route.find(cell(feet()),c->air(pos(c)),c->{
   net.minecraft.class_2338 p=pos(c);
   return floor(p)&&!(plan.containsKey(p)&&plan.containsKey(p.method_10074())&&plan.containsKey(p.method_10084()));
  },c->goal.test(pos(c)),MAX_RANGE);
  if(result==null)return false;
  if(result.isEmpty())path.add(cell(feet()));else path.addAll(result);
  stuck=0;return true;
 }
 static boolean centered(net.minecraft.class_2338 p){
  var who=mc.field_1724;return Math.hypot(who.method_23317()-x(p)-.5,who.method_23321()-z(p)-.5)<.225;
 }
 static void walk(){
  var p=mc.field_1724;var next=pos(path.get(0));
  if(!accessible(next)||dist(next)>10||++stuck>42){halt("路线被挡 · 移到空地后 Del");return;}
  if(centered(next)&&feet().equals(next)&&p.method_24828()){
   stopMotion();path.remove(0);stuck=0;wait=2;return;
  }
  if(!p.method_24828()&&centered(next)){stopMotion();return;}
  face(net.minecraft.class_243.method_24953(next).method_1031(0,1.1,0));p.method_5728(false);
  mc.field_1690.field_1894.method_23481(true);wasMoving=true;
  wasJumping=y(next)>y(feet())&&p.method_24828();mc.field_1690.field_1903.method_23481(wasJumping);
  status=fetch?"前往补给箱":"自动走位";
 }
 static boolean near(net.minecraft.class_2338 a,net.minecraft.class_2338 b){
  return Math.abs(x(a)-x(b))<=5&&Math.abs(z(a)-z(b))<=5&&Math.abs(y(a)-y(b))<=5;
 }
 static boolean room(net.minecraft.class_2338 a,net.minecraft.class_2338 dest){return !dest.equals(a)&&!dest.equals(a.method_10084());}
 static boolean underRoof(net.minecraft.class_2338 a){
  for(int n=2;n<=5;n++){
   String k=plan.get(a.method_10086(n));
   if(k!=null&&Materials.slabs.contains(k))return true;
  }
  return false;
 }
 static boolean outside(net.minecraft.class_2338 a){
  for(int n=-1;n<=5;n++)if(plan.containsKey(a.method_10069(0,n,0)))return false;
  return true;
 }
 static boolean hasSupport(net.minecraft.class_2338 q){
  if(Materials.slabs.contains(plan.get(q)))return partial(q)||SlabPlacement.connected(mc.field_1687,q,
    SlabPlacement.dry(Creative.states.get(q)),Survival::valid,Survival::floor);
  for(net.minecraft.class_2350 d:net.minecraft.class_2350.values())if(floor(q.method_10093(d)))return true;
  return false;
 }
 static net.minecraft.class_2338 jumpGoal,jumpBase;
 static boolean includeTrim,checkedExit;
 static int jumpTicks;
 static final Set<net.minecraft.class_2338> missedJump=new HashSet<>();
 static boolean clearJump(net.minecraft.class_2338 a,net.minecraft.class_2338 q){
  return (x(a)!=x(q)||z(a)!=z(q))&&air(a.method_10086(2))&&air(a.method_10086(3));
 }
 static boolean jumpReach(net.minecraft.class_243 eye,net.minecraft.class_2338 a,net.minecraft.class_2338 q){
  return y(q)>=y(a)+1&&near(a,q)&&!missedJump.contains(q)&&clearJump(a,q)
    &&support(eye.method_1031(0,1.15,0),q)!=null;
 }
 static void tryAir(){
  var p=mc.field_1724;var goal=jumpGoal;
  stopMotion();
  if(++jumpTicks>18||!openCell(goal)||!floor(jumpBase.method_10074())||!clearJump(jumpBase,goal)||!centeredEnough(jumpBase)){
   missedJump.add(goal);jumpGoal=null;return;
  }
  if(p.method_24828()){
   if(jumpTicks>3){missedJump.add(goal);jumpGoal=null;return;}
   mc.field_1690.field_1903.method_23481(true);wasJumping=true;return;
  }
  var hit=support(p.method_33571(),goal);
  if(hit==null||!clearSpace(goal))return;
  String k=plan.get(goal);
  if(k==null||!key(p.method_6047()).equals(k)){jumpGoal=null;return;}
  jumpGoal=null;placeAt(goal,k,hit,false);
  if(pending==null)missedJump.add(goal);
 }
 static boolean centeredEnough(net.minecraft.class_2338 b){
  var p=mc.field_1724;
  return Math.abs(p.method_23317()-x(b)-.5)<.51&&Math.abs(p.method_23321()-z(b)-.5)<.51;
 }
 static boolean useStep(net.minecraft.class_2338 at,net.minecraft.class_2338 low,Map<String,Integer> bag){
  if(!props.isEmpty()||Materials.slabs.contains(plan.get(low))||underRoof(low)||y(low)!=y(at)+1||!floor(low.method_10074())||!plan.containsKey(low.method_10074())
     ||!available.contains(low.method_10084())||!accessible(low)||!air(low.method_10086(2)))return false;
  // Keep the last low step open while a taller neighbouring column needs its height.
  for(net.minecraft.class_2338 q:available){
   if(y(q)!=y(low)+1||!near(low,q)||!room(low,q)||!air(q)||failed.contains(q)
      ||!available.contains(q.method_10084())||!floor(q.method_10074())||!safe.contains(plan.get(q))
      ||bag.getOrDefault(plan.get(q),0)<1||support(eyes(low),q)==null)continue;
   return goTo(a->a.equals(low));
  }
  return false;
 }
 // Number of additional blocks needed above this exact footprint. No movement or mining here.
 static int extraRise(net.minecraft.class_2338 a,net.minecraft.class_2338 dest,int max){
  if(max<=0||y(dest)<=y(a)||Math.abs(x(a)-x(dest))>3||Math.abs(z(a)-z(dest))>3)return -1;
  int end=Math.min(max,y(dest)-y(a));
  for(int i=1;i<=end;i++){
   var step=a.method_10069(0,i-1,0);
   if(original.containsKey(step)||step.equals(supply)||!air(step)||!air(step.method_10084())||!air(step.method_10086(2))||!air(step.method_10086(3)))return -1;
   var above=step.method_10084();
   if(!room(above,dest)||y(dest)-y(above)>5)continue;
   if(support(eyes(above),dest)!=null||jumpReach(eyes(above),above,dest))return i;
  }
  return -1;
 }
 static boolean extend(net.minecraft.class_2338 at,Map<String,Integer> bag){
  if(stand==null||!at.equals(stand.method_10069(0,props.size(),0))||!centered(at)
     ||state(at.method_10074())!=props.get(at.method_10074()))return false;
  int cap=Math.min(24-props.size(),bag.getOrDefault(propId,0)-left.getOrDefault(propId,0));
  if(cap<=0)return false;
  net.minecraft.class_2338 next=null;int cost=cap+1;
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
 static boolean chooseTower(net.minecraft.class_2338 dest){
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
  var p=mc.field_1724;status="临时垫脚 · "+props.size();
  var next=stand.method_10069(0,props.size(),0);
  if(!centered(next)||!floor(next.method_10074())||!air(next)||!air(next.method_10084())||!air(next.method_10086(2))||props.size()>24){
   halt("垫脚位置变化 · Del 回收");return;}
  if(!p.method_24828()&&!wasJumping&&p.method_23318()<y(next)+.05){if(++stuck>45)halt("等待落地超时");return;}
  var hit=support(p.method_33571(),climbGoal);
  if(p.method_24828()&&(hit!=null||jumpReach(p.method_33571(),next,climbGoal))){climbGoal=null;stuck=0;return;}
  if(!openCell(climbGoal)||slot(plan.get(climbGoal))<0){climbGoal=null;stopMotion();return;}
  int need=extraRise(next,climbGoal,24-props.size());
  if(need<1){stopMotion();if(!props.isEmpty())descending=true;else failed.add(climbGoal);climbGoal=null;return;}
  if(props.isEmpty()&&p.method_24828()){scaffoldNeed=need;propId=pickProp(need);if(propId!=null)scaffoldNeed=0;}
  if(propId==null||tool(propId,props.size()+need)<0||slot(propId)<0){
   halt("需额外垫脚 ×"+need+" · 泥土和草方块免工具，石需镐木需斧 · Del");return;}
  if(Creative.bag(mc).getOrDefault(propId,0)<=left.getOrDefault(propId,0)){halt("额外垫脚材料不足 · Del 回收");return;}
  if(!equip(slot(propId)))return;
  if(++stuck>55){halt("无法垫高 · Del 回收");return;}
  if(p.method_24828()){
   face(net.minecraft.class_243.method_24953(next.method_10074()));mc.field_1690.field_1903.method_23481(true);wasJumping=true;return;
  }
  stopMotion();
  if(p.method_23318()>y(next)+1.01){
   placeAt(next,propId,trace(p.method_33571(),next.method_10074(),net.minecraft.class_2350.field_11036),true);stuck=0;
  }
 }
 static void descend(){
  var p=mc.field_1724;status="回收临时垫脚 · "+props.size();
  if(props.isEmpty()){descending=false;climbGoal=null;stand=null;return;}
  var top=props.keySet().stream().max(Comparator.comparingInt(Survival::y)).orElseThrow();
  if(!valid(top)||!floor(top.method_10074())||!centered(top)||!air(top.method_10084())){
   halt("无法安全回收 · 保留垫脚");return;
  }
  if(breaking!=null&&air(top)){
   stopMotion();props.remove(top);breaking=null;breakTicks=0;wait=8;return;}
  if(!p.method_24828()){if(++breakTicks>120)halt("请站稳后再回收");return;}
  if(!feet().equals(top.method_10084())||props.get(top)!=state(top)||state(top).method_31709()){
   halt("垫脚已变化 · 拒绝拆除");return;}
  int slot=tool(id(state(top)),props.size());
  if(slot<0){halt("缺少回收工具或耐久不足");return;}
  if(!equip(slot))return;
  var hit=trace(p.method_33571(),top,net.minecraft.class_2350.field_11036);
  if(hit==null||++breakTicks>120){halt("回收受阻 · 保留垫脚");return;}
  face(hit.method_17784());mining=true;breaking=top;
  if(!mc.field_1761.method_2923())mc.field_1761.method_2910(top,net.minecraft.class_2350.field_11036);
  else mc.field_1761.method_2902(top,net.minecraft.class_2350.field_11036);
  p.method_6104(net.minecraft.class_1268.field_5808);
 }
 static void work(){
  var p=mc.field_1724;
  if(jumpGoal!=null){tryAir();return;}
  if(descending){descend();return;}
  if(climbGoal!=null){climb();return;}
  if(!p.method_24828()){if(++stuck>60)halt("请在地面继续");return;}
  var eyes=p.method_33571();var bag=Creative.bag(mc);net.minecraft.class_2338 best=null,hop=null;net.minecraft.class_3965 hit=null;
  int manualLeft=0;boolean missing=false,special=false,unseen=false,occupied=false;
  // Preserve walking space at the doorway and lines of sight to the roof core.
  // Retry all shapes if no supported full block can be reached.
  boolean frameFirst=props.isEmpty()&&!includeTrim;
  if(frameFirst){
   frameFirst=false;
   for(net.minecraft.class_2338 q:available){
    String k=plan.get(q);
    if(k!=null&&safe.contains(k)&&bag.getOrDefault(k,0)>0&&!failed.contains(q)&&air(q)&&hasSupport(q)){
     frameFirst=true;break;
    }
   }
  }
  List<net.minecraft.class_2338> todo=new ArrayList<>();
  var at=feet();
  if(!frameFirst&&!checkedExit&&props.isEmpty()&&!includeTrim&&!outside(at)){
   checkedExit=true;
   // Leave the doorway before placing a half-height threshold that may close the route.
   if(available.stream().anyMatch(q->Materials.slabs.contains(plan.get(q))&&air(q)&&bag.getOrDefault(plan.get(q),0)>0)
      &&goTo(a->outside(a)))return;
  }
  for(net.minecraft.class_2338 q:available){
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
   halt(missing&&Creative.skipMissing?"已跳过缺料位置"+(special?" · 另有 "+manualLeft+" 格需手放":" · 本轮结束"):missing?"可建部分已完成 · 补料后 Del":special?"剩余 "+manualLeft+" 格需手放 · 含水台阶或特殊方块":unseen?"有未加载位置 · 请靠近":occupied||!failed.isEmpty()?"放置受阻 · Del 重试":blocked>0?"已建可用位置 · 冲突 "+blocked:"本轮完成");
   return;
  }
  todo.removeIf(q->!hasSupport(q));
  if(todo.isEmpty()){if(deferred){includeTrim=true;return;}halt("没有支撑面 · 请先补一个连接方块");return;}
  todo.sort(Comparator.comparingDouble(Survival::dist));
  var choices=todo.subList(0,Math.min(32,todo.size()));
  java.util.function.Predicate<net.minecraft.class_2338> approach=a->{
   if(a.equals(feet())&&centered(a))return false;
   for(var q:choices)if(near(a,q)&&room(a,q)&&(support(eyes(a),q)!=null||jumpReach(eyes(a),a,q)))return true;
   return false;
  };
  // Prefer an exterior working position before walking under a low roof.
  if(goTo(a->!underRoof(a)&&!plan.containsKey(a.method_10074())&&approach.test(a))||goTo(approach))return;
  scaffoldNeed=0;towerCapacity=0;
  for(String k:candidates()){
   int spare=Math.min(24,bag.getOrDefault(k,0)-left.getOrDefault(k,0));
   while(spare>towerCapacity&&tool(k,spare)<0)spare--;
   towerCapacity=Math.max(towerCapacity,spare);
  }
  int tried=0;
  for(var q:choices)if(y(q)>y(feet())+1&&tried++<3&&chooseTower(q))return;
  if(deferred){includeTrim=true;return;}
  if(scaffoldNeed>0&&usePack()&&!searchedProps&&props.isEmpty()&&mc.field_1724.method_24828()){halt("");searchedProps=true;inspectSupply(true);return;}
  if(scaffoldNeed>0){halt("下一处垫脚需 "+scaffoldNeed+" 块 · 检查工具或 Del 补给");return;}
  halt(missing?"可达部分已建 · 补料或补支撑后 Del":"无可达支撑面 · 靠近或补支撑后 Del");
 }
 static void supplyTick(){
  var p=mc.field_1724;
  if(packTrip&&!waitingChest){
   if(!usePack()||mc.field_1755!=null||!Pack.open()){halt("精妙背包无法打开 · 请检查装备或改用补给箱");return;}
   waitingChest=true;opened=0;ownedMenu=null;return;
  }
  if(!packTrip&&!chest()){halt("白框内需要普通箱、木制箱或木桶");return;}
  if(waitingChest){
   if(++opened>100){halt(packTrip?"背包无响应 · 检查背饰或 Ins 关闭背包补给":"补给箱无响应 · Del 重试");return;}
   if(mc.field_1755==null&&ownedMenu==null&&opened<40)return;
   var m=p.field_7512;
   int slots=Pack.slots(m,mc.field_1755,packTrip);
   if(slots<=0||!packTrip&&dist(supply)>30||!m.method_34255().method_7960()||ownedMenu!=null&&ownedMenu!=m){
    if(packTrip&&mc.field_1755==null){halt("未打开背包 · 检查背饰");packTrip=false;prompt(false);return;}
    halt(packTrip?"未识别精妙背包 · 检查背饰或关闭背包补给":"补给操作停止");return;}
   ownedMenu=m;
   if(opened<9)return;
   if(pulledSlot>=0){
    if(pulledSlot>=slots){halt("储物格已变化");return;}
    var item=m.method_7611(pulledSlot).method_7677();
    if(!item.method_7960()&&key(item).equals(pulledId)&&item.method_7947()>=pulledCount)return;
    int got=pulledCount-(key(item).equals(pulledId)?item.method_7947():0);
    pull.merge(pulledId,-got,Integer::sum);pulledSlot=-1;opened=9;
   }
   if(!pull.isEmpty()){
    for(int i=0;i<slots;i++){
     if(!Pack.readable(m,i,packTrip))continue;
     var item=m.method_7611(i).method_7677();String k=key(item);
     if(!Materials.supply(k)||item.method_7985()||pull.getOrDefault(k,0)<=0)continue;
     boolean space=false;
     for(int j=0;j<36;j++){
      var existing=p.method_31548().method_5438(j);
      if(existing.method_7960()||net.minecraft.class_1799.method_31577(existing,item)&&existing.method_7947()<existing.method_7914()){space=true;break;}
     }
     if(!space)continue;
     pulledSlot=i;pulledCount=item.method_7947();pulledId=k;
     mc.field_1761.method_2906(m.field_7763,i,0,net.minecraft.class_1713.field_7794,p);wait=5;return;
    }
    boolean incomplete=pull.values().stream().anyMatch(n->n>0);
    p.method_7346();pull.clear();fetch=waitingChest=false;ownedMenu=null;wait=6;
    if(incomplete){halt("未取足 · 检查物品栏空位和补给库存后 Del");return;}
    status="补给结束 · 继续施工";return;
   }
   chestStock.clear();
   for(int i=0;i<slots;i++){
     if(!Pack.readable(m,i,packTrip))continue;
    var item=m.method_7611(i).method_7677();String k=key(item);
    if(Materials.supply(k)&&!item.method_7985())chestStock.merge(k,item.method_7947(),Integer::sum);
   }
   p.method_7346();halt("");prompt(true);return;
  }
  if(!path.isEmpty()){walk();return;}
  if(!p.method_24828()){if(++stuck>50)halt("请站稳后补给");return;}
  var target=net.minecraft.class_243.method_24953(supply);
  var h=mc.field_1687.method_17742(new net.minecraft.class_3959(p.method_33571(),target,net.minecraft.class_3959.class_3960.field_17559,net.minecraft.class_3959.class_242.field_1348,p));
  if(p.method_33571().method_1025(target)>16||h.method_17783()!=net.minecraft.class_239.class_240.field_1332||!supply.equals(h.method_17777())){
   if(!goTo(a->{
    if(a.equals(feet())||eyes(a).method_1025(target)>14)return false;
    var ray=mc.field_1687.method_17742(new net.minecraft.class_3959(eyes(a),target,net.minecraft.class_3959.class_3960.field_17559,net.minecraft.class_3959.class_242.field_1348,p));
    return ray.method_17783()==net.minecraft.class_239.class_240.field_1332&&supply.equals(ray.method_17777());
   }))halt("补给箱不可达 · 请靠近后 Del");
   return;
  }
  if(p.method_5715()||!id(state(supply)).equals("barrel")&&!air(supply.method_10084())){halt("请松开潜行，保持箱盖上方畅通");return;}
  face(target);waitingChest=true;opened=0;ownedMenu=null;
  mc.field_1761.method_2896(p,net.minecraft.class_1268.field_5808,h);
 }
 static void run(net.minecraft.class_310 game,boolean press,boolean ready){
  mc=game;
  if(lost){if(active)halt("垫脚已变化 · 已锁定拆除，请手动检查后 End");if(ready)msg("垫脚发生变化 · 请手动检查后 End");return;} if(!survival()){if(active)halt("已停止");return;}
  if(press&&ready&&!plan.isEmpty()){onPress();return;}
  if(!active){if(ready&&!plan.isEmpty())report();return;}
  var p=mc.field_1724;
  if(!mc.method_1569()||(!ready&&!waitingChest)||!p.method_5805()||p.method_6032()<health||p.method_5765()||p.method_5816()||p.method_5771()||p.method_5809()||p.method_6115()||mc.field_1690.field_1886.method_1434()||mc.field_1690.field_1904.method_1434()){
   halt("施工暂停 · 检查周围后 Del");return;
  }
  if(!waitingChest&&(p.field_7512!=p.field_7498||!p.field_7512.method_34255().method_7960())){halt("背包操作中 · 已暂停");return;}
  if(++clock>20*60*20){halt("施工超时 · Del 继续");return;}
  if(!waitingChest)report();
  health=Math.max(health,p.method_6032());
  if(!props.isEmpty()){
   for(var e:props.entrySet())if(!valid(e.getKey())||(state(e.getKey())!=e.getValue()&&!(e.getKey().equals(breaking)&&air(e.getKey())))){
    lost=true;halt("垫脚变化 · 停止回收");return;
   }
  }
  if(wait>0){wait--;return;}
  if(pending!=null){verify();return;}
  if(reviewAfterRecovery&&props.isEmpty()&&pending==null&&p.method_24828()){
   halt("");packTrip=false;prompt(false);return;
  }
  if(reviewAfterRecovery&&props.isEmpty())return;
  if(fetch){supplyTick();return;}
  if(!Creative.skipMissing&&props.isEmpty()&&!descending&&jumpGoal==null&&climbGoal==null&&(checkStock||shortage>0)){
   try{update(mc);}catch(Exception ex){halt("库存核对失败 · Del 重试");return;}
   checkStock=false;
   if(shortage>0){
    halt(supply==null?"缺料 · 背包补齐后 Del":chest()?"缺料 · 白框箱补齐后 Del":"缺料 · 白框放普通箱并补料后 Del");return;
   }
  }
  if(!path.isEmpty()){walk();return;}
  work();
 }
 static final Map<String,String> overrides=new HashMap<>();
 static final Map<String,String> smartOverrides=new HashMap<>();
 static final class Review extends net.minecraft.class_437 {
  final boolean fromChest;
  final List<net.minecraft.class_2338> places=new ArrayList<>();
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
   super(net.minecraft.class_2561.method_43470("施工确认"));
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
   if(recipe.total==0||unknown>0){halt("无可施工位置或区块未加载");method_25419();return;}
   if(!bag.equals(Creative.bag(mc))){halt("背包有变化 · Del 重新确认");method_25419();return;}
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
   method_25419();begin(!pull.isEmpty());wait=6;
  }
  int width(){return Math.min(field_22789-12,470);}
  int height(){return Math.min(field_22790-10,340);}
  int rows(){return Math.max(1,(height()-135)/20);}
  void line(net.minecraft.class_332 g,String s,int x,int y,int w,int col){g.method_51433(field_22793,field_22793.method_27523(s,w),x,y,col,false);}
  boolean btn(net.minecraft.class_332 g,int x,int y,int w,String t,boolean sel,double mx,double my){
   boolean hot=mx>=x&&mx<x+w&&my>=y&&my<y+19;
   if(g!=null){
    g.method_25294(x,y,x+w,y+19,sel?Creative.mint:hot?0xff446580:0xff283e56);
    line(g,t,x+Math.max(3,(w-field_22793.method_1727(t))/2),y+5,w-4,sel?0xff10242b:Creative.white);
   }
   return hot;
  }
  void propMenu(net.minecraft.class_332 g,double mx,double my,int x,int y,int w,int h){
   int cell=(w-22)/2,step=Math.min(32,(h-81)/(pillarBlocks.size()/2+1));
   if(g!=null){
    g.method_25294(x,y,x+w,y+h,0xff101c2b);
    line(g,"选择垫脚材料  /  "+propName(),x+10,y+9,w-20,Creative.mint);
    line(g,"可用数量已扣除建筑预留 · "+(scaffoldNeed>0?"本次需要 "+scaffoldNeed+" 块":"按需垫高"),x+10,y+25,w-20,Creative.sub);
   }
   String hint="选中即生效 · 返回施工页确认后才会取料";
   for(int i=0;i<=pillarBlocks.size();i++){
    int a=x+9+(i%2)*(cell+4),b=y+41+i/2*step;
    boolean hot=mx>=a&&mx<a+cell&&my>=b&&my<b+step-2;
    if(g==null){if(hot){chooseProp(i);return;}continue;}
    boolean chosen=i==Creative.propChoice;
    g.method_25294(a,b,a+cell,b+step-2,chosen?0xff195049:hot?0xff36566c:0xff23364b);
    int cy=b+step/2-5;
    if(i==0){line(g,"智能选择 · 泥土优先",a+6,cy,cell-10,Creative.mint);continue;}
    String k=pillarBlocks.get(i-1);
    int n=spare(k),need=Math.max(1,scaffoldNeed);
    boolean ok=tool(k,need)>=0;
    String req=(k.equals("dirt")||k.equals("grass_block"))?"徒手":k.equals("cobblestone")?"镐":"斧";
    if(k.equals("grass_block")&&ok)req="掉泥土";String stat="余"+n+" "+(ok?req:(k.equals("dirt")||k.equals("grass_block"))?"需空栏":"缺"+req);
    int sw=field_22793.method_1727(stat);
    MaterialView.icon(g,k,a+2,cy-4);
    line(g,label(k),a+21,cy,cell-sw-28,Creative.white);
    line(g,stat,a+cell-sw-4,cy,sw+1,ok&&n>=need?Creative.mint:0xffffb480);
    if(hot)hint=label(k)+" · 库存 "+stock.getOrDefault(k,0)+" · 预留 "+recipe.need.getOrDefault(k,0)+" · 可用 "+n+(ok?"":" · 检查工具或耐久");
   }
   if(g!=null)line(g,hint,x+10,y+h-37,w-20,Creative.sub);
   if(btn(g,x+9,y+h-25,70,"返回",false,mx,my)&&g==null)pickingProp=false;
  }
  void draw(net.minecraft.class_332 g,double mx,double my){
   int w=width(),h=height(),x=(field_22789-w)/2,y=(field_22790-h)/2,b=y+h,tw=(w-24)/3;
   if(pickingProp){propMenu(g,mx,my,x,y,w,h);return;}
   if(g!=null){
    g.method_25294(x,y,x+w,b,0xff101c2b);
    line(g,(fromPack?"精妙背包 · 换料":fromChest?"补给箱 · 换料":"生存施工确认")+"  /  "+baseName,x+10,y+9,w-155,Creative.mint);
    line(g,"待建 "+recipe.total+"  省略 "+recipe.skipped+"  冲突 "+skips,x+10,y+26,154,Creative.white);
    line(g,recipe.shortageText(Survival::label,w<400?1:2),x+165,y+26,w-175,recipe.shortage>0?MaterialView.red:MaterialView.green);
    MaterialView.render(g,field_22793,table,recipe,selected,x+9,y+80,w-18,rows(),scroll,mx,my,false,fromChest);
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
   if(btn(g,x+9,b-26,57,table.pick==null?"取消":"返回",false,mx,my)&&g==null){if(table.pick!=null)table.pick=null;else method_25419();return;}
   if(table.pick!=null)return;
   int unit=(w-24)/4;
   if(chest()&&btn(g,x+9+unit,b-26,unit-3,fromChest&&!fromPack?"重读箱子":"补给箱",false,mx,my)&&g==null){
    method_25419();inspectSupply(false);return;}
   if(usePack()&&btn(g,x+9+unit*2,b-26,unit-3,fromPack?"重读背包":"精妙背包",false,mx,my)&&g==null){
    method_25419();inspectSupply(true);return;}
   if(btn(g,x+9+unit*3,b-26,unit,fromChest?"取料并继续":"确认开工",recipe.total>0&&unknown==0,mx,my)&&g==null)commit();
  }
  @Override public boolean method_25401(double x,double y,double d){if(pickingProp)return true;if(table.pick!=null){table.move(-(int)Math.signum(d),rows());return true;}scroll=Math.max(0,Math.min(table.size()-rows(),scroll-(int)Math.signum(d)));return true;}
  @Override public boolean method_25402(double x,double y,int button){if(button==0)draw(null,x,y);return true;}
  @Override public void method_25394(net.minecraft.class_332 g,int mx,int my,float dt){method_25420(g);draw(g,mx,my);}
 }
}

