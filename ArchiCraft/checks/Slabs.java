package archicraft;
import java.util.*;
class Slabs {
 public static void main(String[] args){
  String a="oak_slab",b="stone_slab",d=Materials.input(a,"minecraft:oak_slab[type=double]");
  assert new Materials(List.of(a),Map.of("stone",64),1).missing.equals(Map.of(a,1));
  assert new Materials(List.of(d),Map.of(a,1,b,1),1).shortage==1;
  assert new Materials(List.of(d),Map.of(b,2),1).need.equals(Map.of(b,2));
  assert new Materials(List.of(d),Map.of(),0).shortage==2;
  assert new Materials(List.of(d),Map.of(),2).need.equals(Map.of("cobblestone_slab",2));
  assert new Materials(List.of(a),Map.of(),2,"stone_bricks").targets[0].equals("stone_brick_slab");
  assert new Materials(List.of(a),Map.of(),2,"glass").targets[0].equals(a);
  var lock=Materials.plan(List.of(a+"#finish",a),Map.of(b,2,a,1),2,Map.of(a,b));
  assert lock.need.equals(Map.of(a,1,b,1))&&lock.targets[0].equals(a);
  var smart=new Materials(List.of(a+"#finish",a),Map.of(b,2),1,"cobblestone",Map.of(a,b));
  assert smart.targets[0].equals(a)&&smart.missing.equals(Map.of(a,1));
  assert new Materials(List.of("stone"),Map.of(b,64),1).shortage==1;
  for(String t:List.of("top","bottom","double")){
   String tail="[type="+t+",waterlogged=false]";
   assert Materials.retarget(a,"minecraft:"+a+tail,b).equals("minecraft:"+b+tail);
  }
  System.out.println("slabs OK");
 }
}
