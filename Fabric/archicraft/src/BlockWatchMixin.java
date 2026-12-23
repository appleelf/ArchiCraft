package archicraft.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import archicraft.ArchiCraft;
@Mixin(value=net.minecraft.class_638.class,remap=false)
public abstract class BlockWatchMixin {
 @Inject(method="method_16109(Lnet/minecraft/class_2338;Lnet/minecraft/class_2680;Lnet/minecraft/class_2680;)V",at=@At("HEAD"),remap=false,require=1)
 private void archicraft$changed(net.minecraft.class_2338 p,net.minecraft.class_2680 before,net.minecraft.class_2680 after,CallbackInfo ci){
  if(before!=after)ArchiCraft.Client.changed(p,after);
 }
}
