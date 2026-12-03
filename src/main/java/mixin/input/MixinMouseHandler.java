package mixin.input;
import net.minecraft.client.input.MouseInput;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.api.events.input.MouseButtonEvent;
import lalahack.api.runtime.Globals;

@Mixin({Mouse.class})
public class MixinMouseHandler {
   @Inject(
      method = {"onMouseButton"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onButton(long time, MouseInput mouseInput, int index, CallbackInfo callbackInfo) {
      if (Globals.eventBus.post(new MouseButtonEvent(mouseInput.button(), index))) {
         callbackInfo.cancel();
      }
   }
}
