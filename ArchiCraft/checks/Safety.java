import java.util.*;
class Safety{
 static final Set<String> soft=Set.of("minecraft:grass","minecraft:fern","minecraft:dirt","minecraft:grass_block","minecraft:coarse_dirt");
static boolean canClear(String current,String wanted,boolean entity,boolean leaves,boolean persistent,boolean fluid){
 return wanted!=null&&!current.equals("minecraft:"+wanted)&&!entity&&!fluid&&
 (soft.contains(current)||(current.startsWith("minecraft:")&&leaves&&!persistent));
 }
 
public static void main(String[] args){
String target="cobblestone";
for(String id:List.of("dirt","grass","fern","grass_block","coarse_dirt")){
 assert canClear("minecraft:"+id,target,false,false,false,false);
 assert !canClear("minecraft:"+id,id,false,false,false,false);
 assert !canClear("minecraft:"+id,null,false,false,false,false);
 assert !canClear("minecraft:"+id,target,true,false,false,false);
}
for(String id:List.of("minecraft:chest","minecraft:oak_planks","mod:dirt","minecraft:stone","minecraft:water","minecraft:glass","mod:machine"))
 assert !canClear(id,target,false,false,false,false);
assert canClear("minecraft:oak_leaves",target,false,true,false,false);
assert !canClear("minecraft:oak_leaves",target,false,true,true,false);
assert !canClear("minecraft:oak_leaves",target,false,true,false,true);
assert !canClear("mod:leaves",target,false,true,false,false);
System.out.println("31 safety checks passed");
}
}