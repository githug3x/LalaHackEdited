package mixin.render;
import java.util.Map;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import lalahack.mod.render.shaders.IrisLanguageModeResolver;

@Pseudo
@Mixin(
   targets = {"net/irisshaders/iris/shaderpack/LanguageMap"},
   remap = false
)
public abstract class MixinIrisLanguageMap {
   @Shadow
   @Final
   private Map translationMaps;

   @Inject(
      method = {"getTranslations"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private void lalahack$selectPackLanguage(String text, CallbackInfoReturnable callbackInfoReturnable) {
      String text2 = IrisLanguageModeResolver.resolveLanguageMode(this);
      if (text2 != null && this.translationMaps.containsKey(text2)) {
         callbackInfoReturnable.setReturnValue((Map)this.translationMaps.get(text2));
      }
   }
}
