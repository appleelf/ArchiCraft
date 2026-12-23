package archicraft;
import java.util.*;
import java.util.regex.Pattern;

/** Local material planning. No world writes, no inventory changes, no network. */
final class Materials {
 static final List<String> order=List.of("cobblestone","stone","stone_bricks","cobbled_deepslate","deepslate_tiles","andesite","granite","polished_andesite","oak_planks","spruce_planks","birch_planks","dark_oak_planks","bricks","white_concrete","glass","dirt","oak_log","spruce_log","birch_log","dark_oak_log");

 static final String[] labels={"原版材料","智能替代","手动替换"};
 static final Pattern decor=Pattern.compile("water|lava|air|.*_air|grass|short_grass|tall_grass|fern|large_fern|pink_petals|lily_pad|.*_leaves|.*lantern|.*_carpet|poppy|.*_fence|.*_fence_gate|.*_trapdoor|.*campfire|.*_wall|torch|.*_torch|.*_door|.*_sapling|.*_button|.*_pressure_plate|.*_sign|.*vine.*|.*_bed|.*rail|.*banner|.*candle|.*coral.*|.*head|.*skull|ladder|chain|iron_bars|.*_pane|.*_tulip|cornflower|oxeye_daisy|dandelion|allium|blue_orchid|azure_bluet|lily_of_the_valley|sunflower|rose_bush|lilac|peony|.*_flower|.*_bush|.*_roots|flower_pot|potted_.*|.*_mushroom|redstone_wire|lever|tripwire.*|scaffolding|seagrass|sugar_cane|wheat|carrots|potatoes|bamboo|snow|end_rod");
 static boolean ready;
 static final Set<String> full=new TreeSet<>(),slabs=new TreeSet<>(),stairs=new TreeSet<>();
 static final Set<String> allowed=Collections.unmodifiableSet(full);
 static List<String> smartOrder=List.of();
 static void install(Set<String> cubes,Set<String> steps,Set<String> stairBlocks,Set<String> common){
  full.clear();full.addAll(cubes);
  slabs.clear();slabs.addAll(steps);stairs.clear();stairs.addAll(stairBlocks);
  var priority=new LinkedHashSet<>(order);
  priority.addAll(new TreeSet<>(common));if(priority.remove("grass_block"))priority.add("grass_block");priority.retainAll(full);
  smartOrder=List.copyOf(priority);
  ready=true;
 }
 static boolean supply(String k){return full.contains(k)||stairs.contains(k)||slabs.contains(k);}
 // #2 is internal to planning. World and inventory keys always use bare IDs.
 static String input(String k,String spec){return slabs.contains(k)&&spec.contains("type=double")?k+"#2":k;}
 static String base(String k){int sep=k.indexOf('#');return sep<0?k:k.substring(0,sep);}
 static boolean automatic(String k){return full.contains(k)||slabs.contains(k);}
 static int units(String k){return k.endsWith("#2")?2:1;}
 static String retarget(String id,String spec,String target){
  if(slabs.contains(id)!=slabs.contains(target))throw new IllegalArgumentException("半砖只能换半砖");
  return "minecraft:"+target+((slabs.contains(id)||stairs.contains(id)&&stairs.contains(target)||id.equals(target))?spec.substring(10+id.length()):"");
 }
 static String slabFor(String fixed,String original){
  String k=fixed.replaceFirst("(_planks|_log|(?<=brick|tile)s)$","")+"_slab";
  return slabs.contains(k)?k:original;
 }
 static Materials plan(List<String> ids,Map<String,Integer> stock,int mode,Map<String,String> manual){
  if(mode!=2)return new Materials(ids,stock,mode);

  var mapped=new ArrayList<String>(ids.size());int changed=0;
  for(String raw:ids){
   if(raw.endsWith("#finish")){mapped.add(raw);continue;}
   String k=base(raw),v=manual.getOrDefault(k,k);
   if(!k.equals(v)){
    if(!compatible(k,v))throw new IllegalArgumentException("替换类型不匹配");
    changed++;
   }
   mapped.add(v+(units(raw)==2?"#2":""));
  }
  Materials m=new Materials(mapped,stock,0);m.changed=changed;return m;
 }
 static boolean compatible(String k,String v){
  return k.equals(v)||slabs.contains(k)&&slabs.contains(v)||full.contains(k)&&full.contains(v)||stairs.contains(k)&&stairs.contains(v);
 }
 static class Table {
  record Row(String id,int need,String target,int qty,int lack){}
  final List<Row> rows=new ArrayList<>();
  String pick;
  Row editing;
  Map<String,Integer> released=new HashMap<>();
  int available(Materials m,String k){
   int reserved=m.need.getOrDefault(k,0)-released.getOrDefault(k,0);
   return m.stock.getOrDefault(k,0)-reserved;
  }
  int projected(Materials m,String k){return available(m,k)-editing.need();}
  List<String> options=List.of();
  int offset;
  void load(List<String> ids,Materials m){
   pick=null;rows.clear();
   var groups=new LinkedHashMap<String,Map<String,Integer>>();
   for(int i=0;i<ids.size();i++){
    String raw=ids.get(i);
    groups.computeIfAbsent(base(raw),k->new LinkedHashMap<>()).merge(Objects.toString(m.targets[i],""),units(raw),Integer::sum);
   }
   var free=new HashMap<>(m.stock);
   for(var e:groups.entrySet())free.merge(e.getKey(),-e.getValue().getOrDefault(e.getKey(),0),Integer::sum);
   for(var e:groups.entrySet()){
    String k=e.getKey();var parts=e.getValue();
    int n=parts.values().stream().mapToInt(i->i).sum();
    for(var p:parts.entrySet()){
     String v=p.getKey();int count=p.getValue();
     int lack=v.isEmpty()?0:v.equals(k)?Math.max(0,count-m.stock.getOrDefault(k,0)):Math.max(0,count-Math.max(0,free.getOrDefault(v,0)));
     if(!v.equals(k))free.merge(v,-count,Integer::sum);
     rows.add(new Row(k,n,v,count,lack));
    }
   }
  }
  int size(){return pick==null?rows.size():options.size();}
  void move(int by,int visible){offset=Math.max(0,Math.min(options.size()-visible,offset+by));}
  boolean click(int i,Map<String,String> manual,Materials m){
   if(i<0||i>=size())return false;
   if(pick!=null){
    String v=options.get(i);
    if(v.equals(pick))manual.remove(pick);else manual.put(pick,v);
    pick=null;return true;
   }
   String k=rows.get(i).id();
   var list=new ArrayList<>(slabs.contains(k)?slabs:stairs.contains(k)?stairs:full.contains(k)?full:Set.<String>of());
   if(list.isEmpty())return false;
   editing=rows.get(i);released.clear();for(Row r:rows)if(k.equals(r.id()))released.merge(r.target(),r.qty(),Integer::sum);list.remove(k);list.sort(Comparator.comparingInt((String v)->available(m,v)).reversed().thenComparing(v->v));
   list.add(0,k);options=list;pick=k;offset=0;return false;
  }
 }
 final String[] targets;
 final Map<String,Integer> need=new TreeMap<>(),missing=new TreeMap<>();
 final Map<String,Integer> stock;
 final List<String> rows;
 int total,skipped,changed,shortage;
 String shortageText(java.util.function.Function<String,String> label,int limit){
  if(shortage==0)return "材料已齐";
  StringBuilder out=new StringBuilder("还缺 "+shortage+"  ");
  int shown=Math.min(limit,missing.size());
  for(int i=0;i<shown;i++){
   String k=rows.get(i);
   if(i>0)out.append("、");
   out.append(label.apply(k)).append(" ×").append(missing.get(k));
  }
  if(shown<missing.size())out.append(" 等").append(missing.size()).append("种");
  return out.toString();
 }
 Materials(List<String> ids,Map<String,Integer> inventory,int mode){
  this(ids,inventory,mode,"cobblestone");
 }
 Materials(List<String> ids,Map<String,Integer> inventory,int mode,String fixed){
  this(ids,inventory,mode,fixed,Map.of());
 }
 Materials(List<String> ids,Map<String,Integer> inventory,int mode,String fixed,Map<String,String> pins){
  if(mode==2&&!allowed.contains(fixed))throw new IllegalArgumentException("不支持的材料");
  if(mode<0||mode>=labels.length)throw new IllegalArgumentException("材料模式无效");
  stock=Map.copyOf(inventory);
  var free=new HashMap<>(stock);
  targets=new String[ids.size()];
  // A half already placed for a double slab can only be completed with the very same material.
  for(int i=0;i<ids.size();i++)if(ids.get(i).endsWith("#finish")){
   String k=base(ids.get(i));
   if(!slabs.contains(k))throw new IllegalArgumentException("双层台阶材料无效");
   targets[i]=k;free.merge(k,-1,Integer::sum);
  }
  var omit=new HashMap<String,Boolean>();
  if(mode==1&&!pins.isEmpty())for(int i=0;i<ids.size();i++){
   if(targets[i]!=null)continue;
   String raw=ids.get(i),k=base(raw),v=pins.get(k);
   if(v==null)continue;
   if(!compatible(k,v))throw new IllegalArgumentException("替换类型不匹配");
   targets[i]=v;free.merge(v,-units(raw),Integer::sum);
  }
  for(int i=0;i<ids.size();i++){
   if(targets[i]!=null)continue;
   String id=base(ids.get(i)); if(slabs.contains(id)){targets[i]="";continue;}
   if(mode==0){targets[i]=id;continue;}
   if(omit.computeIfAbsent(id,k->decor.matcher(k).matches()&&!k.equals("sea_lantern"))){skipped++;continue;}
   if(mode==1&&allowed.contains(id)&&free.getOrDefault(id,0)>0){
    targets[i]=id;free.merge(id,-1,Integer::sum);
   }else targets[i]="";
  }
  // Reserve matching stock first. Allocate pairs before singles in each pass.
  var alternatives=new TreeSet<String>(slabs);
  for(int pass=0;pass<2;pass++)for(int n=2;n>0;n--)for(int i=0;i<ids.size();i++){
   String raw=ids.get(i),k=base(raw);
   if(!slabs.contains(k)||units(raw)!=n||!"".equals(targets[i]))continue;
   if(mode==2)k=slabFor(fixed,k);
   if(mode==1&&free.getOrDefault(k,0)<n){
    if(pass==0)continue;
    for(String alt:alternatives)if(free.getOrDefault(alt,0)>=n){k=alt;break;}
   }
   targets[i]=k;free.merge(k,-n,Integer::sum);
  }
  int cursor=0;
  for(int i=0;i<targets.length;i++){
   String id=targets[i];
   if(id==null)continue;
   if(id.isEmpty()){
    if(mode==1)while(cursor<smartOrder.size()&&free.getOrDefault(smartOrder.get(cursor),0)<=0)cursor++;
    id=mode==1&&cursor<smartOrder.size()?smartOrder.get(cursor):mode==2?fixed:"cobblestone";
    free.merge(id,-1,Integer::sum);targets[i]=id;
   }
   if(!id.equals(base(ids.get(i))))changed++;
   need.merge(id,units(ids.get(i)),Integer::sum);total++;
  }
  for(var e:need.entrySet()){
   int n=e.getValue()-stock.getOrDefault(e.getKey(),0);
   if(n>0){missing.put(e.getKey(),n);shortage+=n;}
  }
  rows=new ArrayList<>(need.keySet());
  rows.sort(Comparator.comparingInt((String id)->missing.getOrDefault(id,0)).reversed().thenComparing(Comparator.comparingInt((String id)->need.get(id)).reversed()));
 }
}
