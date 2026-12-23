import fs from 'node:fs'
const s=fs.readFileSync("ArchiCraft.java","utf8")
const part=s.slice(s.indexOf("static boolean canClear"),s.indexOf("static boolean tryClear"))
const allow=s.split("\n").find(l=>l.includes("Set<String> soft"))
fs.writeFileSync("checks/Safety.java",`import java.util.*;
class Safety{
${allow}
${part}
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
}`)
