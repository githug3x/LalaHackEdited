package lalahack.mod.gui.render;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.gl.GlBackend;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.SimpleFramebuffer;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.opengl.GL30C;
import lalahack.core.render.ShaderOverrideSession;
import lalahack.mod.render.state.GlStateSnapshot2;
import lalahack.util.domain.common.integration.IrisPipelineBridge;
import lalahack.util.render.graphics.GlStateHelper;

public final class IrisSkyRenderer implements AutoCloseable {
   private SimpleFramebuffer framebuffer;
   private boolean flagValue;

   public boolean isIrisShaderActive() {
      try {
         return IrisPipelineBridge.isShaderPackActive();
      } catch (ReflectiveOperationException reflectiveOperationException) {
         this.logErrorOnce(reflectiveOperationException);
         return false;
      }
   }

   public boolean renderWithOverrides(Matrix4f matrix, Runnable action) {
      Framebuffer framebuffer2 = MinecraftClient.getInstance().getFramebuffer();
      GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride;
      GpuTextureView gpuTextureView2 = RenderSystem.outputDepthTextureOverride;
      Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
      matrix4fStack.pushMatrix();

      boolean flag;
      try (
         GlStateSnapshot2 glStateSnapshot2 = new GlStateSnapshot2();
         ShaderOverrideSession shaderOverrideSession = IrisPipelineBridge.beginShaderOverride();
      ) {
         if (IrisPipelineBridge.isDeferredActive()) {
            return true;
         }

         if (this.framebuffer == null) {
            this.framebuffer = new SimpleFramebuffer("lalahack iris sky", framebuffer2.textureWidth, framebuffer2.textureHeight, true);
         } else if (this.framebuffer.textureWidth != framebuffer2.textureWidth || this.framebuffer.textureHeight != framebuffer2.textureHeight) {
            this.framebuffer.resize(framebuffer2.textureWidth, framebuffer2.textureHeight);
         }

         RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(this.framebuffer.getColorAttachment(), 0, this.framebuffer.getDepthAttachment(), 1.0);
         RenderSystem.outputColorTextureOverride = this.framebuffer.getColorAttachmentView();
         RenderSystem.outputDepthTextureOverride = this.framebuffer.getDepthAttachmentView();
         matrix4fStack.set(matrix).setTranslation(0.0F, 0.0F, 0.0F);
         action.run();
         if (IrisPipelineBridge.isOverrideActive()) {
            if (GL30C.glCheckFramebufferStatus(36009) != 36053) {
               throw new IllegalStateException("Incomplete Iris sky destination");
            }

            int drawFramebuffer = GL30C.glGetInteger(36006);
            GlTexture glTexture = (GlTexture)this.framebuffer.getColorAttachment();
            GlTexture glTexture2 = (GlTexture)this.framebuffer.getDepthAttachment();
            int index = glTexture.getOrCreateFramebuffer(((GlBackend)RenderSystem.getDevice()).getBufferManager(), glTexture2);
            GlStateManager._glBindFramebuffer(36009, drawFramebuffer);
            GlStateManager._glBindFramebuffer(36008, index);
            GlStateHelper._disableScissorTest();
            GL30C.glBlitFramebuffer(0, 0, framebuffer2.textureWidth, framebuffer2.textureHeight, 0, 0, framebuffer2.textureWidth, framebuffer2.textureHeight, 16384, 9728);
            this.flagValue = false;
            return true;
         }

         flag = false;
      } catch (RuntimeException | ReflectiveOperationException reflectiveOperationException) {
         this.logErrorOnce(reflectiveOperationException);
         return false;
      } finally {
         RenderSystem.outputColorTextureOverride = gpuTextureView;
         RenderSystem.outputDepthTextureOverride = gpuTextureView2;
         matrix4fStack.popMatrix();
      }

      return flag;
   }

   public boolean renderSkyToIris(BlackHoleSkyRenderer blackHoleSkyRenderer, int index, int index2, int index3, Matrix4f matrix, Matrix4f matrix2, double value, double value2) {
      try {
         boolean flag;
         try (GlStateSnapshot2 glStateSnapshot2 = new GlStateSnapshot2()) {
            if (!IrisPipelineBridge.isOverrideActive()) {
               return false;
            }

            GlStateHelper._viewport(0, 0, index, index2);
            flag = blackHoleSkyRenderer.renderBlackHoleSky(index, index2, index3, matrix, matrix2, value, value2, true);
         }

         return flag;
      } catch (RuntimeException | ReflectiveOperationException reflectiveOperationException) {
         this.logErrorOnce(reflectiveOperationException);
         return false;
      }
   }

   private void logErrorOnce(Exception cause) {
      if (!this.flagValue) {
         this.flagValue = true;
         lalahack.LaLaHack.LOGGER.error("Could not render Ambience sky into Iris", cause);
      }
   }

   @Override
   public void close() {
      if (this.framebuffer != null) {
         this.framebuffer.delete();
      }

      this.framebuffer = null;
      this.flagValue = false;
   }
}
