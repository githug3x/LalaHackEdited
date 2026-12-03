package lalahack.mod.gui.render;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.client.gl.GlBackend;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.Resource;
import net.minecraft.client.gl.SimpleFramebuffer;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.system.MemoryUtil;
import lalahack.core.render.ShaderOverrideSession;
import lalahack.mod.modules.render.AmbienceModule;
import lalahack.mod.render.shaders.SkyFramebuffer;
import lalahack.mod.render.shaders.SkyShaderProgram;
import lalahack.mod.render.state.GlStateSnapshot2;
import lalahack.mod.settings.enums.combat.rotation.direction_policy.RotationSource;
import lalahack.util.domain.common.integration.IrisPipelineBridge;
import lalahack.util.render.effects.SkyboxStyle;
import lalahack.util.render.effects.SkyboxStyleSwitchMap;
import lalahack.util.render.graphics.GlStateHelper;

public final class PeakSkyRenderer implements AutoCloseable {
   private static SimpleFramebuffer framebuffer;
   private final Map<String, SkyShaderProgram> mapValue = new HashMap<>();
   private SimpleFramebuffer captureFramebuffer;
   private SkyFramebuffer skyFramebuffer;
   private SkyFramebuffer blurFramebuffer;
   private int countValue;
   private int captureHeight;
   private int fullscreenVao;
   private int noiseTexture;
   private SkyboxStyle skyboxStyle;
   private Object objectValue;
   private boolean flagValue;
   private long timeValue;
   private double ratio;
   private double realTimeSeconds;

   public void applySkyboxStyle(AmbienceModule ambienceModule, Object object) {
      SkyboxStyle skyboxStyle2 = ambienceModule != null && ambienceModule.isEnabled() && ambienceModule.isSkyActive() ? (SkyboxStyle)ambienceModule.newSkyStyleSetting.getValue() : null;
      if (skyboxStyle2 != this.skyboxStyle || object != this.objectValue) {
         this.close();
         this.skyboxStyle = skyboxStyle2;
         this.objectValue = object;
      }
   }

   public boolean isSkyboxActive() {
      return this.skyboxStyle != null && !this.flagValue;
   }

   public static SimpleFramebuffer getFramebuffer() {
      return framebuffer;
   }

   public void handleRenderFailure(RuntimeException runtimeException) {
      if (!this.flagValue) {
         lalahack.LaLaHack.LOGGER.error("Could not render Ambience New/{}; using vanilla sky", this.skyboxStyle, runtimeException);
      }

      this.closeAll();
      this.flagValue = true;
   }

   public void renderSky(AmbienceModule ambienceModule, Matrix4f matrix, Matrix4f matrix2, Runnable action) {
      MinecraftClient client = MinecraftClient.getInstance();
      Framebuffer framebuffer3 = client.getFramebuffer();
      GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride;
      GpuTextureView gpuTextureView2 = RenderSystem.outputDepthTextureOverride;
      GlTexture glTexture = (GlTexture)(gpuTextureView == null ? framebuffer3.getColorAttachment() : gpuTextureView.texture());
      GlTexture glTexture2 = (GlTexture)(gpuTextureView2 == null ? framebuffer3.getDepthAttachment() : gpuTextureView2.texture());
      if (glTexture != null && framebuffer3.textureWidth >= 1 && framebuffer3.textureHeight >= 1) {
         try (GlStateSnapshot2 glStateSnapshot2 = new GlStateSnapshot2()) {
            int index = glTexture.getOrCreateFramebuffer(((GlBackend)RenderSystem.getDevice()).getBufferManager(), glTexture2);
            int index2 = framebuffer3.textureWidth;
            int index3 = framebuffer3.textureHeight;
            if (this.fullscreenVao == 0) {
               this.fullscreenVao = GL33C.glGenVertexArrays();
            }

            this.tickTime((Float)ambienceModule.newSkySpeedSetting.getValue());
            if (this.skyboxStyle == SkyboxStyle.Nebula) {
               SkyShaderProgram skyShaderProgram = this.getProgram("nebula");
               if (this.noiseTexture == 0) {
                  this.loadNebulaTexture();
               }

               this.bindFramebufferAndViewport(index, index2, index3);
               skyShaderProgram.use();
               GlStateHelper.bindTexture(this.noiseTexture, 0);
               skyShaderProgram._glUniform1i("Panorama", 0);
               skyShaderProgram.setUniformMatrix4f("InverseProjection", new Matrix4f(matrix2).invert());
               skyShaderProgram.setUniformMatrix4f("InverseView", new Matrix4f(matrix).setTranslation(0.0F, 0.0F, 0.0F).invert());
               skyShaderProgram.glUniform1f("Brightness", (double)((Float)ambienceModule.nebulaBrightnessSetting.getValue()).floatValue());
               skyShaderProgram.glUniform1f("Rotation", Math.toRadians((double)((Float)ambienceModule.nebulaRotationSetting.getValue()).floatValue()));
               this.glDrawArrays();
               return;
            }

            this.resizeFramebuffers(index2, index3);
            RenderSystem.getDevice()
               .createCommandEncoder()
               .clearColorAndDepthTextures(this.captureFramebuffer.getColorAttachment(), -16777216, this.captureFramebuffer.getDepthAttachment(), 1.0);
            SimpleFramebuffer simpleFramebuffer = framebuffer;

            try (ShaderOverrideSession shaderOverrideSession = IrisPipelineBridge.beginShaderOverride()) {
               framebuffer = this.captureFramebuffer;
               RenderSystem.outputColorTextureOverride = this.captureFramebuffer.getColorAttachmentView();
               RenderSystem.outputDepthTextureOverride = this.captureFramebuffer.getDepthAttachmentView();
               action.run();
            } catch (ReflectiveOperationException reflectiveOperationException) {
               throw new IllegalStateException("Could not isolate sky capture", reflectiveOperationException);
            } finally {
               framebuffer = simpleFramebuffer;
               RenderSystem.outputColorTextureOverride = gpuTextureView;
               RenderSystem.outputDepthTextureOverride = gpuTextureView2;
            }
            String text = switch (SkyboxStyleSwitchMap.intArray[this.skyboxStyle.ordinal()]) {
               case 1 -> "cine";
               case 2 -> "aurora";
               case 3 -> "black_hole";
               case 4 -> "dusk_sky";
               case 5 -> "local";
               default -> throw new IllegalStateException("Unexpected sky mode " + this.skyboxStyle);
            };
            SkyShaderProgram skyShaderProgram2 = this.getProgram(text);
            this.skyFramebuffer.bindViewport(index2, index3);
            this.applySkyRenderState();
            skyShaderProgram2.use();
            GlStateHelper.bindTexture(((GlTexture)this.captureFramebuffer.getColorAttachment()).getGlId(), 0);
            GL33C.glBindSampler(0, 0);
            this.renderSkyWithProgram(skyShaderProgram2, ambienceModule, matrix, matrix2, index2, index3);
            this.glDrawArrays();
            if (this.skyboxStyle == SkyboxStyle.Cine || this.skyboxStyle == SkyboxStyle.Aurora || this.skyboxStyle == SkyboxStyle.Local) {
               if (this.blurFramebuffer == null) {
                  this.blurFramebuffer = new SkyFramebuffer(index2, index3, 32856);
               }

               this.blitSkyFramebuffer("bloom_blur_h", this.skyFramebuffer, this.blurFramebuffer, 8);
               this.blitSkyFramebuffer("bloom_blur_v", this.blurFramebuffer, this.skyFramebuffer, 8);
               this.blitSkyFramebuffer("bloom_blur_h", this.skyFramebuffer, this.blurFramebuffer, 4);
               this.blitSkyFramebuffer("bloom_blur_v", this.blurFramebuffer, this.skyFramebuffer, 4);
            }

            this.bindFramebufferAndViewport(index, index2, index3);
            SkyShaderProgram skyShaderProgram3 = this.getProgram("copy");
            skyShaderProgram3.use();
            skyShaderProgram3._glUniform1i("DiffuseSampler", 0);
            GlStateHelper.bindTexture(this.skyFramebuffer.getCountValue2(), 0);
            this.glDrawArrays();
         }
      } else {
         throw new IllegalStateException("No sky output target");
      }
   }

   private void renderSkyWithProgram(SkyShaderProgram skyShaderProgram, AmbienceModule ambienceModule, Matrix4f matrix, Matrix4f matrix2, int index, int index2) {
      Color color = (Color)ambienceModule.newSkyColorSetting.getValue();
      Color color2 = (Color)ambienceModule.newSkyBackgroundSetting.getValue();
      double value = (double)color.getRed() / 255.0;
      double value2 = (double)color.getGreen() / 255.0;
      double value3 = (double)color.getBlue() / 255.0;
      double value4 = (double)color.getAlpha() / 255.0;
      Matrix4f matrix3 = new Matrix4f(matrix).setTranslation(0.0F, 0.0F, 0.0F).invert();
      Vector3f vec = matrix3.transformDirection(new Vector3f(0.0F, 0.0F, -1.0F)).normalize();
      Vector3f vec2 = matrix3.transformDirection(new Vector3f(0.0F, 1.0F, 0.0F)).normalize();
      Vector3f vec3 = matrix3.transformDirection(new Vector3f(-1.0F, 0.0F, 0.0F)).normalize();
      skyShaderProgram._glUniform1i("DiffuseSampler", 0);
      skyShaderProgram.glUniform2f("u_Resolution", (double)index, (double)index2);
      skyShaderProgram.glUniform2f("resolution", (double)index, (double)index2);
      skyShaderProgram.glUniform1f("u_Time", this.ratio);
      skyShaderProgram.glUniform1f("time", this.ratio);
      skyShaderProgram.glUniform1f("u_RealTime", this.realTimeSeconds);
      skyShaderProgram.glUniform1f("mixFactor", value4);
      skyShaderProgram.glUniform1f("u_Mix", value4);
      skyShaderProgram.glUniform4f("u_Color", value, value2, value3, 1.0);
      skyShaderProgram.glUniform3f("color", value, value2, value3);
      skyShaderProgram.glUniform3f("u_Tint", value, value2, value3);
      skyShaderProgram.glUniform4f(
         "u_BackgroundColor", (double)color2.getRed() / 255.0, (double)color2.getGreen() / 255.0, (double)color2.getBlue() / 255.0, (double)color2.getAlpha() / 255.0
      );
      skyShaderProgram.glUniform1f("u_Scale", 1.0);
      skyShaderProgram.glUniform1f("u_SkyMode", 1.0);
      skyShaderProgram.glUniform2f("u_Mouse", 0.0, 0.0);
      skyShaderProgram.glUniform1f("u_Fixed", ambienceModule.localSkyModeSetting.getValue() == RotationSource.Fixed ? 1.0 : 0.0);
      skyShaderProgram.glUniform3f("u_Forward", (double)vec.x, (double)vec.y, (double)vec.z);
      skyShaderProgram.glUniform3f("u_Up", (double)vec2.x, (double)vec2.y, (double)vec2.z);
      skyShaderProgram.glUniform3f("u_Left", (double)vec3.x, (double)vec3.y, (double)vec3.z);
      skyShaderProgram.glUniform1f("u_Focal", (double)Math.abs(matrix2.m11()));
      skyShaderProgram.glUniform1f("minAlpha", 0.0);
      skyShaderProgram.glUniform1f("radius", 1.0);
      skyShaderProgram.glUniform1f("quality", 1.0);
      skyShaderProgram.glUniform1f("divider", 1.0);
      skyShaderProgram.glUniform1f("maxSample", 1.0);
   }

   private void tickTime(float now) {
      long now2 = System.nanoTime();
      double value = this.timeValue == 0L ? 0.0 : Math.clamp((double)(now2 - this.timeValue) / 1.0E9, 0.0, 0.1);
      this.timeValue = now2;
      this.realTimeSeconds += value;
      this.ratio = this.ratio + value * (double)Math.clamp(now, 0.0F, 20.0F) * 0.8;
   }

   private void resizeFramebuffers(int index, int index2) {
      if (this.countValue != index || this.captureHeight != index2) {
         this.closeFramebuffers();
      }

      if (this.captureFramebuffer == null) {
         this.captureFramebuffer = new SimpleFramebuffer("lalahack peak sky mask", index, index2, true);
      }

      if (this.skyFramebuffer == null) {
         this.skyFramebuffer = new SkyFramebuffer(index, index2, 32856);
      }

      this.countValue = index;
      this.captureHeight = index2;
   }

   private SkyShaderProgram getProgram(String text) {
      return this.mapValue.computeIfAbsent(text, PeakSkyRenderer::loadSkyProgram);
   }

   private void blitSkyFramebuffer(String text, SkyFramebuffer skyFramebuffer3, SkyFramebuffer skyFramebuffer4, int index) {
      skyFramebuffer4.bindViewport(this.countValue, this.captureHeight);
      SkyShaderProgram skyShaderProgram = this.getProgram(text);
      skyShaderProgram.use();
      skyShaderProgram._glUniform1i("DiffuseSampler", 0);
      skyShaderProgram.glUniform2f("OutSize", (double)this.countValue, (double)this.captureHeight);
      skyShaderProgram.glUniform1f("BlurRadius", (double)index);
      GlStateHelper.bindTexture(skyFramebuffer3.getCountValue2(), 0);
      this.glDrawArrays();
   }

   private void bindFramebufferAndViewport(int index, int index2, int index3) {
      GlStateHelper._glBindFramebuffer(index);
      GlStateHelper._viewport(0, 0, index2, index3);
      if (GL33C.glCheckFramebufferStatus(36160) != 36053) {
         throw new IllegalStateException("Incomplete Peak sky destination");
      } else {
         this.applySkyRenderState();
      }
   }

   private void applySkyRenderState() {
      GlStateHelper._disableDepthTest();
      GlStateHelper._depthMask(false);
      GlStateHelper._disableBlend();
      GlStateHelper._disableCull();
      GlStateHelper._disableScissorTest();
      GlStateHelper._colorMask(true, true, true, true);
      GlStateHelper._glBindVertexArray(this.fullscreenVao);
      GL33C.glBindSampler(0, 0);
   }

   private void glDrawArrays() {
      GL33C.glDrawArrays(4, 0, 3);
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void loadNebulaTexture() {
      Identifier id = Identifier.of("lalahack", "textures/sky/peak/nebula_sn3636.jpg");

      try {
         try (InputStream stream = ((Resource)MinecraftClient.getInstance().getResourceManager().getResource(id).orElseThrow()).getInputStream()) {
            BufferedImage bufferedImage = ImageIO.read(stream);
            if (bufferedImage == null) {
               throw new IOException("Invalid nebula panorama");
            }

            int index = bufferedImage.getWidth();
            int index2 = bufferedImage.getHeight();
            int index3 = GL33C.glGetInteger(3379);
            if (index < 2 || index2 < 2 || index != index2 * 2 || (long)index * (long)index2 > 8388608L || index > index3 || index2 > index3) {
               throw new IOException("Invalid panorama dimensions: " + index + "x" + index2);
            }

            ByteBuffer byteBuffer = MemoryUtil.memAlloc(index * index2 * 4);
            int index4 = GL33C.glGetInteger(35055);
            int[] values = new int[]{3317, 3314, 3315, 3316};
            int[] values2 = new int[values.length];

            for (int i = 0; i < values.length; i++) {
               values2[i] = GL33C.glGetInteger(values[i]);
            }

            boolean flag = false /* VF: Semaphore variable */;

            try {
               flag = true;

               for (int j = 0; j < index2; j++) {
                  for (int k = 0; k < index; k++) {
                     int index5 = bufferedImage.getRGB(k, j);
                     byteBuffer.put((byte)(index5 >> 16)).put((byte)(index5 >> 8)).put((byte)index5).put((byte)-1);
                  }
               }

               byteBuffer.flip();
               GlStateManager._glBindBuffer(35052, 0);
               GL33C.glPixelStorei(3317, 1);

               for (int l = 1; l < values.length; l++) {
                  GL33C.glPixelStorei(values[l], 0);
               }

               this.noiseTexture = GlStateHelper.glGenTextures();
               GlStateHelper.bindTexture(this.noiseTexture, 0);
               GL33C.glTexParameteri(3553, 10241, 9729);
               GL33C.glTexParameteri(3553, 10240, 9729);
               GL33C.glTexParameteri(3553, 10242, 10497);
               GL33C.glTexParameteri(3553, 10243, 33071);
               GL33C.glTexParameteri(3553, 33085, 0);
               GL33C.glTexImage2D(3553, 0, 32856, index, index2, 0, 6408, 5121, byteBuffer);
               flag = false;
            } finally {
               if (flag) {
                  MemoryUtil.memFree(byteBuffer);
                  GlStateManager._glBindBuffer(35052, index4);

                  for (int m = 0; m < values.length; m++) {
                     GL33C.glPixelStorei(values[m], values2[m]);
                  }
               }
            }

            MemoryUtil.memFree(byteBuffer);
            GlStateManager._glBindBuffer(35052, index4);

            for (int n = 0; n < values.length; n++) {
               GL33C.glPixelStorei(values[n], values2[n]);
            }
         }
      } catch (IOException iOException) {
         throw new IllegalStateException("Could not load Peak nebula panorama", iOException);
      }
   }

   private void closeFramebuffers() {
      if (this.captureFramebuffer != null) {
         this.captureFramebuffer.delete();
      }

      if (this.skyFramebuffer != null) {
         this.skyFramebuffer.close();
      }

      if (this.blurFramebuffer != null) {
         this.blurFramebuffer.close();
      }

      this.captureFramebuffer = null;
      this.skyFramebuffer = this.blurFramebuffer = null;
      this.countValue = this.captureHeight = 0;
   }

   private void closeAll() {
      this.closeFramebuffers();

      for (SkyShaderProgram skyShaderProgram : this.mapValue.values()) {
         skyShaderProgram.close();
      }

      this.mapValue.clear();
      if (this.noiseTexture != 0) {
         GlStateHelper._deleteTexture(this.noiseTexture);
      }

      if (this.fullscreenVao != 0) {
         GL33C.glDeleteVertexArrays(this.fullscreenVao);
      }

      this.noiseTexture = this.fullscreenVao = 0;
   }

   @Override
   public void close() {
      this.closeAll();
      this.skyboxStyle = null;
      this.objectValue = null;
      this.flagValue = false;
      this.timeValue = 0L;
      this.ratio = this.realTimeSeconds = 0.0;
   }

   private static SkyShaderProgram loadSkyProgram(String text) {
      return new SkyShaderProgram("peak_sky/fullscreen.vsh", "peak_sky/" + text + ".fsh");
   }
}
