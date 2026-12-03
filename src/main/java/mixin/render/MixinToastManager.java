package mixin.render;
import net.minecraft.client.toast.Toast;
import net.minecraft.client.toast.ToastManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.modules.render.NoRenderModule;

@Mixin({ToastManager.class})
public class MixinToastManager {
   @Inject(
      method = {"add"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$noToast(Toast toast, CallbackInfo callbackInfo) {
      NoRenderModule noRenderModule = NoRenderModule.getNoRenderModule();
      if (noRenderModule != null && NoRenderModule.isSettingActive(noRenderModule.guiToastSetting)) {
         callbackInfo.cancel();
      }
   }
}
