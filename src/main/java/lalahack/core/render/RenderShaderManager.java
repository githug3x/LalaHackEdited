package lalahack.core.render;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.gl.GlBackend;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.util.math.Box;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.gl.SimpleFramebuffer;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL30C;
import lalahack.mod.gui.clickgui.ScreenQuadRenderer;
import lalahack.mod.modules.render.ShaderModule;
import lalahack.mod.render.geometry.MaskOccupancyPyramid;
import lalahack.mod.render.shaders.GlslShaderProgram;
import lalahack.util.misc.render.BlurFramebuffer;
import lalahack.util.render.effects.ChamsMode;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.render.effects.ShaderChamsSwitchMap;
import lalahack.util.render.effects.ShaderMode;
import lalahack.util.render.graphics.GlRenderUtil;
import lalahack.util.render.graphics.GlStateSnapshot;
import lalahack.util.render.graphics.GlTextureState;

public final class RenderShaderManager {
   private static final MinecraftClient constantValue = MinecraftClient.getInstance();
   private static final Identifier identifier = Identifier.of("lalahack", "textures/shader");
   private static final Map<ShaderMode, String> mapValue = Map.ofEntries(
      Map.entry(ShaderMode.COLOR, "color.fsh"),
      Map.entry(ShaderMode.GRADIENT, "gradient.fsh"),
      Map.entry(ShaderMode.TRUCHET, "truchet.fsh"),
      Map.entry(ShaderMode.LINES, "lines.fsh"),
      Map.entry(ShaderMode.FLOWERS, "flowers.fsh"),
      Map.entry(ShaderMode.SOUP, "soup.fsh"),
      Map.entry(ShaderMode.FLUID, "fluid.fsh"),
      Map.entry(ShaderMode.CIRCLE, "circle.fsh"),
      Map.entry(ShaderMode.NEON, "neon.fsh"),
      Map.entry(ShaderMode.TEXTURE, "texture.fsh"),
      Map.entry(ShaderMode.SMOOTH, "smooth.fsh")
   );
   private final Map<ShaderMode, GlslShaderProgram> shaderProgramCache = new EnumMap<>(ShaderMode.class);
   private GlslShaderProgram glslShaderProgram;
   private GlslShaderProgram bloomProgram;
   private BlurFramebuffer blurFramebuffer;
   private BlurFramebuffer bloomFramebuffer;
   private Framebuffer framebuffer;
   private boolean flagValue;
   private boolean renderRequested;
   private boolean errorLogged;
   private final MaskOccupancyPyramid maskOccupancyPyramid = new MaskOccupancyPyramid();
   private GlslShaderProgram handMaskCopyProgram;
   private float amount;
   private static float shaderTime;
   private int countValue = 1;
   private int frameCounter;
   private int secondCounter;

   public void renderHandMaskPass() {
      this.flagValue = false;
      this.renderRequested = false;
      ShaderModule shaderModule = ShaderModule.getShaderModule();
      if (shaderModule != null
         && shaderModule.isEnabled()
         && (Boolean)shaderModule.handsSetting.getValue()
         && constantValue.player != null
         && constantValue.options.getPerspective().isFirstPerson()
         && !constantValue.options.hudHidden) {
         int index = constantValue.getWindow().getFramebufferWidth();
         int index2 = constantValue.getWindow().getFramebufferHeight();
         if (index > 0 && index2 > 0) {
            if (this.framebuffer == null) {
               this.framebuffer = new SimpleFramebuffer("lalahack hand mask", index, index2, true);
            } else if (this.framebuffer.textureWidth != index || this.framebuffer.textureHeight != index2) {
               this.framebuffer.resize(index, index2);
            }

            RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(this.framebuffer.getColorAttachment(), 0, this.framebuffer.getDepthAttachment(), 1.0);
         }
      }
   }

   public Framebuffer getFramebuffer() {
      return this.framebuffer;
   }

   public void setFlagValue() {
      this.flagValue = true;
   }

   public void setFlagValue2() {
      this.renderRequested = true;
   }

   public boolean drawHandMaskOverlay(ShaderModule shaderModule, Framebuffer framebuffer2) {
      if (shaderModule == null) {
         return false;
      } else {
         boolean flag = this.flagValue && (Boolean)shaderModule.handsSetting.getValue();
         if (!this.renderRequested && !flag) {
            return true;
         } else {
            if (!this.renderRequested) {
               framebuffer2 = null;
            }

            if (this.flagValue && (Boolean)shaderModule.handsSetting.getValue()) {
               this.flagValue = false;
               if (framebuffer2 == null) {
                  framebuffer2 = this.framebuffer;
               } else {
                  this.copyHandMaskTo(framebuffer2);
               }
            }

            if (framebuffer2 == null) {
               return false;
            } else {
               int index = getColorTextureId(framebuffer2);
               int index2 = getFramebufferId(constantValue.getFramebuffer());
               if (index > 0 && index2 > 0) {
                  try {
                     GlslShaderProgram glslShaderProgram4 = this.getOrCreateShaderProgram((ShaderMode)shaderModule.shaderSetting.getValue());
                     if (glslShaderProgram4 == null) {
                        return false;
                     } else {
                        GlStateSnapshot glStateSnapshot = GlStateSnapshot.captureGlState();
                        GlTextureState glTextureState = null;

                        try {
                           int index3 = (Integer)shaderModule.outlineWidthSetting.getValue();
                           boolean flag2 = index3 >= 3;
                           if (flag2) {
                              this.maskOccupancyPyramid.updatePyramid(index, framebuffer2.textureWidth, framebuffer2.textureHeight, index3);
                           }

                           GlStateManager._glBindFramebuffer(36160, index2);
                           GlStateManager._viewport(0, 0, constantValue.getWindow().getFramebufferWidth(), constantValue.getWindow().getFramebufferHeight());
                           GlStateManager._disableDepthTest();
                           GlStateManager._disableCull();
                           GlStateManager._disableScissorTest();
                           GlStateManager._colorMask(true, true, true, true);
                           GlStateManager._enableBlend();
                           GlStateManager._blendFuncSeparate(770, 771, 1, 0);
                           glslShaderProgram4._glUseProgram();
                           glslShaderProgram4.setUniform1i("MaskTileSize", 0);
                           if (flag2) {
                              this.maskOccupancyPyramid.bindTextures(glslShaderProgram4);
                           }

                           glTextureState = GlTextureState.capture(index);
                           this.applyShaderUniforms(glslShaderProgram4, shaderModule, framebuffer2.textureWidth, framebuffer2.textureHeight);
                           ScreenQuadRenderer.drawQuad();
                           ScreenQuadRenderer.endQuad();
                           ScreenQuadRenderer.beginQuad();
                        } finally {
                           if (glTextureState != null) {
                              glTextureState.restore();
                           }

                           glStateSnapshot.restoreGlState();
                        }

                        this.errorLogged = false;
                        return true;
                     }
                  } catch (Throwable cause) {
                     if (!this.errorLogged) {
                        this.errorLogged = true;
                        lalahack.LaLaHack.LOGGER.error("Failed to render entity shader {}", shaderModule.shaderSetting.getValue(), cause);
                     }

                     return false;
                  }
               } else {
                  return false;
               }
            }
         }
      }
   }

   public void closeResources() {
      this.maskOccupancyPyramid.close();
      this.renderRequested = false;
      this.errorLogged = false;
      this.flagValue = false;
      if (this.framebuffer != null) {
         this.framebuffer.delete();
         this.framebuffer = null;
      }

      if (this.handMaskCopyProgram != null) {
         this.handMaskCopyProgram.close();
         this.handMaskCopyProgram = null;
      }

      for (GlslShaderProgram glslShaderProgram4 : this.shaderProgramCache.values()) {
         try {
            glslShaderProgram4.close();
         } catch (Throwable cause) {
         }
      }

      this.shaderProgramCache.clear();
      if (this.glslShaderProgram != null) {
         this.glslShaderProgram.close();
         this.glslShaderProgram = null;
      }

      if (this.bloomFramebuffer != null) {
         this.bloomFramebuffer.release();
         this.bloomFramebuffer = null;
      }

      if (this.bloomProgram != null) {
         this.bloomProgram.close();
         this.bloomProgram = null;
      }

      if (this.blurFramebuffer != null) {
         this.blurFramebuffer.release();
         this.blurFramebuffer = null;
      }

      this.amount = 0.0F;
      this.countValue = 1;
      this.frameCounter = 0;
      this.secondCounter = 0;
   }

   private void copyHandMaskTo(Framebuffer framebuffer2) {
      int index = getColorTextureId(this.framebuffer);
      int index2 = getFramebufferId(framebuffer2);
      if (index > 0 && index2 > 0) {
         GlStateSnapshot glStateSnapshot = GlStateSnapshot.captureGlState();
         GlTextureState glTextureState = null;

         try {
            if (this.handMaskCopyProgram == null) {
               this.handMaskCopyProgram = new GlslShaderProgram("hand_mask_copy.fsh");
            }

            GlStateManager._glBindFramebuffer(36160, index2);
            GlStateManager._viewport(0, 0, framebuffer2.textureWidth, framebuffer2.textureHeight);
            GlStateManager._disableDepthTest();
            GlStateManager._disableCull();
            GlStateManager._enableBlend();
            GlStateManager._blendFuncSeparate(770, 771, 1, 771);
            this.handMaskCopyProgram._glUseProgram();
            this.handMaskCopyProgram.setUniform1i("DiffuseSampler", 0);
            this.handMaskCopyProgram.setUniform2f("InSize", (float)framebuffer2.textureWidth, (float)framebuffer2.textureHeight);
            glTextureState = GlTextureState.capture(index);
            ScreenQuadRenderer.drawQuad();
            ScreenQuadRenderer.endQuad();
            ScreenQuadRenderer.beginQuad();
         } catch (Throwable cause) {
            lalahack.LaLaHack.LOGGER.error("Failed to merge the hand shader mask", cause);
         } finally {
            if (glTextureState != null) {
               glTextureState.restore();
            }

            glStateSnapshot.restoreGlState();
         }
      }
   }

   public void renderBloomPass(float value, float value2) {
      if (constantValue.getFramebuffer() != null) {
         if (this.bloomProgram == null) {
            this.bloomProgram = new GlslShaderProgram("bloom.fsh");
         }

         if (this.blurFramebuffer == null) {
            this.blurFramebuffer = new BlurFramebuffer(1.0);
         }

         if (this.blurFramebuffer.width != constantValue.getWindow().getFramebufferWidth() || this.blurFramebuffer.height != constantValue.getWindow().getFramebufferHeight()) {
            this.blurFramebuffer.destroy();
         }

         int index = getFramebufferId(constantValue.getFramebuffer());
         if (index > 0 && this.blurFramebuffer.textureId > 0) {
            GlStateSnapshot glStateSnapshot = GlStateSnapshot.captureGlState();
            GlTextureState glTextureState = null;

            try {
               GL30C.glBindFramebuffer(36008, index);
               GL30C.glBindFramebuffer(36009, this.blurFramebuffer.getCountValue());
               GL30C.glBlitFramebuffer(
                  0,
                  0,
                  constantValue.getWindow().getFramebufferWidth(),
                  constantValue.getWindow().getFramebufferHeight(),
                  0,
                  0,
                  this.blurFramebuffer.width,
                  this.blurFramebuffer.height,
                  16384,
                  9728
               );
               GL30C.glBindFramebuffer(36160, index);
               GlStateManager._viewport(0, 0, constantValue.getWindow().getFramebufferWidth(), constantValue.getWindow().getFramebufferHeight());
               GlStateManager._disableDepthTest();
               GlStateManager._disableCull();
               GlStateManager._enableBlend();
               GlStateManager._blendFuncSeparate(770, 771, 1, 0);
               this.bloomProgram._glUseProgram();
               glTextureState = GlTextureState.capture(this.blurFramebuffer.textureId);
               this.bloomProgram.setUniform1i("DiffuseSampler", 0);
               this.bloomProgram.setUniform2f("resolution", (float)constantValue.getWindow().getFramebufferWidth(), (float)constantValue.getWindow().getFramebufferHeight());
               this.bloomProgram.setUniform1f("blur", 1.0F / Math.max(1.0F, value));
               this.bloomProgram.setUniform1f("intensity", Math.max(0.0F, Math.min(1.0F, value2)));
               ScreenQuadRenderer.drawQuad();
               ScreenQuadRenderer.endQuad();
               ScreenQuadRenderer.beginQuad();
            } finally {
               if (glTextureState != null) {
                  glTextureState.restore();
               }

               glStateSnapshot.restoreGlState();
            }
         }
      }
   }

   public void renderGlowBoxes(MatrixStack matrices, Iterable<Box> iterable, Color color, int index) {
      if (iterable != null && color != null && constantValue.getFramebuffer() != null) {
         if (this.glslShaderProgram == null) {
            this.glslShaderProgram = new GlslShaderProgram("glow.fsh");
         }

         if (this.bloomFramebuffer == null) {
            this.bloomFramebuffer = new BlurFramebuffer(1.0);
         }

         if (this.bloomFramebuffer.width != constantValue.getWindow().getFramebufferWidth() || this.bloomFramebuffer.height != constantValue.getWindow().getFramebufferHeight()) {
            this.bloomFramebuffer.destroy();
         }

         int index2 = getFramebufferId(constantValue.getFramebuffer());
         if (index2 > 0 && this.bloomFramebuffer.textureId > 0) {
            GlStateSnapshot glStateSnapshot = GlStateSnapshot.captureGlState();
            GlTextureState glTextureState = null;

            try {
               this.bloomFramebuffer.bind();
               this.bloomFramebuffer._viewport();
               GlStateManager._disableDepthTest();
               GlStateManager._enableBlend();
               GlStateManager._blendFuncSeparate(770, 771, 1, 0);
               GL11C.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
               GL11C.glClear(16384);

               for (Box box : iterable) {
                  Render2DUtil.drawBoxOutline(matrices, box, new Color(255, 255, 255, 255));
               }

               this.bloomFramebuffer._glBindFramebuffer();
               GlStateManager._glBindFramebuffer(36160, index2);
               GlStateManager._viewport(0, 0, constantValue.getWindow().getFramebufferWidth(), constantValue.getWindow().getFramebufferHeight());
               this.glslShaderProgram._glUseProgram();
               glTextureState = GlTextureState.capture(this.bloomFramebuffer.textureId);
               this.glslShaderProgram.setUniform1i("DiffuseSampler", 0);
               this.glslShaderProgram.setUniform2f("InSize", (float)this.bloomFramebuffer.width, (float)this.bloomFramebuffer.height);
               this.glslShaderProgram.setUniform1i("quality", Math.max(1, Math.min(50, index)));
               this.glslShaderProgram.setUniform1f("alpha0", -1.0F);
               this.glslShaderProgram.setUniform1i("overlay", 0);
               float value = (float)color.getRed() / 255.0F;
               float value2 = (float)color.getGreen() / 255.0F;
               float value3 = (float)color.getBlue() / 255.0F;
               float value4 = (float)color.getAlpha() / 255.0F;
               this.glslShaderProgram.setUniform4f("color", value, value2, value3, value4);
               this.glslShaderProgram.setUniform4f("outlinecolor", value, value2, value3, value4);
               ScreenQuadRenderer.drawQuad();
               ScreenQuadRenderer.endQuad();
               ScreenQuadRenderer.beginQuad();
            } finally {
               if (glTextureState != null) {
                  glTextureState.restore();
               }

               glStateSnapshot.restoreGlState();
            }
         }
      }
   }

   public void tickShaderTime() {
      shaderTime += 0.01F;
   }

   public static float getAmount2() {
      return shaderTime;
   }

   public static void advanceShaderTime(float value) {
      shaderTime += value;
   }

   public int getOutlinePassCount(ShaderModule shaderModule) {
      return switch (ShaderChamsSwitchMap.intArray[((ChamsMode)shaderModule.outlineTypeSetting.getValue()).ordinal()]) {
         case 1, 2 -> 0;
         case 3 -> 1;
         case 4 -> 2;
         default -> throw new MatchException(null, null);
      };
   }

   public static boolean isOutlineEnabled(ShaderModule shaderModule) {
      return shaderModule.outlineTypeSetting.getValue() != ChamsMode.SOLID;
   }

   private GlslShaderProgram getOrCreateShaderProgram(ShaderMode shaderMode) {
      GlslShaderProgram glslShaderProgram4 = (GlslShaderProgram)this.shaderProgramCache.get(shaderMode);
      if (glslShaderProgram4 != null) {
         return glslShaderProgram4;
      } else {
         String text = (String)mapValue.get(shaderMode);
         if (text == null) {
            return null;
         } else {
            GlslShaderProgram glslShaderProgram5 = new GlslShaderProgram(text);
            this.shaderProgramCache.put(shaderMode, glslShaderProgram5);
            return glslShaderProgram5;
         }
      }
   }

   private void applyShaderUniforms(GlslShaderProgram glslShaderProgram4, ShaderModule shaderModule, int index, int index2) {
      Color color = shaderModule.getColorSetting();
      Color color2 = shaderModule.getColor2Setting();
      Color color3 = shaderModule.getOutlineSetting();
      Color color4 = shaderModule.getOutline2Setting();
      float value = shaderModule.getFillAlpha();
      float value2 = shaderModule.getOutlineAlpha();
      int index3 = this.getOutlinePassCount(shaderModule);
      float value3 = isOutlineEnabled(shaderModule) ? -1.0F : 1.0F;
      int index4 = getBaseOutlineQuality(shaderModule);
      index4 = Math.max(index4, this.getAdaptiveOutlineQuality(shaderModule));
      glslShaderProgram4.setUniform1i("DiffuseSampler", 0);
      glslShaderProgram4.setUniform2f("InSize", (float)index, (float)index2);
      glslShaderProgram4.setUniform2f("resolution", (float)constantValue.getWindow().getScaledWidth(), (float)constantValue.getWindow().getScaledHeight());
      glslShaderProgram4.setUniform1i("quality", (Integer)shaderModule.outlineWidthSetting.getValue());
      glslShaderProgram4.setUniform1i("sampleStep", index4);
      glslShaderProgram4.setUniform1f("sampleWeight", (float)(index4 * index4));
      glslShaderProgram4.setUniform1i("overlay", index3);
      glslShaderProgram4.setUniform1f("alpha0", value3);
      glslShaderProgram4.setUniform1f("time", this.amount);
      glslShaderProgram4.setUniform4f("color", getRed(color), getGreen(color), getBlue(color), value);
      glslShaderProgram4.setUniform4f("outlinecolor", getRed(color3), getGreen(color3), getBlue(color3), value2);
      glslShaderProgram4.setUniform4f("outlineColor", getRed(color3), getGreen(color3), getBlue(color3), value2);
      glslShaderProgram4.setUniform1f("alpha", value);
      glslShaderProgram4.setUniform1f("alpha1", value);
      glslShaderProgram4.setUniform1f("alpha2", value2);
      switch (ShaderChamsSwitchMap.shaderModeSwitchMap[((ShaderMode)shaderModule.shaderSetting.getValue()).ordinal()]) {
         case 1:
         case 2:
         default:
            break;
         case 3:
            glslShaderProgram4.setUniform1f("alpha1", value2);
            glslShaderProgram4.setUniform1f("alpha2", value);
            glslShaderProgram4.setUniform1i("oct", 10);
            glslShaderProgram4.setUniform1f("factor", (Float)shaderModule.factorSetting.getValue());
            glslShaderProgram4.setUniform1f("moreGradient", (Float)shaderModule.fractalSetting.getValue());
            this.advanceAnimation(shaderModule);
            break;
         case 4:
            glslShaderProgram4.setUniform1f("alpha1", value);
            glslShaderProgram4.setUniform1f("alpha2", value2);
            glslShaderProgram4.setUniform4f("first", 1.0F, 1.0F, 1.0F, 1.0F);
            glslShaderProgram4.setUniform3f("second", 0.0F, 0.0F, 0.0F);
            glslShaderProgram4.setUniform3f("third", 0.0F, 0.0F, 0.0F);
            glslShaderProgram4.setUniform4f("ffirst", getRed(color3), getGreen(color3), getBlue(color3), value2);
            glslShaderProgram4.setUniform3f("fsecond", 0.0F, 0.0F, 0.0F);
            glslShaderProgram4.setUniform3f("fthird", 0.0F, 0.0F, 0.0F);
            glslShaderProgram4.setUniform1i("oct", (Integer)shaderModule.countSetting.getValue());
            this.advanceAnimation(shaderModule);
            break;
         case 5:
            glslShaderProgram4.setUniform1f("alpha1", value);
            glslShaderProgram4.setUniform1f("alpha2", value2);
            glslShaderProgram4.setUniform4f("first", 0.0F, 0.0F, 0.0F, 1.0F);
            glslShaderProgram4.setUniform3f("second", getRed(color), getGreen(color), getBlue(color));
            glslShaderProgram4.setUniform3f("third", getRed(color), getGreen(color), getBlue(color));
            glslShaderProgram4.setUniform4f("ffirst", getRed(color3), getGreen(color3), getBlue(color3), value2);
            glslShaderProgram4.setUniform3f("fsecond", getRed(color), getGreen(color), getBlue(color));
            glslShaderProgram4.setUniform3f("fthird", getRed(color), getGreen(color), getBlue(color));
            glslShaderProgram4.setUniform1i("oct", (Integer)shaderModule.countSetting.getValue());
            this.advanceAnimation(shaderModule);
            break;
         case 6:
            this.advanceAnimation(shaderModule);
            break;
         case 7:
            this.advanceAnimation(shaderModule);
            break;
         case 8:
            glslShaderProgram4.setUniform1f("alpha", value);
            glslShaderProgram4.setUniform1f("alpha2", value2);
            glslShaderProgram4.setUniform4f("color", getRed(color), getGreen(color), getBlue(color), 1.0F);
            this.advanceAnimation(shaderModule);
            break;
         case 9:
            glslShaderProgram4.setUniform4f("color1", getRed(color), getGreen(color), getBlue(color), toAlphaFloat(color));
            glslShaderProgram4.setUniform4f("color2", getRed(color2), getGreen(color2), getBlue(color2), toAlphaFloat(color2));
            glslShaderProgram4.setUniform4f("outline1", getRed(color3), getGreen(color3), getBlue(color3), toAlphaFloat(color3));
            glslShaderProgram4.setUniform4f("outline2", getRed(color4), getGreen(color4), getBlue(color4), toAlphaFloat(color4));
            glslShaderProgram4.setUniform1f("steps", (Float)shaderModule.stepsSetting.getValue());
            this.advanceAnimation(shaderModule);
            break;
         case 10:
            this.advanceAnimation(shaderModule);
            break;
         case 11:
            this.bindMaskTexture(glslShaderProgram4);
      }
   }

   private void bindMaskTexture(GlslShaderProgram glslShaderProgram4) {
      if (constantValue.getTextureManager().getTexture(identifier).getGlTexture() instanceof GlTexture glTexture) {
         GlRenderUtil.bindTexture(glTexture.getGlId(), 1);
         glslShaderProgram4.setUniform1i("TextureSampler", 1);
      }
   }

   private void advanceAnimation(ShaderModule shaderModule) {
      this.amount = this.amount + (float)((Integer)shaderModule.speedSetting.getValue()).intValue() * 0.001F;
   }

   private static int getBaseOutlineQuality(ShaderModule shaderModule) {
      if (!isOutlineEnabled(shaderModule)) {
         return 1;
      } else {
         int index = (Integer)shaderModule.outlineWidthSetting.getValue();
         if (index >= 12) {
            return 3;
         } else {
            return index >= 4 ? 2 : 1;
         }
      }
   }

   private int getAdaptiveOutlineQuality(ShaderModule shaderModule) {
      if (!isOutlineEnabled(shaderModule)) {
         return 1;
      } else {
         int index = constantValue.getCurrentFps();
         if (index > 0 && index < 40) {
            this.frameCounter++;
            this.secondCounter = 0;
            if (this.frameCounter >= 10) {
               this.countValue = Math.min(3, this.countValue + 1);
               this.frameCounter = 0;
            }
         } else if (index >= 55) {
            this.secondCounter++;
            this.frameCounter = 0;
            if (this.secondCounter >= 60) {
               this.countValue = Math.max(1, this.countValue - 1);
               this.secondCounter = 0;
            }
         } else {
            this.frameCounter = 0;
            this.secondCounter = 0;
         }

         return this.countValue;
      }
   }

   private static int getColorTextureId(Framebuffer framebuffer2) {
      if (framebuffer2.getColorAttachment() instanceof GlTexture glTexture && GL11C.glIsTexture(glTexture.getGlId())) {
         return glTexture.getGlId();
      }

      return 0;
   }

   private static int getFramebufferId(Framebuffer framebuffer2) {
      if (framebuffer2.getColorAttachment() instanceof GlTexture glTexture2 && RenderSystem.getDevice() instanceof GlBackend glBackend) {
         return glTexture2.getOrCreateFramebuffer(glBackend.getBufferManager(), null);
      }

      return 0;
   }

   private static float getRed(Color color) {
      return (float)color.getRed() / 255.0F;
   }

   private static float getGreen(Color color) {
      return (float)color.getGreen() / 255.0F;
   }

   private static float getBlue(Color color) {
      return (float)color.getBlue() / 255.0F;
   }

   private static float toAlphaFloat(Color color) {
      return (float)color.getAlpha() / 255.0F;
   }
}
