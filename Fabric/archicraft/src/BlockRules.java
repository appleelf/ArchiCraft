package archicraft;
import java.util.*;

// Classification is independent of the priority order for consuming materials.
final class BlockRules {
 private static boolean ordinary(net.minecraft.class_2680 s) {
  var block=s.method_26204();
  if(block instanceof net.minecraft.class_2346||block instanceof net.minecraft.class_2343||block instanceof net.minecraft.class_2384
     ||block instanceof net.minecraft.class_2530||block instanceof net.minecraft.class_2413||block instanceof net.minecraft.class_2386
     ||block instanceof net.minecraft.class_2397||block instanceof net.minecraft.class_2490
     ||block instanceof net.minecraft.class_4622||block instanceof net.minecraft.class_2502||block instanceof net.minecraft.class_2565)return false;
  if(s.method_26215()||s.method_31709()||s.method_45474()||s.method_26219()||!s.method_26227().method_15769())return false;
  for(var p:s.method_28501()){
   if(p==net.minecraft.class_2741.field_12496&&block instanceof net.minecraft.class_2465)continue;
   if(p==net.minecraft.class_2741.field_12512&&block instanceof net.minecraft.class_2493)continue;
   return false;
  }
  var empty=net.minecraft.class_2682.field_12294;
  var pos=net.minecraft.class_2338.field_10980;
  return s.method_26214(empty,pos)>=0&&s.method_26234(empty,pos)&&net.minecraft.class_2248.method_9614(s.method_26218(empty,pos));
 }
 static void refresh(){
  Set<String> cubes=new TreeSet<>(),steps=new TreeSet<>(),stairs=new TreeSet<>(),common=new TreeSet<>();
  for(net.minecraft.class_2248 block:net.minecraft.class_7923.field_41175){
   var key=net.minecraft.class_7923.field_41175.method_10221(block);
   String id=key.method_12832();
   if(!key.method_12836().equals("minecraft")||Creative.banned.contains(id))continue;
   try{
    if(!(block.method_8389() instanceof net.minecraft.class_1747 item)||item.method_7711()!=block)continue;
    if(block instanceof net.minecraft.class_2482){steps.add(id);continue;}
    if(block instanceof net.minecraft.class_2510){stairs.add(id);continue;}
    net.minecraft.class_2680 state=block.method_9564();
    if(!ordinary(state))continue;
    cubes.add(id);
    if(state.method_26164(net.minecraft.class_3481.field_15471)||state.method_26164(net.minecraft.class_3481.field_15475)||
       state.method_26164(net.minecraft.class_3481.field_25806)||state.method_26164(net.minecraft.class_3481.field_36265)||
       state.method_26164(net.minecraft.class_3481.field_15481)||block instanceof net.minecraft.class_2372)common.add(id);
   }catch(RuntimeException unknown){ /* Unclassifiable states stay manual. */ }
  }
  Materials.install(cubes,steps,stairs,common);
 }
 static boolean canPlace(net.minecraft.class_310 mc,net.minecraft.class_2338 dest,net.minecraft.class_3965 hit){
  return canPlace(mc,dest,hit,null);
 }
 static boolean canPlace(net.minecraft.class_310 mc,net.minecraft.class_2338 dest,net.minecraft.class_3965 hit,net.minecraft.class_2771 expected){
  try{
   var player=mc.field_1724;
   if(!(player.method_6047().method_7909() instanceof net.minecraft.class_1747 item))return false;
   var ctx=new net.minecraft.class_1750(player,net.minecraft.class_1268.field_5808,player.method_6047(),hit);
   if(!ctx.method_7716()||!dest.equals(ctx.method_8037()))return false;
   net.minecraft.class_2680 actual=item.method_7711().method_9605(ctx);
   if(actual==null||actual.method_26204()!=item.method_7711()||!actual.method_26184(mc.field_1687,dest))return false;
   if(expected!=null)return SlabPlacement.dry(actual)==expected;
   return ordinary(actual)&&actual.method_26234(mc.field_1687,dest);
  }catch(RuntimeException unsupported){return false;}
 }
}

