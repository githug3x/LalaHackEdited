package mixin.input;
import net.minecraft.util.math.Vec2f;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import lalahack.LaLaHack;

@Mixin({Input.class})
public class MixinClientInput {
   @Inject(
      method = {"getMovementInput"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void lalahack$moveFix(CallbackInfoReturnable callbackInfoReturnable) {
      if (MinecraftClient.getInstance().player != null && LaLaHack.rotationManager != null && LaLaHack.rotationManager.shouldApplyMoveFix()) {
         Vec2f vec2f = (Vec2f)callbackInfoReturnable.getReturnValue();
         float value = (float)Math.toRadians((double)(MinecraftClient.getInstance().player.getYaw() - LaLaHack.rotationManager.getRotationSpeed()));
         float value2 = (float)Math.cos((double)value);
         float value3 = (float)Math.sin((double)value);
         float value4 = vec2f.x;
         float value5 = vec2f.y;
         callbackInfoReturnable.setReturnValue(new Vec2f((float)Math.round(value4 * value2 - value5 * value3), (float)Math.round(value5 * value2 + value4 * value3)));
      }
   }
}
