package lalahack.mod.gui.render;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.awt.Color;
import net.minecraft.client.gl.GlBackend;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL30C;
import lalahack.core.render.RenderLayerRegistry;
import lalahack.mod.modules.render.AmbienceModule;
import lalahack.util.render.effects.HaloStyle;

public final class AmbienceRenderer {
   private static final BlackHoleSkyRenderer constantValue = new BlackHoleSkyRenderer();
   private static final IrisSkyRenderer irisRenderer = new IrisSkyRenderer();
   private static final PeakSkyRenderer peakRenderer = new PeakSkyRenderer();
   private static final Matrix4f cachedProjectionMatrix = new Matrix4f();
   private static final Matrix4f cachedModelViewMatrix = new Matrix4f();
   private static Object objectValue;
   private static long timeValue = System.nanoTime();
   private static float amount = 0.0F;

   private AmbienceRenderer() {
   }

   public static void renderAmbience(AmbienceModule ambienceModule) {
      renderSkyWithIris(ambienceModule, true);
   }

   public static boolean isIrisSkyActive() {
      return irisRenderer.isIrisShaderActive();
   }

   public static boolean renderSkyWithIris(AmbienceModule ambienceModule, boolean flag) {
      if (irisRenderer.isIrisShaderActive()) {
         return irisRenderer.renderWithOverrides(cachedModelViewMatrix, () -> drawVanillaSkyCube(ambienceModule, flag));
      } else {
         irisRenderer.close();
         drawSkyCube(ambienceModule, flag);
         return true;
      }
   }

   public static boolean renderWithPeakRenderer(AmbienceModule ambienceModule, Runnable action) {
      peakRenderer.applySkyboxStyle(ambienceModule, MinecraftClient.getInstance().world);
      if (!peakRenderer.isSkyboxActive()) {
         return false;
      } else {
         try {
            Runnable action2 = () -> renderSkyWithFailureHandling(ambienceModule, action);
            if (irisRenderer.isIrisShaderActive()) {
               return irisRenderer.renderWithOverrides(cachedModelViewMatrix, action2);
            } else {
               irisRenderer.close();
               action2.run();
               return true;
            }
         } catch (RuntimeException runtimeException) {
            peakRenderer.handleRenderFailure(runtimeException);
            return false;
         }
      }
   }

   public static void closePeakRenderer() {
      if (RenderSystem.isOnRenderThread()) {
         peakRenderer.close();
      }
   }

   public static void closeAllRenderers() {
      if (RenderSystem.isOnRenderThread()) {
         constantValue.close();
         peakRenderer.close();
         irisRenderer.close();
         objectValue = null;
      }
   }

   public static void updateProjectionMatrix(Matrix4f matrix) {
      if (matrix != null) {
         cachedProjectionMatrix.set(matrix);
      }
   }

   public static void updateMatrices(Matrix4f matrix, Matrix4f matrix2) {
      peakRenderer.applySkyboxStyle(AmbienceModule.INSTANCE, MinecraftClient.getInstance().world);
      if (matrix != null) {
         cachedModelViewMatrix.set(matrix);
      }

      if (matrix2 != null) {
         cachedProjectionMatrix.set(matrix2);
      }
   }

   public static boolean renderBlackHoleSky(AmbienceModule ambienceModule, Matrix4f matrix, Matrix4f matrix2) {
      if (ambienceModule != null && ambienceModule.shaderSpeedSetting != null && ambienceModule.blackHole2BudgetSetting != null) {
         MinecraftClient client = MinecraftClient.getInstance();
         if (client.world != objectValue) {
            constantValue.resetSkyState();
            objectValue = client.world;
         }

         if (client.getFramebuffer() != null && client.world != null) {
            if (!(client.getFramebuffer().getColorAttachment() instanceof GlTexture glTexture)) {
               return false;
            } else if (RenderSystem.getDevice() instanceof GlBackend glBackend) {
               GlTexture glTexture2 = client.getFramebuffer().getDepthAttachment() instanceof GlTexture glTexture3 ? glTexture3 : null;
               if (irisRenderer.isIrisShaderActive()) {
                  return irisRenderer.renderSkyToIris(
                     constantValue,
                     client.getFramebuffer().textureWidth,
                     client.getFramebuffer().textureHeight,
                     glTexture2 == null ? 0 : glTexture2.getGlId(),
                     new Matrix4f(matrix == null ? cachedModelViewMatrix : matrix).setTranslation(0.0F, 0.0F, 0.0F),
                     new Matrix4f(matrix2 == null ? cachedProjectionMatrix : matrix2),
                     (double)((Float)ambienceModule.shaderSpeedSetting.getValue()).floatValue(),
                     (double)((Float)ambienceModule.blackHole2BudgetSetting.getValue()).floatValue()
                  );
               } else {
                  int index = glTexture.getOrCreateFramebuffer(glBackend.getBufferManager(), glTexture2);
                  if (index <= 0) {
                     return false;
                  } else {
                     int index2 = glTexture2 == null ? 0 : glTexture2.getGlId();
                     int index3 = GL11C.glGetInteger(36006);
                     int index4 = GL11C.glGetInteger(36010);

                     boolean flag;
                     try {
                        GlStateManager._glBindFramebuffer(36160, index);
                        if (GL30C.glCheckFramebufferStatus(36160) == 36053) {
                           return constantValue.renderBlackHoleSky(
                              client.getFramebuffer().textureWidth,
                              client.getFramebuffer().textureHeight,
                              index2,
                              new Matrix4f(matrix == null ? cachedModelViewMatrix : matrix).setTranslation(0.0F, 0.0F, 0.0F),
                              new Matrix4f(matrix2 == null ? cachedProjectionMatrix : matrix2),
                              (double)((Float)ambienceModule.shaderSpeedSetting.getValue()).floatValue(),
                              (double)((Float)ambienceModule.blackHole2BudgetSetting.getValue()).floatValue(),
                              true
                           );
                        }

                        flag = false;
                     } finally {
                        GlStateManager._glBindFramebuffer(36009, index3);
                        GlStateManager._glBindFramebuffer(36008, index4);
                     }

                     return flag;
                  }
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static void drawSkyCube(AmbienceModule ambienceModule, boolean flag) {
      int index = ((Color)ambienceModule.skyColorSetting.getValue()).getRGB();
      MinecraftClient client = MinecraftClient.getInstance();
      float value = client.world == null ? 0.0F : (float)((double)client.world.getTime() * 0.02);
      long now = System.nanoTime();
      float value2 = (float)(now - timeValue) / 1.0E9F;
      timeValue = now;
      if (value2 > 0.1F) {
         value2 = 0.1F;
      }

      if (value2 < 0.0F) {
         value2 = 0.0F;
      }

      float value3 = ambienceModule.shaderSpeedSetting != null && ambienceModule.shaderSpeedSetting.getValue() != null ? (Float)ambienceModule.shaderSpeedSetting.getValue() : 1.0F;
      amount += value2 * value3;
      float value4 = amount;
      HaloStyle haloStyle = ambienceModule.shaderStyleSetting != null ? (HaloStyle)ambienceModule.shaderStyleSetting.getValue() : null;
      float value5 = haloStyle != null ? (float)haloStyle.ordinal() : 0.0F;
      boolean flag2 = !flag;
      boolean flag3 = flag;
      if (haloStyle == HaloStyle.BLACKHOLE2) {
         value5 = (float)HaloStyle.BLACKHOLE.ordinal();
      }

      MatrixStack matrices = new MatrixStack();
      BufferBuilder buffer = Tessellator.getInstance()
         .begin(com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS, flag ? VertexFormats.POSITION_TEXTURE_COLOR : (flag2 ? VertexFormats.POSITION_TEXTURE_COLOR : VertexFormats.POSITION_COLOR));

      for (int i = 0; i < 6; i++) {
         matrices.push();
         switch (i) {
            case 1:
               matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
               break;
            case 2:
               matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90.0F));
               matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
               break;
            case 3:
               matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180.0F));
               break;
            case 4:
               matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90.0F));
               matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-90.0F));
               break;
            case 5:
               matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-90.0F));
               matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F));
         }

         Matrix4f matrix = matrices.peek().getPositionMatrix();
         int index2 = shadeFaceColor(index, i, value, flag);
         if (flag3) {
            addVertex(buffer, matrix, -100.0F, -100.0F, -100.0F, value4, value5, -1);
            addVertex(buffer, matrix, -100.0F, -100.0F, 100.0F, value4, value5, -1);
            addVertex(buffer, matrix, 100.0F, -100.0F, 100.0F, value4, value5, -1);
            addVertex(buffer, matrix, 100.0F, -100.0F, -100.0F, value4, value5, -1);
         } else if (flag2) {
            addVertex(buffer, matrix, -100.0F, -100.0F, -100.0F, 0.0F, 0.0F, index2);
            addVertex(buffer, matrix, -100.0F, -100.0F, 100.0F, 0.0F, 1.0F, index2);
            addVertex(buffer, matrix, 100.0F, -100.0F, 100.0F, 1.0F, 1.0F, index2);
            addVertex(buffer, matrix, 100.0F, -100.0F, -100.0F, 1.0F, 0.0F, index2);
         } else {
            addColorVertex(buffer, matrix, -100.0F, -100.0F, -100.0F, index2);
            addColorVertex(buffer, matrix, -100.0F, -100.0F, 100.0F, index2);
            addColorVertex(buffer, matrix, 100.0F, -100.0F, 100.0F, index2);
            addColorVertex(buffer, matrix, 100.0F, -100.0F, -100.0F, index2);
         }

         matrices.pop();
      }

      (flag3 ? RenderLayerRegistry.getRenderLayer6() : (flag2 ? RenderLayerRegistry.getRenderLayer5() : RenderLayerRegistry.getRenderLayer()))
         .draw(buffer.end());
   }

   private static void addColorVertex(BufferBuilder buffer, Matrix4f matrix, float value, float value2, float value3, int index) {
      buffer.vertex(matrix, value, value2, value3).color(index);
   }

   private static void addVertex(BufferBuilder buffer, Matrix4f matrix, float value, float value2, float value3, float value4, float value5, int index) {
      buffer.vertex(matrix, value, value2, value3).texture(value4, value5).color(index);
   }

   private static int shadeFaceColor(int index, int index2, float value, boolean flag) {
      float value2 = flag ? 0.72F + 0.28F * (float)Math.sin((double)(value + (float)index2 * 0.9F)) : 0.78F + 0.07F * (float)(index2 % 3);
      int index3 = max((float)(index >> 16 & 0xFF) * value2);
      int index4 = max((float)(index >> 8 & 0xFF) * (flag ? value2 * 0.9F + 0.1F : value2));
      int index5 = max((float)(index & 0xFF) * (flag ? 1.05F : 1.0F));
      return index & 0xFF000000 | index3 << 16 | index4 << 8 | index5;
   }

   private static int max(float value) {
      return Math.max(0, Math.min(255, Math.round(value)));
   }

   private static void renderSkyWithFailureHandling(AmbienceModule ambienceModule, Runnable action) {
      try {
         peakRenderer.renderSky(ambienceModule, cachedModelViewMatrix, cachedProjectionMatrix, action);
      } catch (RuntimeException runtimeException) {
         peakRenderer.handleRenderFailure(runtimeException);
         throw runtimeException;
      }
   }

   private static void drawVanillaSkyCube(AmbienceModule ambienceModule, boolean flag) {
      drawSkyCube(ambienceModule, flag);
   }
}
