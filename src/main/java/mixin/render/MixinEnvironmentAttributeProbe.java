package mixin.render;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeInterpolator;
import net.minecraft.world.attribute.EnvironmentAttributes;
import java.awt.Color;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import lalahack.mod.modules.render.AmbienceModule;

@Mixin({EnvironmentAttributeInterpolator.class})
public class MixinEnvironmentAttributeProbe {
   @Inject(
      method = {"get"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void lalahack$ambience(EnvironmentAttribute environmentAttribute, float value, CallbackInfoReturnable callbackInfoReturnable) {
      AmbienceModule ambienceModule = AmbienceModule.INSTANCE;
      if (ambienceModule != null && ambienceModule.isEnabled() && environmentAttribute == EnvironmentAttributes.FOG_COLOR_VISUAL && (Boolean)ambienceModule.fogSetting.getValue()) {
         callbackInfoReturnable.setReturnValue(ambienceModule.toArgb((Color)ambienceModule.fogColorSetting.getValue()));
      } else if (ambienceModule != null && ambienceModule.isEnabled() && environmentAttribute == EnvironmentAttributes.SKY_COLOR_VISUAL && (Boolean)ambienceModule.skySetting.getValue()) {
         callbackInfoReturnable.setReturnValue(ambienceModule.toArgb((Color)ambienceModule.skyColorSetting.getValue()));
      }
   }
}
