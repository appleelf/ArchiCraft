package archicraft.mixin;
import archicraft.ShaderVision;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Optional shader uniform only. Do not mutate player effects or vanilla light maps.
@Pseudo
@Mixin(targets="net.irisshaders.iris.uniforms.CommonUniforms",remap=false)
public abstract class ShaderVisionMixin {
 @Inject(method="getNightVision()F",at=@At("RETURN"),cancellable=true,require=0,remap=false)
 private static void archicraft$vision(CallbackInfoReturnable<Float> result){
  float current=result.getReturnValueF(), adjusted=ShaderVision.apply(current);
  if(adjusted>current)result.setReturnValue(adjusted);
 }
}
