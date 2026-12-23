package archicraft.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import archicraft.ArchiCraft;
@Mixin(value=net.minecraft.class_309.class,remap=false)
public abstract class KeypadMixin {
 @Inject(method="method_1466(JIIII)V",at=@At("HEAD"),cancellable=true,remap=false,require=1)
 private void archicraft$keypad(long window,int key,int scan,int action,int mods,CallbackInfo ci){
  if(key==260&&action==1)ArchiCraft.Client.openPressed=true;
  if(key==261&&action==1)ArchiCraft.Client.buildKey(window);
  if((key==322||key==324||key==325||key==326||key==328)&&ArchiCraft.Client.nudge(window,key,action))ci.cancel();
 }
}
