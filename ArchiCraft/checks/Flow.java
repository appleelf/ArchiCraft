package archicraft;
import java.util.*;
class Flow {
 static Map<BlockPos,BlockState> halves=new HashMap<>();static boolean partial(BlockPos p){return halves.containsKey(p);}static boolean sameShape(BlockPos p,BlockState b){return true;} static boolean packTrip;static int scaffoldNeed;
 static final List<String> pillarBlocks=List.of("dirt","cobblestone","oak_planks","grass_block");
 static boolean usePack(){return true;}
 static class Pack{
  static boolean open(){return true;}
  static int slots(ChestMenu m,Object screen,boolean pack){return pack?9:m.m_39265_()*9;}
  static boolean readable(ChestMenu m,int i,boolean pack){return !pack||i!=4;}
 }

 static final Set<String> safe=Materials.allowed;
 static class Survival extends Flow{}
 static class BlockState{String id;BlockState(String k){id=k;}boolean m_60795_(){return id.isEmpty();}boolean m_155947_(){return false;}}
 record BlockPos(int n){ BlockPos m_7495_(){return new BlockPos(n-1);}BlockPos m_7494_(){return new BlockPos(n+1);} }
 static int y(BlockPos p){return p.n();}
 static String label(String k){return k;}
 static class Component{static String m_237113_(String s){return s;}}
 static class Screen{Screen(String s){}void m_7379_(){}}
 static class Creative{static int propChoice;static Map<String,Integer> bag(Object mc){return Map.copyOf(inventory);}}
 static class Item{String k;int n;Item(String k,int n){this.k=k;this.n=n;}boolean m_41619_(){return n==0;}int m_41613_(){return n;}boolean m_41782_(){return false;}int m_41741_(){return 64;}Item m_7993_(){return this;}}
 static class ItemStack{static boolean m_150942_(Item a,Item b){return a.k.equals(b.k);}}
 static int chestRows=6; static class ChestMenu{
 int f_38840_=2;int m_39265_(){return chestRows;}Item m_142621_(){return empty;}
 Item m_38853_(int i){return items.getOrDefault(i,empty);}
 }
 static class ContainerScreen{ChestMenu m_6262_(){return menu;}}
 static class ClickType{static int QUICK_MOVE=1;}
 static class Direction{static int UP=1;}
 static class InteractionHand{static int MAIN_HAND=1;}
 static class Hit{int m_82450_(){return 0;}}
 static class Sim{
  Sim f_91074_=this,f_91072_=this;
  Object f_91080_=new ContainerScreen();ChestMenu f_36096_=menu;
  Sim m_150109_(){return this;}Item m_8020_(int i){return full?new Item("potato",64):empty;}
  void m_171799_(int container,int slot,int action,int kind,Sim player){assert container==2&&kind==1;Item item=items.remove(slot);inventory.merge(item.k,item.n,Integer::sum);}
  void m_6915_(){waitingChest=false;}boolean m_20096_(){return true;}
  int m_146892_(){return 0;}boolean m_105296_(){return false;}void m_6674_(int hand){}
  void m_105269_(BlockPos p,int side){broken++;world.remove(p);}
  void m_105283_(BlockPos p,int side){throw new AssertionError();}
 }
 static Map<Integer,Item> items=new HashMap<>();static Item empty=new Item("",0);
 static ChestMenu menu=new ChestMenu(),ownedMenu;
 static Sim mc=new Sim();
 static boolean full,waitingChest,fetch,started,active,lost,descending,mining;
 static int pulledSlot=-1,pulledCount,opened=9,wait,breakTicks,broken,mode;
 static Map<String,String> smartOverrides=new HashMap<>(); static Map<String,String> overrides=new HashMap<>(); static String pulledId,status,baseName="Gate",replacement="",name="";
 static BlockPos supply=new BlockPos(-8),breaking,climbGoal,stand;
 static Map<String,Integer> inventory=new HashMap<>(),chestStock=new TreeMap<>(),pull=new HashMap<>();
 static Map<BlockPos,String> plan=new LinkedHashMap<>(),original=new LinkedHashMap<>();
 static Map<BlockPos,BlockState> props=new HashMap<>(),world=new HashMap<>();
 static BlockState airState=new BlockState("");
 static BlockState state(BlockPos q){return world.getOrDefault(q,airState);}
 static boolean valid(BlockPos q){return true;}static boolean air(BlockPos q){return state(q).m_60795_();}
 static boolean floor(BlockPos q){return !air(q);}static boolean centered(BlockPos q){return true;}
 static String id(BlockState s){return s.id;}static String key(Item i){return i.k;}
 static boolean chest(){return true;}static double dist(BlockPos p){return 4;}
 static void halt(String s){status=s;active=false;ownedMenu=null;}
 static void begin(boolean trip){active=true;fetch=trip;}
 static Review screen;static void prompt(boolean b){screen=new Review(b);}
 static void face(int h){}static Hit trace(int e,BlockPos b,int side){return new Hit();}
 static void stopMotion(){}static int toolSlot=1;static int tool(String k,int n){return toolSlot;}
 static boolean equip(int n){return true;}static BlockPos feet(){return new BlockPos(2);}
 static List<String> candidates(){
  return Creative.propChoice==0?pillarBlocks:List.of(pillarBlocks.get(Creative.propChoice-1));
 }
 static String scaffold(Map<String,Integer> bag,Map<String,Integer> reserved,int height){
  for(String k:candidates())if(bag.getOrDefault(k,0)-reserved.getOrDefault(k,0)>=height&&tool(k,height)>=0)return k;
  return null;
 }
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
 public static void changed(BlockPos p,BlockState after){
  if(!Survival.halves.isEmpty()&&Survival.halves.get(p)!=after)Survival.halves.remove(p);
  if(!Survival.props.isEmpty()&&Survival.props.containsKey(p)){
   if(p.equals(Survival.breaking)&&after.m_60795_())return;
   if(after!=Survival.props.get(p))Survival.lost=true;
  }
 }

 public static void main(String[] args){
  String o="oak_planks",c="cobblestone",s="stone";
  for(int i=0;i<11;i++){BlockPos p=new BlockPos(i);plan.put(p,o);original.put(p,o);}
  world.put(new BlockPos(0),new BlockState(o));world.put(new BlockPos(1),new BlockState("dirt"));
  inventory.put(c,3);Review r=new Review(false);assert r.skips==1&&r.fulfilled==1&&r.selected==1&&r.recipe.shortage==6;
  r.commit();assert !fetch&&active&&plan.get(new BlockPos(0)).equals(o);
  for(int i=2;i<5;i++)world.put(new BlockPos(i),new BlockState(c));inventory.clear();
  items.put(45,new Item(s,9));items.put(1,new Item("diamond",3));
  waitingChest=true;supplyTick();assert screen.fromChest&&screen.inputs.size()==6&&chestStock.equals(Map.of(s,9));
  screen.selected=2;screen.manual.put(o,s);screen.refresh();screen.commit();
  assert fetch&&pull.equals(Map.of(s,6))&&plan.get(new BlockPos(4)).equals(c)&&plan.get(new BlockPos(6)).equals(s);
  waitingChest=true;supplyTick();supplyTick();assert inventory.get(s)==9&&items.get(1).n==3&&!fetch;
  items.put(0,new Item(s,32));waitingChest=full=true;pull.put(s,1);supplyTick();assert items.get(0).n==32;
  BlockPos top=new BlockPos(1);props.put(top,state(top));active=true;toolSlot=-1;descend();assert !active&&broken==0;
  toolSlot=1;world.put(top,new BlockState("stone"));descend();assert broken==0;
  changed(top,state(top));assert lost;lost=false;
  world.put(top,props.get(top));world.remove(new BlockPos(0));descend();assert broken==0;
  world.put(new BlockPos(0),new BlockState(o));world.remove(new BlockPos(2));props.put(top,new BlockState(c));world.put(top,props.get(top));descend();descend();assert broken==1&&props.isEmpty();
  chestRows=3;full=false;opened=9;waitingChest=true;pulledSlot=-1;pull.clear();items.clear();inventory.clear();overrides.clear();mode=1;
  for(int i=0;i<8;i++)world.put(new BlockPos(i),new BlockState(s));
  for(int i=8;i<11;i++){original.put(new BlockPos(i),"stone_bricks");plan.put(new BlockPos(i),c);}
  inventory.put("oak_slab",64);items.put(0,new Item(o,51));items.put(27,new Item(s,4));
  supplyTick();assert screen.fromChest&&screen.inputs.size()==3&&chestStock.equals(Map.of(o,51));
  assert screen.recipe.need.equals(Map.of(o,3))&&screen.recipe.shortage==0;
  screen.table.click(0,screen.pins,screen.recipe);screen.table.click(screen.table.options.indexOf(o),screen.pins,screen.recipe);screen.refresh();screen.commit();
  assert pull.equals(Map.of(o,3))&&plan.get(new BlockPos(6)).equals(s)&&plan.get(new BlockPos(9)).equals(o);
  waitingChest=true;supplyTick();supplyTick();assert inventory.get(o)==51;
  System.out.println("Single chest 51 oak -> 3 remaining bricks, existing intact OK");
  inventory.clear();items.clear();pull.clear();packTrip=true;opened=9;waitingChest=true;mode=1;scaffoldNeed=2;
  items.put(0,new Item(o,3));items.put(1,new Item("dirt",2));items.put(4,new Item(c,8));items.put(10,new Item(s,9));
  supplyTick();assert screen.fromPack&&chestStock.equals(Map.of(o,3,"dirt",2));
  screen.chooseProp(3);assert screen.extra==null&&screen.spare(o)==0&&screen.spare("dirt")==2;
  screen.chooseProp(1);assert screen.extra.equals("dirt")&&Creative.propChoice==1;
  screen.chooseProp(0);assert Creative.propChoice==0;
  assert screen.extraCount==2&&screen.extra.equals("dirt")&&pull.isEmpty();
  screen.commit();assert pull.equals(Map.of(o,3,"dirt",2));
  waitingChest=true;for(int step=0;step<4&&fetch;step++)supplyTick();
  assert inventory.equals(Map.of(o,3,"dirt",2))&&items.size()==2;
  inventory.clear();items.clear();pull.clear();packTrip=true;opened=9;waitingChest=true;mode=1;scaffoldNeed=2;
  items.put(0,new Item(o,3));items.put(1,new Item("grass_block",2));items.put(4,new Item(c,8));items.put(10,new Item(s,9));
  supplyTick();assert screen.fromPack&&chestStock.equals(Map.of(o,3,"grass_block",2));
  screen.chooseProp(3);assert screen.extra==null&&screen.spare(o)==0&&screen.spare("grass_block")==2;
  screen.chooseProp(4);assert screen.extra.equals("grass_block")&&Creative.propChoice==4;
  screen.chooseProp(0);assert Creative.propChoice==0;
  assert screen.extraCount==2&&screen.extra.equals("grass_block")&&pull.isEmpty();
  screen.commit();assert pull.equals(Map.of(o,3,"grass_block",2));
  waitingChest=true;for(int step=0;step<4&&fetch;step++)supplyTick();
  assert inventory.equals(Map.of(o,3,"grass_block",2))&&items.size()==2;
  assert scaffold(Map.of(o,3),Map.of(o,3),1)==null;
  assert scaffold(Map.of(o,5,"dirt",2),Map.of(o,3),2).equals("dirt");
  Creative.propChoice=3;assert scaffold(Map.of(o,5,"dirt",2),Map.of(o,3),2).equals(o);
  System.out.println("Backpack, excluded slots, dynamic scaffolding and reserves OK");
  System.out.println("Partial build, conflicts, chest inspection, reselection, transfer, full inventory, scaffold safety OK");
 }
}
