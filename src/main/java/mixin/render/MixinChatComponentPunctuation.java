package mixin.render;
import net.minecraft.text.Text;
import net.minecraft.client.gui.hud.ChatHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.LaLaHack;
import lalahack.mod.modules.misc.PunctuationModule;

@Mixin({ChatHud.class})
public class MixinChatComponentPunctuation {
   @Inject(
      method = {"addMessage(Lnet/minecraft/text/Text;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$decodePunctuation(Text text, CallbackInfo callbackInfo) {
      if (LaLaHack.moduleManager != null) {
         PunctuationModule punctuationModule = (PunctuationModule)LaLaHack.moduleManager.getModule(PunctuationModule.class);
         if (punctuationModule != null && punctuationModule.handleMarkerChatMessage(text.getString())) {
            callbackInfo.cancel();
         }
      }
   }
}
