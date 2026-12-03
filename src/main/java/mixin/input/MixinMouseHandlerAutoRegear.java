package mixin.input;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.modules.combat.AntiRegearModule;
import lalahack.mod.modules.combat.AutoRegearModule;

@Mixin({Mouse.class})
public class MixinMouseHandlerAutoRegear {
   @Inject(
      method = {"unlockCursor"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$keepMouseCaptured(CallbackInfo callbackInfo) {
      if (AutoRegearModule.shouldShowProgress() || AntiRegearModule.isRunning()) {
         callbackInfo.cancel();
      }
   }
}
