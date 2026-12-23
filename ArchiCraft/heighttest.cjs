const fs=require('fs'),src=fs.readFileSync('Survival.java','utf8'),take=(a,b)=>src.slice(src.indexOf(a),src.indexOf(b,src.indexOf(a)))
fs.writeFileSync('checks/Heights.java',`package archicraft;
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
`+take(' static boolean near',' static boolean hasSupport')+take(' static BlockPos jumpGoal',' static List<String> candidates')+take(' static void climb()',' static void descend()')+take(' static void work()',' static void supplyTick()').replaceAll('Survival::','Heights::')+`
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
}`)

