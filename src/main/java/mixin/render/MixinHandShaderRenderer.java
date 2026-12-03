package mixin.render;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.item.HeldItemRenderer;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import lalahack.LaLaHack;
import lalahack.core.render.ShaderOverrideSession;
import lalahack.mod.modules.render.ShaderModule;
import lalahack.util.domain.common.integration.IrisPipelineBridge;

@Mixin({HeldItemRenderer.class})
public abstract class MixinHandShaderRenderer {
   @Unique
   private boolean lalahack$handMaskFailureLogged;

   @WrapMethod(
      method = {"renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"}
   )
   private void lalahack$renderShaderHands(float value, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, ClientPlayerEntity clientPlayerEntity, int index, Operation operation) {
      ShaderModule shaderModule = ShaderModule.getShaderModule();
      boolean flag = shaderModule != null && shaderModule.isEnabled() && (Boolean)shaderModule.handsSetting.getValue() && LaLaHack.renderShaderManager != null;
      MatrixStack matrices2 = null;
      if (flag) {
         matrices2 = new MatrixStack();
         matrices2.peek().copy(matrices.peek());
      }

      operation.call(new Object[]{value, matrices, orderedRenderCommandQueue, clientPlayerEntity, index});
      if (flag && shaderModule.isEnabled() && (Boolean)shaderModule.handsSetting.getValue()) {
         Framebuffer framebuffer = LaLaHack.renderShaderManager.getFramebuffer();
         GpuTextureView gpuTextureView = framebuffer == null ? null : framebuffer.getColorAttachmentView();
         GpuTextureView gpuTextureView2 = framebuffer != null && framebuffer.useDepthAttachment ? framebuffer.getDepthAttachmentView() : null;
         if (gpuTextureView != null && (!framebuffer.useDepthAttachment || gpuTextureView2 != null)) {
            GpuTextureView gpuTextureView3 = RenderSystem.outputColorTextureOverride;
            GpuTextureView gpuTextureView4 = RenderSystem.outputDepthTextureOverride;

            try (ShaderOverrideSession shaderOverrideSession = IrisPipelineBridge.beginShaderOverride()) {
               try {
                  RenderSystem.outputColorTextureOverride = gpuTextureView;
                  RenderSystem.outputDepthTextureOverride = gpuTextureView2;
                  operation.call(new Object[]{value, matrices2, orderedRenderCommandQueue, clientPlayerEntity, index});
                  LaLaHack.renderShaderManager.setFlagValue();
               } finally {
                  RenderSystem.outputColorTextureOverride = gpuTextureView3;
                  RenderSystem.outputDepthTextureOverride = gpuTextureView4;
               }

               this.lalahack$handMaskFailureLogged = false;
            } catch (Throwable cause) {
               if (!this.lalahack$handMaskFailureLogged) {
                  this.lalahack$handMaskFailureLogged = true;
                  LaLaHack.LOGGER.error("Failed to render the Earthhack hand shader mask", cause);
               }
            }
         }
      }
   }
}
