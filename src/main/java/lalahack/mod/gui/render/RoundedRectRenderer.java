package lalahack.mod.gui.render;

import com.mojang.blaze3d.opengl.GlStateManager;
import net.minecraft.client.util.Window;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import lalahack.mod.gui.clickgui.ScreenQuadRenderer;
import lalahack.mod.render.shaders.LhShaderProgram;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.render.graphics.GlRenderUtil;

public final class RoundedRectRenderer {
   private static LhShaderProgram shaderProgram;
   private static LhShaderProgram roundedTextureProgram;
   private static LhShaderProgram roundedCornersProgram;

   private RoundedRectRenderer() {
   }

   public static void drawRoundedRect(DrawContext context, float value, float value2, float value3, float value4, float value5, int index) {
      if (!(value3 <= 0.0F) && !(value4 <= 0.0F)) {
         try {
            context.drawDeferredElements();
            if (shaderProgram == null) {
               shaderProgram = new LhShaderProgram("passthrough.vert", "rounded_rect.frag");
            }

            Window window = MinecraftClient.getInstance().getWindow();
            float value6 = (float)window.getFramebufferWidth() / (float)window.getScaledWidth();
            float value7 = (float)window.getFramebufferHeight() / (float)window.getScaledHeight();
            float value8 = value * value6;
            float value9 = value2 * value7;
            float value10 = value3 * value6;
            float value11 = value4 * value7;
            float value12 = Math.max(0.0F, Math.min(value5, Math.min(value3, value4) * 0.5F));
            GlStateManager._enableBlend();
            GlStateManager._blendFuncSeparate(770, 771, 1, 771);
            GlStateManager._disableDepthTest();
            shaderProgram._glUseProgram();
            shaderProgram.glUniform2f("uCenter", (double)(value8 + value10 * 0.5F), (double)((float)window.getFramebufferHeight() - (value9 + value11 * 0.5F)));
            shaderProgram.glUniform2f("uHalfSize", (double)(value10 * 0.5F), (double)(value11 * 0.5F));
            shaderProgram.glUniform1f("uRadius", (double)(value12 * value6));
            shaderProgram.glUniform4f(
               "uColor",
               (double)(index >> 16 & 0xFF) / 255.0,
               (double)(index >> 8 & 0xFF) / 255.0,
               (double)(index & 0xFF) / 255.0,
               (double)(index >>> 24 & 0xFF) / 255.0
            );
            ScreenQuadRenderer.submitQuad(value8, value9, value10, value11, (float)window.getFramebufferWidth(), (float)window.getFramebufferHeight());
            GlStateManager._glUseProgram(0);
            GlStateManager._enableBlend();
         } catch (Throwable cause) {
            Render2DUtil.drawRect(context, value, value2, value + value3, value2 + value4, index);
         }
      }
   }

   public static void drawRoundedRectCorners(DrawContext context, float value, float value2, float value3, float value4, float value5, float value6, float value7, float value8, int index) {
      if (!(value3 <= 0.0F) && !(value4 <= 0.0F)) {
         try {
            context.drawDeferredElements();
            if (roundedCornersProgram == null) {
               roundedCornersProgram = new LhShaderProgram("passthrough.vert", "rounded_rect_corners.frag");
            }

            Window window = MinecraftClient.getInstance().getWindow();
            float value9 = (float)window.getFramebufferWidth() / (float)window.getScaledWidth();
            float value10 = (float)window.getFramebufferHeight() / (float)window.getScaledHeight();
            float value11 = value * value9;
            float value12 = value2 * value10;
            float value13 = value3 * value9;
            float value14 = value4 * value10;
            float value15 = Math.min(value3, value4) * 0.5F;
            GlStateManager._enableBlend();
            GlStateManager._blendFuncSeparate(770, 771, 1, 771);
            GlStateManager._disableDepthTest();
            roundedCornersProgram._glUseProgram();
            roundedCornersProgram.glUniform2f("uCenter", (double)(value11 + value13 * 0.5F), (double)((float)window.getFramebufferHeight() - (value12 + value14 * 0.5F)));
            roundedCornersProgram.glUniform2f("uHalfSize", (double)(value13 * 0.5F), (double)(value14 * 0.5F));
            roundedCornersProgram.glUniform4f(
               "uRadii",
               (double)(Math.max(0.0F, Math.min(value6, value15)) * value9),
               (double)(Math.max(0.0F, Math.min(value7, value15)) * value9),
               (double)(Math.max(0.0F, Math.min(value5, value15)) * value9),
               (double)(Math.max(0.0F, Math.min(value8, value15)) * value9)
            );
            roundedCornersProgram.glUniform4f(
               "uTint",
               (double)(index >> 16 & 0xFF) / 255.0,
               (double)(index >> 8 & 0xFF) / 255.0,
               (double)(index & 0xFF) / 255.0,
               (double)(index >>> 24 & 0xFF) / 255.0
            );
            ScreenQuadRenderer.submitQuad(value11, value12, value13, value14, (float)window.getFramebufferWidth(), (float)window.getFramebufferHeight());
            GlStateManager._glUseProgram(0);
            GlStateManager._enableBlend();
         } catch (Throwable cause) {
            Render2DUtil.drawRect(context, value, value2, value + value3, value2 + value4, index);
         }
      }
   }

   public static void drawRoundedRect(DrawContext context, Identifier id, float value, float value2, float value3, float value4) {
      drawRoundedRectClipped(context, id, value, value2, value3, value4, value2, value2 + value3);
   }

   public static void drawRoundedRectClipped(DrawContext context, Identifier id, float value, float value2, float value3, float value4, float value5, float value6) {
      if (!(value3 <= 0.0F)) {
         float value7 = Math.max(value2, value5);
         float value8 = Math.min(value2 + value3, value6);
         if (!(value8 <= value7)) {
            try {
               context.drawDeferredElements();
               if (roundedTextureProgram == null) {
                  roundedTextureProgram = new LhShaderProgram("passthrough.vert", "rounded_texture.frag");
               }

               int index = ((GlTexture)MinecraftClient.getInstance().getTextureManager().getTexture(id).getGlTexture()).getGlId();
               Window window = MinecraftClient.getInstance().getWindow();
               float value9 = (float)window.getFramebufferWidth() / (float)window.getScaledWidth();
               float value10 = (float)window.getFramebufferHeight() / (float)window.getScaledHeight();
               float value11 = value * value9;
               float value12 = value2 * value10;
               float value13 = value3 * value9;
               float value14 = value3 * value10;
               float value15 = Math.max(0.0F, Math.min(value4, value3 * 0.5F));
               GlStateManager._enableBlend();
               GlStateManager._blendFuncSeparate(770, 771, 1, 771);
               GlStateManager._disableDepthTest();
               roundedTextureProgram._glUseProgram();
               GlRenderUtil.bindTexture(index, 0);
               roundedTextureProgram._glUniform1i("uTexture", 0);
               roundedTextureProgram.glUniform2f("uCenter", (double)(value11 + value13 * 0.5F), (double)((float)window.getFramebufferHeight() - (value12 + value14 * 0.5F)));
               roundedTextureProgram.glUniform2f("uHalfSize", (double)(value13 * 0.5F), (double)(value14 * 0.5F));
               roundedTextureProgram.glUniform1f("uRadius", (double)(value15 * value9));
               ScreenQuadRenderer.submitQuad(value11, value7 * value10, value13, (value8 - value7) * value10, (float)window.getFramebufferWidth(), (float)window.getFramebufferHeight());
               GlStateManager._glUseProgram(0);
               GlStateManager._enableBlend();
            } catch (Throwable cause) {
               int index2 = (int)value3;
               context.drawTexture(RenderPipelines.GUI_TEXTURED, id, (int)value, (int)value2, 0.0F, 0.0F, index2, index2, index2, index2, index2, index2);
            }
         }
      }
   }
}
