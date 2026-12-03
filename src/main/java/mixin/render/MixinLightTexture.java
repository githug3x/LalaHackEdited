package mixin.render;
import net.minecraft.client.gl.MappableRingBuffer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.render.LightmapTextureManager;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.awt.Color;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import lalahack.mod.gui.render.FullbrightLightmapRenderer;
import lalahack.mod.modules.render.FullbrightModule;
import lalahack.mod.modules.render.NoRenderModule;
import lalahack.mod.settings.enums.ui.Configurable;

@Mixin({LightmapTextureManager.class})
public class MixinLightTexture {
   @Shadow
   @Final
   private MappableRingBuffer buffer;
   @Shadow
   @Final
   private GpuTextureView glTextureView;

   @Inject(
      method = {"getDarkness"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$noDarkness(LivingEntity entity, float value, float value2, CallbackInfoReturnable callbackInfoReturnable) {
      NoRenderModule noRenderModule = NoRenderModule.getNoRenderModule();
      if (noRenderModule != null && NoRenderModule.isSettingActive(noRenderModule.darknessSetting)) {
         callbackInfoReturnable.setReturnValue(0.0F);
      }
   }

   @Inject(
      method = {"update"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$fullbright(float value, CallbackInfo callbackInfo) {
      if (FullbrightModule.isFullbrightActive() || Configurable.isNotInGame()) {
         FullbrightLightmapRenderer.updateLightmapTargets(this.buffer, this.glTextureView);
         Color color = Configurable.isNotInGame() ? FullbrightModule.getFullbrightColor() : Color.WHITE;
         FullbrightLightmapRenderer.updateLightmapColor(color);
         callbackInfo.cancel();
      }
   }
}
