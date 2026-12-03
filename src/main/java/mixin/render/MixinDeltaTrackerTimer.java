package mixin.render;
import net.minecraft.client.render.RenderTickCounter.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({net.minecraft.client.render.RenderTickCounter.Dynamic.class})
public class MixinDeltaTrackerTimer {
   @Shadow
   private float dynamicDeltaTicks;

   @Inject(
      method = {"beginRenderTick(J)I"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/client/render/RenderTickCounter$Dynamic;lastTimeMillis:J",
         opcode = 181
      )}
   )
   public void advanceGameTime(long time, CallbackInfoReturnable callbackInfoReturnable) {
      this.dynamicDeltaTicks = this.dynamicDeltaTicks * lalahack.LaLaHack.timerMultiplier;
   }
}
