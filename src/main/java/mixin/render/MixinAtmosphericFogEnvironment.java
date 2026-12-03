package mixin.render;
import net.minecraft.client.render.fog.AtmosphericFogModifier;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.render.fog.FogData;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.modules.render.AmbienceModule;
import lalahack.mod.modules.render.NoRenderModule;

@Mixin({AtmosphericFogModifier.class})
public class MixinAtmosphericFogEnvironment {
   @Inject(
      method = {"applyStartEndModifier"},
      at = {@At("TAIL")}
   )
   private void lalahack$noFog(FogData fogData, Camera camera, ClientWorld world, float value, RenderTickCounter renderTickCounter, CallbackInfo callbackInfo) {
      NoRenderModule noRenderModule = NoRenderModule.getNoRenderModule();
      if (noRenderModule != null && NoRenderModule.isSettingActive(noRenderModule.fogSetting)) {
         float value2 = 1.0E9F;
         fogData.environmentalStart = value2;
         fogData.environmentalEnd = value2;
         fogData.renderDistanceStart = value2;
         fogData.renderDistanceEnd = value2;
         fogData.skyEnd = value2;
         fogData.cloudEnd = value2;
      } else {
         AmbienceModule ambienceModule = AmbienceModule.INSTANCE;
         if (ambienceModule != null && ambienceModule.isEnabled() && (Boolean)ambienceModule.fogSetting.getValue()) {
            fogData.environmentalStart = ambienceModule.fogTerrainSetting.getValue() ? (Float)ambienceModule.terrainStartSetting.getValue() : fogData.environmentalStart;
            fogData.environmentalEnd = ambienceModule.fogTerrainSetting.getValue() ? (Float)ambienceModule.terrainStartSetting.getValue() + (Float)ambienceModule.terrainEndSetting.getValue() : fogData.environmentalEnd;
            fogData.skyEnd = ambienceModule.fogSkySetting.getValue() ? (Float)ambienceModule.skyStartSetting.getValue() + (Float)ambienceModule.skyEndSetting.getValue() : fogData.skyEnd;
         }
      }
   }
}
