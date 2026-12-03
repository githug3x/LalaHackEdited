package mixin.render;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.render.fog.BlindnessEffectFogModifier;
import net.minecraft.client.render.fog.FogData;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.modules.render.NoRenderModule;

@Mixin({BlindnessEffectFogModifier.class})
public class MixinBlindnessFogEnvironment {
   @Inject(
      method = {"applyStartEndModifier"},
      at = {@At("TAIL")}
   )
   private void lalahack$noBlindness(FogData fogData, Camera camera, ClientWorld world, float value, RenderTickCounter renderTickCounter, CallbackInfo callbackInfo) {
      NoRenderModule noRenderModule = NoRenderModule.getNoRenderModule();
      if (noRenderModule != null && NoRenderModule.isSettingActive(noRenderModule.blindnessSetting)) {
         fogData.environmentalStart = 1.0E9F;
         fogData.environmentalEnd = 1.0E9F;
         fogData.renderDistanceStart = 1.0E9F;
         fogData.renderDistanceEnd = 1.0E9F;
         fogData.skyEnd = 1.0E9F;
         fogData.cloudEnd = 1.0E9F;
      }
   }
}
