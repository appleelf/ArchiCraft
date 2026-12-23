package archicraft;
import java.util.*;

// Optional integration. No references to mod classes in signatures or required dependencies.
final class Pack {
 static final String BASE="net.p3pp3rf1y.sophisticatedbackpacks.";
 static boolean present(){return net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("sophisticatedbackpacks");}
 static boolean open(){
  if(!present())return false;
  try{
   Object handler=Class.forName(BASE+"network.SBPPacketHandler").getField("INSTANCE").get(null);
   Object message=Class.forName(BASE+"network.BackpackOpenMessage").getConstructor().newInstance();
   handler.getClass().getMethod("sendToServer",Object.class).invoke(handler,message);
   return true;
  }catch(ReflectiveOperationException|LinkageError|RuntimeException ex){return false;}
 }
 static int slots(net.minecraft.class_1703 m,Object screen,boolean pack){
  if(!(screen instanceof net.minecraft.class_465<?> s)||s.method_17577()!=m)return 0;
  if(!pack)return m instanceof net.minecraft.class_1707 c&&(c.method_17388()==3||c.method_17388()==6)?9*c.method_17388():0;
  if(!m.getClass().getName().equals(BASE+"common.gui.BackpackContainer"))return 0;
  try{
   if(!Optional.empty().equals(m.getClass().getMethod("getBlockPosition").invoke(m)))return 0;
   int n=(int)m.getClass().getMethod("getNumberOfStorageInventorySlots").invoke(m);
   return n>0&&n<=512?n:0;
  }catch(ReflectiveOperationException|LinkageError|RuntimeException ex){return 0;}
 }
 static boolean readable(net.minecraft.class_1703 m,int i,boolean pack){
  if(!pack)return true;
  try{
   var c=m.getClass();
   return (boolean)c.getMethod("isStorageInventorySlot",int.class).invoke(m,i)
    &&!(boolean)c.getMethod("isInaccessibleSlot",int.class).invoke(m,i)
    &&!(boolean)c.getMethod("isInfiniteSlot",int.class).invoke(m,i)
    &&m.method_7611(i).method_7674(Survival.mc.field_1724);
  }catch(ReflectiveOperationException|LinkageError|RuntimeException ex){return false;}
 }
}
