package mixin.render;
import net.minecraft.item.ItemStack;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.LaLaHack;
import lalahack.mod.gui.render.IrisChamsRenderer;
import lalahack.mod.modules.render.NoRenderModule;
import lalahack.util.domain.common.integration.NametagRenderBridge;

@Mixin({GameRenderer.class})
public class MixinGameRenderer {
   @Inject(
      method = {"renderWorld"},
      at = {@At("HEAD")}
   )
   private void lalahack$prepareHandMask(CallbackInfo callbackInfo) {
      IrisChamsRenderer.ensureChamsBuffers();
      NametagRenderBridge.beginFrame();
      if (LaLaHack.renderShaderManager != null) {
         LaLaHack.renderShaderManager.renderHandMaskPass();
      }
   }

   @Inject(
      method = {"renderWorld"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/WorldRenderer;render(Lnet/minecraft/client/util/memory/ObjectAllocator;Lnet/minecraft/client/render/RenderTickCounter;ZLnet/minecraft/client/render/Camera;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V",
         shift = Shift.AFTER
      )}
   )
   private void lalahack$renderChamsAfterWorld(CallbackInfo callbackInfo) {
      IrisChamsRenderer.flushChamsBuffer();
      NametagRenderBridge.endFrame();
   }

   @Inject(
      method = {"tiltViewWhenHurt"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$noHurtCam(MatrixStack matrices, float value, CallbackInfo callbackInfo) {
      NoRenderModule noRenderModule = NoRenderModule.getNoRenderModule();
      if (noRenderModule != null && NoRenderModule.isSettingActive(noRenderModule.hurtCamSetting)) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"showFloatingItem"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$noTotem(ItemStack stack, CallbackInfo callbackInfo) {
      NoRenderModule noRenderModule = NoRenderModule.getNoRenderModule();
      if (noRenderModule != null && NoRenderModule.isSettingActive(noRenderModule.totemSetting)) {
         callbackInfo.cancel();
      }
   }
}
