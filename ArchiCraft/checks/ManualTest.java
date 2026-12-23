package archicraft;
import java.util.*;
import java.nio.file.*;
import com.google.gson.*;
class ManualTest{
 public static void main(String[] args)throws Exception{
  var ids=new ArrayList<String>();
  for(var el:JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject().getAsJsonArray("cells"))ids.add(el.getAsJsonArray().get(3).getAsString());
  String a="oak_slab",b="stone_brick_slab",p="oak_planks";
  String logs="jungle_log",grass="grass_block";
  assert Materials.allowed.containsAll(Materials.full)&&Materials.supply(grass)&&!Materials.allowed.contains(a)&&Materials.automatic(a);
  var partial=Materials.plan(ids,Map.of(logs,59,a,64),1,Map.of());
  assert partial.need.get(logs)==59&&partial.need.get(a)==35&&partial.shortage==1;
  var filled=Materials.plan(ids,Map.of(logs,59,a,64,grass,64),1,Map.of());
  assert filled.need.equals(Map.of(logs,59,a,35,grass,1))&&filled.shortage==0;
  var pinned= new Materials(ids,Map.of(logs,59,a,64),1,"cobblestone",Map.of("dark_oak_planks",logs,"glass",logs,"white_concrete",logs,"stone_bricks",logs));
  assert pinned.missing.equals(Map.of(logs,1));
  var table=new Materials.Table();table.load(ids,pinned);
  assert table.rows.stream().filter(r->r.lack()>0).count()==1;
  assert table.rows.stream().anyMatch(r->r.id().equals("stone_bricks")&&r.lack()==1);
  assert pinned.shortageText(k->k,2).equals("还缺 1  jungle_log ×1");
  assert filled.shortageText(k->k,2).equals("材料已齐");
  System.out.println("Cottage: 59 logs, 35 automatic slabs, 1 shortage; +grass OK");
  var t=new Materials.Table();
  var map=new HashMap<String,String>();
  for(int n:new int[]{64,34}){
   var stock=Map.of(a,n,p,116);
   var smart=Materials.plan(ids,stock,1,map);
   t.load(ids,smart);
   assert smart.shortage==t.rows.stream().mapToInt(Materials.Table.Row::lack).sum();
   if(n==64)assert smart.need.equals(Map.of(a,35,p,60));
   map.clear();
   var m=Materials.plan(ids,stock,2,map);t.load(ids,m);
   int i=0;while(!t.rows.get(i).id().equals(b))i++;
   t.click(i,map,m);assert t.options.get(1).equals(a)&&t.options.stream().allMatch(k->k.endsWith("_slab"));
   assert t.click(1,map,m);
   m=Materials.plan(ids,stock,2,map);t.load(ids,m);
   assert m.need.get(a)==35&&m.changed==32&&m.need.get("glass")==7;
   assert t.rows.stream().filter(r->r.id().equals(b)).findFirst().get().lack()==Math.max(0,35-n);
   assert t.rows.stream().mapToInt(Materials.Table.Row::lack).sum()==m.shortage;
  }
  var stock2=Map.of(p,30);
  map.clear();map.put("dark_oak_planks",p);
  var first=Materials.plan(ids,stock2,2,map);t.load(ids,first);
  t.click(t.rows.indexOf(t.rows.stream().filter(r->r.id().equals("white_concrete")).findFirst().get()),map,first);
  assert t.available(first,p)==8&&t.projected(first,p)==-3;
  t.click(t.options.indexOf(p),map,first);
  var second=Materials.plan(ids,stock2,2,map);t.load(ids,second);
  t.click(t.rows.indexOf(t.rows.stream().filter(r->r.id().equals("white_concrete")).findFirst().get()),map,second);
  assert t.available(second,p)==8&&t.projected(second,p)==-3;
  t.click(0,map,second);
  var reset=Materials.plan(ids,stock2,2,map);
  assert reset.need.get(p)==22;
  System.out.println("Reservations OK: 30-22=8, next 11 short 3, re-edit and reset OK");
  assert Materials.compatible("oak_stairs","stone_stairs")&&!Materials.compatible(a,"oak_stairs");
  try{Materials.plan(ids,Map.of(),2,Map.of(a,p));throw new AssertionError();}catch(IllegalArgumentException expected){}
  System.out.println("Cottage OK: 35 slabs, 60 planks, shared stock, manual filters");
 }
}
