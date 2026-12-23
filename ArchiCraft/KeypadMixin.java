package archicraft.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.KeyboardHandler;
import archicraft.ArchiCraft;
@Mixin(value=KeyboardHandler.class,remap=false)
public abstract class KeypadMixin {
 @Inject(method="m_90893_(JIIII)V",at=@At("HEAD"),cancellable=true,remap=false,require=1)
 private void archicraft$keypad(long window,int key,int scan,int action,int mods,CallbackInfo ci){
  if(key==296&&action==1)ArchiCraft.Client.buildKey(window);
  if((key==322||key==324||key==325||key==326||key==328)&&ArchiCraft.Client.nudge(window,key,action))ci.cancel();
 }
}
