package mixin.sound;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import lalahack.mod.modules.misc.NoSoundModule;

@Mixin({SoundManager.class})
public class MixinSoundManager {
   @Inject(
      method = {"play"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$onPlaySound(SoundInstance soundInstance, CallbackInfoReturnable callbackInfoReturnable) {
      if (soundInstance != null && soundInstance.getId() != null) {
         String text = soundInstance.getId().getPath();
         if (NoSoundModule.shouldSuppressSound(text)) {
            callbackInfoReturnable.setReturnValue(null);
         }
      }
   }
}
