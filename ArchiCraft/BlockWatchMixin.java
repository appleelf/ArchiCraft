package archicraft.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import archicraft.ArchiCraft;
@Mixin(value=ClientLevel.class,remap=false)
public abstract class BlockWatchMixin {
 @Inject(method="m_6550_(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;)V",at=@At("HEAD"),remap=false,require=1)
 private void archicraft$changed(BlockPos p,BlockState before,BlockState after,CallbackInfo ci){
  if(before!=after)ArchiCraft.Client.changed(p,after);
 }
}
