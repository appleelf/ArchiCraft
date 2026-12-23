package archicraft;
import java.util.*;
import java.nio.file.*;
import com.google.gson.*;
class LocalTest {
 static List<String> load(String file)throws Exception{
  var a=JsonParser.parseString(Files.readString(Path.of("bridge/blueprints/"+file+".json"))).getAsJsonObject().getAsJsonArray("cells");
  List<String> l=new ArrayList<>();for(var e:a)l.add(e.getAsJsonArray().get(3).getAsString());return l;
 }
 public static void main(String[] args)throws Exception{
  String c="cobblestone",o="oak_planks",s="stone";
  var gate=load("ArchiGate");
  var bag=Map.of(c,11);
  var exact=new Materials(gate,bag,0);assert exact.need.equals(Map.of(o,11))&&exact.shortage==11;
  for(int i=1;i<=2;i++){
   var m=new Materials(gate,bag,i);assert m.need.equals(bag)&&m.changed==11&&m.shortage==0;
   assert new Materials(gate,Map.of(c,4),i).shortage==7;
  }
  var mix=new Materials(gate,Map.of(c,6,o,3,s,2),1);assert mix.changed==8&&mix.shortage==0&&mix.need.get(c)==6;
  var reserved=new Materials(List.of("quartz_stairs",c,s),Map.of(c,1,s,1,o,1),1);
  assert Arrays.equals(reserved.targets,new String[]{o,c,s});
  var filtered=new Materials(List.of("water","oak_leaves","cornflower","blue_carpet","chain","oak_stairs","sea_lantern"),Map.of(),2);
  assert filtered.skipped==5&&filtered.total==2&&filtered.shortage==2;
  assert new Materials(List.of("water"),bag,2).total==0;
  var villa=load("AzureCats");assert villa.size()==58909;
  for(int i=0;i<3;i++){
   var m=new Materials(villa,Map.of(c,64,o,32),i);
   assert m.total+m.skipped==villa.size();
   if(i==0)assert Arrays.asList(m.targets).equals(villa);
   if(i==1)assert m.shortage==m.total-96;
   if(i==2)assert m.need.size()==1&&m.shortage==m.total-64;
   System.out.println("AzureCats mode="+i+" total="+m.total+" skipped="+m.skipped+" missing="+m.shortage);
  }
  System.out.println("Local planner OK");
 }
}
