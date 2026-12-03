package mixin.input;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.api.events.input.KeyPressEvent;
import lalahack.api.runtime.Globals;

@Mixin({Keyboard.class})
public class MixinKeyboardHandler {
   @Inject(
      method = {"onKey"},
      at = {@At("TAIL")},
      cancellable = true
   )
   private void keyPress(long time, int index, KeyInput keyInput, CallbackInfo callbackInfo) {
      if (MinecraftClient.getInstance().currentScreen == null) {
         if (Globals.eventBus.post(new KeyPressEvent(keyInput.key(), index))) {
            callbackInfo.cancel();
         }
      }
   }
}
