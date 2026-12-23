package archicraft;
import java.util.*;
import net.minecraft.world.inventory.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraftforge.fml.ModList;

// Optional integration. No references to mod classes in signatures or required dependencies.
final class Pack {
 static final String BASE="net.p3pp3rf1y.sophisticatedbackpacks.";
 static boolean present(){return ModList.get().isLoaded("sophisticatedbackpacks");}
 static boolean open(){
  if(!present())return false;
  try{
   Object handler=Class.forName(BASE+"network.SBPPacketHandler").getField("INSTANCE").get(null);
   Object message=Class.forName(BASE+"network.BackpackOpenMessage").getConstructor().newInstance();
   handler.getClass().getMethod("sendToServer",Object.class).invoke(handler,message);
   return true;
  }catch(ReflectiveOperationException|LinkageError|RuntimeException ex){return false;}
 }
 static int slots(AbstractContainerMenu m,Object screen,boolean pack){
  if(!(screen instanceof AbstractContainerScreen<?> s)||s.m_6262_()!=m)return 0;
  if(!pack)return m instanceof ChestMenu c&&(c.m_39265_()==3||c.m_39265_()==6)?9*c.m_39265_():0;
  if(!m.getClass().getName().equals(BASE+"common.gui.BackpackContainer"))return 0;
  try{
   if(!Optional.empty().equals(m.getClass().getMethod("getBlockPosition").invoke(m)))return 0;
   int n=(int)m.getClass().getMethod("getNumberOfStorageInventorySlots").invoke(m);
   return n>0&&n<=512?n:0;
  }catch(ReflectiveOperationException|LinkageError|RuntimeException ex){return 0;}
 }
 static boolean readable(AbstractContainerMenu m,int i,boolean pack){
  if(!pack)return true;
  try{
   var c=m.getClass();
   return (boolean)c.getMethod("isStorageInventorySlot",int.class).invoke(m,i)
    &&!(boolean)c.getMethod("isInaccessibleSlot",int.class).invoke(m,i)
    &&!(boolean)c.getMethod("isInfiniteSlot",int.class).invoke(m,i)
    &&m.m_38853_(i).m_8010_(Survival.mc.f_91074_);
  }catch(ReflectiveOperationException|LinkageError|RuntimeException ex){return false;}
 }
}
