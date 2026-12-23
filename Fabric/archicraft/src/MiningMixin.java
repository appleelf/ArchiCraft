package archicraft.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import archicraft.ArchiCraft;

@Mixin(value=net.minecraft.class_310.class,remap=false)
public abstract class MiningMixin {
 @Inject(method="method_1590(Z)V",at=@At("HEAD"),cancellable=true,remap=false,require=1)
 private void archicraft$mining(boolean attack,CallbackInfo ci){
  if(ArchiCraft.Client.recovering())ci.cancel();
 }
}
