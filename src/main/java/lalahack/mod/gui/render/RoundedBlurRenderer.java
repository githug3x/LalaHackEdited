package lalahack.mod.gui.render;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Map;
import net.minecraft.client.util.Window;
import net.minecraft.client.gl.GlBackend;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL14C;
import org.lwjgl.opengl.GL30C;
import lalahack.mod.gui.clickgui.ScreenQuadRenderer;
import lalahack.mod.render.geometry.RoundedRect;
import lalahack.mod.render.shaders.LhShaderProgram;
import lalahack.util.misc.render.BlurFramebuffer;
import lalahack.util.render.effects.BlurTargetCache;
import lalahack.util.render.graphics.BlurFramebufferPair;
import lalahack.util.render.graphics.GlRenderUtil;

public final class RoundedBlurRenderer {
   private static final MinecraftClient constantValue = MinecraftClient.getInstance();
   private static LhShaderProgram shaderProgram;
   private static LhShaderProgram passthroughProgram;
   private static LhShaderProgram screenPassthroughProgram;
   private static LhShaderProgram roundedPanelProgram;
   private static LhShaderProgram roundedPanelCornersProgram;
   private static LhShaderProgram bloomMaskProgram;
   private static LhShaderProgram bloomCompositeProgram;
   private static BlurFramebuffer blurFramebuffer;
   private static BlurFramebuffer halfResFramebuffer;
   private static BlurFramebufferPair blurFramebufferPair;
   private static final Map<Integer, BlurFramebufferPair> mapValue = new BlurTargetCache(8, 0.75F, true);
   private static long timeValue = -1L;
   private static long cacheGeneration;

   private RoundedBlurRenderer() {
   }

   public static void invalidateBlurCache() {
      cacheGeneration++;
   }

   public static void drawBlurredRectDefault(DrawContext context, int index, int index2, int index3, int index4, int index5, int index6) {
      drawBlurredRect(context, index, index2, index3, index4, index5, index6, 1.0F);
   }

   public static void drawBlurredRect(DrawContext context, int index, int index2, int index3, int index4, int index5, int index6, float value) {
      boolean flag = false;
      if (index4 > 1 && index5 > 1) {
         value = Math.max(0.0F, Math.min(1.0F, value));
         if (value <= 0.0F) {
            context.fill(index2, index3, index2 + index4, index3 + index5, index6);
         } else {
            flag = false;

            try {
               context.drawDeferredElements();
               initBlurResources();
               int index7 = getColorAttachment();
               if (index7 == 0) {
                  context.fill(index2, index3, index2 + index4, index3 + index5, index6);
                  return;
               }

               BlurFramebuffer blurFramebuffer = acquireBlurPair(index7, index).secondaryFramebuffer;
               bindFramebuffer(index7, constantValue.getWindow().getFramebufferWidth(), constantValue.getWindow().getFramebufferHeight());
               blitBlurQuad(index2, index3, index4, index5, value, blurFramebuffer.textureId);
               context.fill(index2, index3, index2 + index4, index3 + index5, index6);
            } catch (Throwable cause) {
               bindFramebuffer(getColorAttachmentOrZero(), constantValue.getWindow().getFramebufferWidth(), constantValue.getWindow().getFramebufferHeight());
               context.fill(index2, index3, index2 + index4, index3 + index5, index6);
            }
         }
      }
   }

   public static void drawRoundedBlurRect(DrawContext context, int index, float value, float value2, float value3, float value4, float value5, int index2) {
      if (!(value3 <= 1.0F) && !(value4 <= 1.0F)) {
         try {
            context.drawDeferredElements();
            initBlurResources();
            if (roundedPanelProgram == null) {
               roundedPanelProgram = new LhShaderProgram("passthrough.vert", "rounded_panel.frag");
            }

            int index3 = getColorAttachment();
            if (index3 == 0) {
               RoundedRectRenderer.drawRoundedRect(context, value, value2, value3, value4, value5, index2);
               return;
            }

            BlurFramebuffer blurFramebuffer = acquireBlurPair(index3, index).secondaryFramebuffer;
            bindFramebuffer(index3, constantValue.getWindow().getFramebufferWidth(), constantValue.getWindow().getFramebufferHeight());
            blitRoundedBlurQuad(value, value2, value3, value4, value5, index2, blurFramebuffer.textureId);
         } catch (Throwable cause) {
            bindFramebuffer(getColorAttachmentOrZero(), constantValue.getWindow().getFramebufferWidth(), constantValue.getWindow().getFramebufferHeight());
            RoundedRectRenderer.drawRoundedRect(context, value, value2, value3, value4, value5, index2);
         }
      }
   }

   public static void drawRoundedBlurPanel(
      DrawContext context, int index, float value, float value2, float value3, float value4, float value5, float value6, float value7, float value8, int index2
   ) {
      if (!(value3 <= 1.0F) && !(value4 <= 1.0F)) {
         try {
            context.drawDeferredElements();
            initBlurResources();
            if (roundedPanelCornersProgram == null) {
               roundedPanelCornersProgram = new LhShaderProgram("passthrough.vert", "rounded_panel_corners.frag");
            }

            int index3 = getColorAttachment();
            if (index3 == 0) {
               RoundedRectRenderer.drawRoundedRect(context, value, value2, value3, value4, value5, index2);
               return;
            }

            BlurFramebuffer blurFramebuffer = acquireBlurPair(index3, index).secondaryFramebuffer;
            bindFramebuffer(index3, constantValue.getWindow().getFramebufferWidth(), constantValue.getWindow().getFramebufferHeight());
            blitRoundedCornersQuad(value, value2, value3, value4, value5, value6, value7, value8, index2, blurFramebuffer.textureId);
         } catch (Throwable cause) {
            bindFramebuffer(getColorAttachmentOrZero(), constantValue.getWindow().getFramebufferWidth(), constantValue.getWindow().getFramebufferHeight());
            RoundedRectRenderer.drawRoundedRect(context, value, value2, value3, value4, value5, index2);
         }
      }
   }

   public static void drawBloomRects(DrawContext context, int index, int index2, List<RoundedRect> list) {
      if (list != null && !list.isEmpty() && index2 >>> 24 != 0) {
         try {
            context.drawDeferredElements();
            initBlurResources();
            initBloomResources();
            Window window = constantValue.getWindow();
            int index3 = Math.max(1, window.getFramebufferWidth() / 2);
            int index4 = Math.max(1, window.getFramebufferHeight() / 2);
            if (halfResFramebuffer.width != index3 || halfResFramebuffer.height != index4) {
               halfResFramebuffer.destroy();
               blurFramebufferPair.destroy();
            }

            halfResFramebuffer.bind();
            halfResFramebuffer._viewport();
            GlStateManager._disableDepthTest();
            GlStateManager._disableBlend();
            GL11C.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
            GL11C.glClear(16384);
            float value = (float)halfResFramebuffer.width / (float)window.getScaledWidth();
            float value2 = (float)halfResFramebuffer.height / (float)window.getScaledHeight();
            bloomMaskProgram._glUseProgram();

            for (RoundedRect roundedRect : list) {
               float value3 = roundedRect.getAmount() * value;
               float value4 = roundedRect.getAmount2() * value2;
               float value5 = roundedRect.getAmount3() * value;
               float value6 = roundedRect.getAmount4() * value2;
               float value7 = Math.min(roundedRect.getAmount3(), roundedRect.getAmount4()) * 0.5F;
               bloomMaskProgram.glUniform2f("uCenter", (double)(value3 + value5 * 0.5F), (double)((float)halfResFramebuffer.height - (value4 + value6 * 0.5F)));
               bloomMaskProgram.glUniform2f("uHalfSize", (double)(value5 * 0.5F), (double)(value6 * 0.5F));
               bloomMaskProgram.glUniform4f(
                  "uRadii",
                  (double)(Math.max(0.0F, Math.min(roundedRect.getAmount6(), value7)) * value),
                  (double)(Math.max(0.0F, Math.min(roundedRect.getAmount7(), value7)) * value),
                  (double)(Math.max(0.0F, Math.min(roundedRect.getAmount5(), value7)) * value),
                  (double)(Math.max(0.0F, Math.min(roundedRect.getAmount8(), value7)) * value)
               );
               ScreenQuadRenderer.submitQuad(value3, value4, value5, value6, (float)halfResFramebuffer.width, (float)halfResFramebuffer.height);
            }

            GlStateManager._glUseProgram(0);
            int index5 = Math.max(2, Math.min(6, index / 3));
            renderBlur(blurFramebufferPair.secondaryFramebuffer, halfResFramebuffer.textureId, halfResFramebuffer.width, halfResFramebuffer.height, 1.0F);

            for (int i = 0; i < index5; i++) {
               float value8 = (float)i + 1.5F;
               renderBlur(blurFramebufferPair.blurFramebuffer, blurFramebufferPair.secondaryFramebuffer.textureId, blurFramebufferPair.secondaryFramebuffer.width, blurFramebufferPair.secondaryFramebuffer.height, value8);
               renderBlur(blurFramebufferPair.secondaryFramebuffer, blurFramebufferPair.blurFramebuffer.textureId, blurFramebufferPair.blurFramebuffer.width, blurFramebufferPair.blurFramebuffer.height, value8);
            }

            renderBlur(blurFramebufferPair.secondaryFramebuffer, blurFramebufferPair.blurFramebuffer.textureId, blurFramebufferPair.blurFramebuffer.width, blurFramebufferPair.blurFramebuffer.height, 1.0F);
            GlStateManager._glUseProgram(0);
            bindFramebuffer(getColorAttachment(), window.getFramebufferWidth(), window.getFramebufferHeight());
            GlStateManager._disableDepthTest();
            GlStateManager._enableBlend();
            GlStateManager._blendFuncSeparate(1, 771, 1, 771);
            bloomCompositeProgram._glUseProgram();
            GlRenderUtil.bindTexture(blurFramebufferPair.secondaryFramebuffer.textureId, 0);
            GlRenderUtil.bindTexture(halfResFramebuffer.textureId, 1);
            bloomCompositeProgram._glUniform1i("uTexture", 0);
            bloomCompositeProgram._glUniform1i("uOcclusion", 1);
            bloomCompositeProgram.glUniform4f(
               "uColor",
               (double)(index2 >> 16 & 0xFF) / 255.0,
               (double)(index2 >> 8 & 0xFF) / 255.0,
               (double)(index2 & 0xFF) / 255.0,
               (double)(index2 >>> 24 & 0xFF) / 255.0
            );
            ScreenQuadRenderer.drawQuad();
            ScreenQuadRenderer.endQuad();
            ScreenQuadRenderer.beginQuad();
            GlStateManager._glUseProgram(0);
            GlStateManager._enableBlend();
            GlStateManager._blendFuncSeparate(770, 771, 1, 771);
         } catch (Throwable cause) {
            bindFramebuffer(getColorAttachmentOrZero(), constantValue.getWindow().getFramebufferWidth(), constantValue.getWindow().getFramebufferHeight());
         }
      }
   }

   private static void initBloomResources() {
      if (bloomMaskProgram == null) {
         bloomMaskProgram = new LhShaderProgram("passthrough.vert", "bloom_mask.frag");
         bloomCompositeProgram = new LhShaderProgram("passthrough.vert", "bloom_composite.frag");
         halfResFramebuffer = new BlurFramebuffer(0.5);
         blurFramebufferPair = new BlurFramebufferPair();
      }
   }

   private static void blitRoundedBlurQuad(float value, float value2, float value3, float value4, float value5, int index, int index2) {
      Window window = constantValue.getWindow();
      float value6 = (float)window.getFramebufferWidth() / (float)window.getScaledWidth();
      float value7 = (float)window.getFramebufferHeight() / (float)window.getScaledHeight();
      float value8 = value * value6;
      float value9 = value2 * value7;
      float value10 = value3 * value6;
      float value11 = value4 * value7;
      float value12 = Math.max(0.0F, Math.min(value5, Math.min(value3, value4) * 0.5F));
      GlStateManager._disableDepthTest();
      GlStateManager._enableBlend();
      GlStateManager._blendFuncSeparate(770, 771, 1, 771);
      roundedPanelProgram._glUseProgram();
      GlRenderUtil.bindTexture(index2, 0);
      roundedPanelProgram._glUniform1i("uTexture", 0);
      roundedPanelProgram.glUniform2f("uCenter", (double)(value8 + value10 * 0.5F), (double)((float)window.getFramebufferHeight() - (value9 + value11 * 0.5F)));
      roundedPanelProgram.glUniform2f("uHalfSize", (double)(value10 * 0.5F), (double)(value11 * 0.5F));
      roundedPanelProgram.glUniform1f("uRadius", (double)(value12 * value6));
      roundedPanelProgram.glUniform4f(
         "uTint", (double)(index >> 16 & 0xFF) / 255.0, (double)(index >> 8 & 0xFF) / 255.0, (double)(index & 0xFF) / 255.0, (double)(index >>> 24 & 0xFF) / 255.0
      );
      ScreenQuadRenderer.submitQuad(value8, value9, value10, value11, (float)window.getFramebufferWidth(), (float)window.getFramebufferHeight());
      GlStateManager._glUseProgram(0);
      GlStateManager._enableBlend();
   }

   private static void blitRoundedCornersQuad(float value, float value2, float value3, float value4, float value5, float value6, float value7, float value8, int index, int index2) {
      Window window = constantValue.getWindow();
      float value9 = (float)window.getFramebufferWidth() / (float)window.getScaledWidth();
      float value10 = (float)window.getFramebufferHeight() / (float)window.getScaledHeight();
      float value11 = value * value9;
      float value12 = value2 * value10;
      float value13 = value3 * value9;
      float value14 = value4 * value10;
      float value15 = Math.min(value3, value4) * 0.5F;
      GlStateManager._disableDepthTest();
      GlStateManager._enableBlend();
      GlStateManager._blendFuncSeparate(770, 771, 1, 771);
      roundedPanelCornersProgram._glUseProgram();
      GlRenderUtil.bindTexture(index2, 0);
      roundedPanelCornersProgram._glUniform1i("uTexture", 0);
      roundedPanelCornersProgram.glUniform2f("uCenter", (double)(value11 + value13 * 0.5F), (double)((float)window.getFramebufferHeight() - (value12 + value14 * 0.5F)));
      roundedPanelCornersProgram.glUniform2f("uHalfSize", (double)(value13 * 0.5F), (double)(value14 * 0.5F));
      roundedPanelCornersProgram.glUniform4f(
         "uRadii",
         (double)(Math.max(0.0F, Math.min(value6, value15)) * value9),
         (double)(Math.max(0.0F, Math.min(value7, value15)) * value9),
         (double)(Math.max(0.0F, Math.min(value5, value15)) * value9),
         (double)(Math.max(0.0F, Math.min(value8, value15)) * value9)
      );
      roundedPanelCornersProgram.glUniform4f(
         "uTint", (double)(index >> 16 & 0xFF) / 255.0, (double)(index >> 8 & 0xFF) / 255.0, (double)(index & 0xFF) / 255.0, (double)(index >>> 24 & 0xFF) / 255.0
      );
      ScreenQuadRenderer.submitQuad(value11, value12, value13, value14, (float)window.getFramebufferWidth(), (float)window.getFramebufferHeight());
      GlStateManager._glUseProgram(0);
      GlStateManager._enableBlend();
   }

   public static void releaseAllResources() {
      if (blurFramebuffer != null) {
         blurFramebuffer.destroy();
      }

      for (BlurFramebufferPair blurFramebufferPair2 : mapValue.values()) {
         blurFramebufferPair2.destroy();
      }

      if (halfResFramebuffer != null) {
         halfResFramebuffer.destroy();
      }

      if (blurFramebufferPair != null) {
         blurFramebufferPair.destroy();
      }

      timeValue = -1L;
   }

   private static void initBlurResources() {
      if (shaderProgram == null) {
         shaderProgram = new LhShaderProgram("passthrough.vert", "kawase_blur.frag");
         passthroughProgram = new LhShaderProgram("passthrough.vert", "passthrough.frag");
         screenPassthroughProgram = new LhShaderProgram("passthrough.vert", "screen_passthrough.frag");
         blurFramebuffer = new BlurFramebuffer(1.0);
      }
   }

   private static BlurFramebufferPair acquireBlurPair(int index, int index2) {
      Window window = constantValue.getWindow();
      if (blurFramebuffer.width != window.getFramebufferWidth() || blurFramebuffer.height != window.getFramebufferHeight()) {
         blurFramebuffer.destroy();
      }

      if (timeValue != cacheGeneration) {
         timeValue = cacheGeneration;
         int index3 = getColorAttachmentTextureId();
         if (index3 > 0) {
            blitTextureToTarget(index3, blurFramebuffer);
         } else {
            blitFramebufferToTarget(index, blurFramebuffer);
         }
      }

      BlurFramebufferPair blurFramebufferPair = mapValue.computeIfAbsent(index2, RoundedBlurRenderer::createFramebufferPair);
      if (blurFramebufferPair.timeValue == cacheGeneration) {
         return blurFramebufferPair;
      } else {
         blurFramebufferPair.timeValue = cacheGeneration;
         if (blurFramebufferPair.blurFramebuffer.width != Math.max(1, window.getFramebufferWidth() / 2) || blurFramebufferPair.blurFramebuffer.height != Math.max(1, window.getFramebufferHeight() / 2)) {
            blurFramebufferPair.destroy();
         }

         int index4 = Math.max(2, Math.min(6, index2 / 3));
         renderBlur(blurFramebufferPair.secondaryFramebuffer, blurFramebuffer.textureId, blurFramebuffer.width, blurFramebuffer.height, 1.0F);

         for (int i = 0; i < index4; i++) {
            float value = (float)i + 1.5F;
            renderBlur(blurFramebufferPair.blurFramebuffer, blurFramebufferPair.secondaryFramebuffer.textureId, blurFramebufferPair.secondaryFramebuffer.width, blurFramebufferPair.secondaryFramebuffer.height, value);
            renderBlur(blurFramebufferPair.secondaryFramebuffer, blurFramebufferPair.blurFramebuffer.textureId, blurFramebufferPair.blurFramebuffer.width, blurFramebufferPair.blurFramebuffer.height, value);
         }

         renderBlur(blurFramebufferPair.secondaryFramebuffer, blurFramebufferPair.blurFramebuffer.textureId, blurFramebufferPair.blurFramebuffer.width, blurFramebufferPair.blurFramebuffer.height, 1.0F);
         GlStateManager._glUseProgram(0);
         return blurFramebufferPair;
      }
   }

   private static void blitTextureToTarget(int index, BlurFramebuffer blurFramebuffer) {
      blurFramebuffer.bind();
      blurFramebuffer._viewport();
      GlStateManager._disableDepthTest();
      GlStateManager._disableBlend();
      passthroughProgram._glUseProgram();
      GlRenderUtil.bindTexture(index, 0);
      passthroughProgram._glUniform1i("uTexture", 0);
      ScreenQuadRenderer.drawQuad();
      ScreenQuadRenderer.endQuad();
      ScreenQuadRenderer.beginQuad();
      GlStateManager._glUseProgram(0);
   }

   private static void renderBlur(BlurFramebuffer blurFramebuffer, int index, int index2, int index3, float value) {
      blurFramebuffer.bind();
      blurFramebuffer._viewport();
      GlStateManager._disableDepthTest();
      GlStateManager._disableBlend();
      shaderProgram._glUseProgram();
      GlRenderUtil.bindTexture(index, 0);
      shaderProgram._glUniform1i("uTexture", 0);
      shaderProgram.glUniform2f("texelSize", 1.0 / (double)index2, 1.0 / (double)index3);
      shaderProgram.glUniform1f("offset", (double)value);
      ScreenQuadRenderer.drawQuad();
      ScreenQuadRenderer.endQuad();
      ScreenQuadRenderer.beginQuad();
   }

   private static void blitBlurQuad(int index, int index2, int index3, int index4, float value, int index5) {
      Window window = constantValue.getWindow();
      float value2 = (float)window.getFramebufferWidth() / (float)window.getScaledWidth();
      float value3 = (float)window.getFramebufferHeight() / (float)window.getScaledHeight();
      GlStateManager._disableDepthTest();
      screenPassthroughProgram._glUseProgram();
      GlRenderUtil.bindTexture(index5, 0);
      screenPassthroughProgram._glUniform1i("uTexture", 0);
      boolean flag = value < 0.999F;
      if (flag) {
         GlStateManager._enableBlend();
         GL14C.glBlendColor(0.0F, 0.0F, 0.0F, value);
         GlStateManager._blendFuncSeparate(32771, 32772, 0, 1);
      } else {
         GlStateManager._disableBlend();
      }

      ScreenQuadRenderer.submitQuad(
         (float)index * value2, (float)index2 * value3, (float)index3 * value2, (float)index4 * value3, (float)window.getFramebufferWidth(), (float)window.getFramebufferHeight()
      );
      GlStateManager._glUseProgram(0);
      if (flag) {
         GlStateManager._blendFuncSeparate(770, 771, 1, 0);
         GL14C.glBlendColor(0.0F, 0.0F, 0.0F, 0.0F);
      }

      GlStateManager._enableBlend();
   }

   private static void blitFramebufferToTarget(int index, BlurFramebuffer blurFramebuffer) {
      int index2 = GL30C.glGetInteger(36010);
      int index3 = GL30C.glGetInteger(36006);
      GL30C.glBindFramebuffer(36008, index);
      GL30C.glBindFramebuffer(36009, blurFramebuffer.getCountValue());
      GL30C.glReadBuffer(36064);
      GL30C.glDrawBuffer(36064);
      GL30C.glBlitFramebuffer(
         0, 0, constantValue.getWindow().getFramebufferWidth(), constantValue.getWindow().getFramebufferHeight(), 0, 0, blurFramebuffer.width, blurFramebuffer.height, 16384, 9729
      );
      GL30C.glBindFramebuffer(36008, index2);
      GL30C.glBindFramebuffer(36009, index3);
   }

   private static int getColorAttachment() {
      return constantValue.getFramebuffer().getColorAttachment() instanceof GlTexture glTexture
         ? glTexture.getOrCreateFramebuffer(((GlBackend)RenderSystem.getDevice()).getBufferManager(), null)
         : 0;
   }

   private static int getColorAttachmentTextureId() {
      if (constantValue.getFramebuffer().getColorAttachment() instanceof GlTexture glTexture) {
         int index = glTexture.getGlId();
         return GL11C.glIsTexture(index) ? index : 0;
      } else {
         return 0;
      }
   }

   private static int getColorAttachmentOrZero() {
      try {
         return getColorAttachment();
      } catch (Throwable cause) {
         return 0;
      }
   }

   private static void bindFramebuffer(int index, int index2, int index3) {
      GL30C.glBindFramebuffer(36160, index);
      GlStateManager._viewport(0, 0, index2, index3);
      GlStateManager._activeTexture(33984);
   }

   private static BlurFramebufferPair createFramebufferPair(Integer integer) {
      return new BlurFramebufferPair();
   }
}
