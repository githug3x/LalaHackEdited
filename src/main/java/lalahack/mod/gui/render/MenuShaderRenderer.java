package lalahack.mod.gui.render;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.util.Window;
import net.minecraft.client.gl.GlBackend;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL30C;
import lalahack.mod.gui.clickgui.ScreenQuadRenderer;
import lalahack.mod.modules.client.ClientSettingModule;
import lalahack.mod.render.shaders.LhShaderProgram;

public final class MenuShaderRenderer {
   private static final MinecraftClient constantValue = MinecraftClient.getInstance();
   private static final long timeValue = System.nanoTime();
   private static LhShaderProgram shaderProgram;
   private static LhShaderProgram buttonShader;
   private static LhShaderProgram loadingShader;
   private static boolean flagValue;
   private static boolean buttonShaderFailed;
   private static boolean loadingShaderFailed;
   private static boolean menuShaderIntroConsumed;
   private static boolean menuShaderEnabled = true;

   private MenuShaderRenderer() {
   }

   public static boolean isMenuShaderActive() {
      ClientSettingModule clientSettingModule = ClientSettingModule.getClientSettingModule();
      return menuShaderEnabled && (clientSettingModule == null || (Boolean)clientSettingModule.themeSetting.getValue());
   }

   public static void setMenuShaderSuppressed(boolean flag) {
      menuShaderEnabled = flag;
   }

   public static boolean isTitleMenuShaderAllowed() {
      return isMenuShaderActive() && constantValue.currentScreen instanceof TitleScreen;
   }

   public static boolean isMenuOverlayActive() {
      return isMenuShaderActive() && constantValue.world == null && constantValue.currentScreen != null;
   }

   public static boolean consumeMenuShaderIntro() {
      if (isMenuShaderActive() && !menuShaderIntroConsumed) {
         menuShaderIntroConsumed = true;
         return true;
      } else {
         return false;
      }
   }

   public static boolean drawMenuBackground(DrawContext context) {
      if (!isMenuOverlayActive()) {
         return false;
      } else {
         LhShaderProgram lhShaderProgram = getMenuProgram();
         return lhShaderProgram != null && applyShaderPass(context, lhShaderProgram, 0, 0, context.getScaledWindowWidth(), context.getScaledWindowHeight(), 1.0F, false);
      }
   }

   public static boolean isMenuButtonShaderAllowed() {
      return isMenuShaderActive()
         && (constantValue.currentScreen instanceof TitleScreen || constantValue.currentScreen instanceof SelectWorldScreen || constantValue.currentScreen instanceof MultiplayerScreen);
   }

   public static boolean drawButtonShader(DrawContext context, int index, int index2, int index3, int index4, float value) {
      if (!isMenuButtonShaderAllowed()) {
         return false;
      } else {
         LhShaderProgram lhShaderProgram = getButtonProgram();
         return lhShaderProgram != null && applyShaderPass(context, lhShaderProgram, index, index2, index3, index4, value, true);
      }
   }

   public static boolean drawLoadingShader(DrawContext context, float value) {
      if (!isMenuShaderActive()) {
         return false;
      } else {
         LhShaderProgram lhShaderProgram = getLoadingProgram();
         return lhShaderProgram != null && applyShaderPass(context, lhShaderProgram, 0, 0, context.getScaledWindowWidth(), context.getScaledWindowHeight(), value, true);
      }
   }

   private static LhShaderProgram getMenuProgram() {
      if (shaderProgram == null && !flagValue) {
         try {
            shaderProgram = new LhShaderProgram("earthhack_menu.vert", "earthhack_menu.frag");
         } catch (Throwable cause) {
            flagValue = true;
            logCompileFailure("menu", cause);
         }
      }

      return shaderProgram;
   }

   private static LhShaderProgram getButtonProgram() {
      if (buttonShader == null && !buttonShaderFailed) {
         try {
            buttonShader = new LhShaderProgram("earthhack_menu.vert", "earthhack_menu_button.frag");
         } catch (Throwable cause) {
            buttonShaderFailed = true;
            logCompileFailure("menu button", cause);
         }
      }

      return buttonShader;
   }

   private static LhShaderProgram getLoadingProgram() {
      if (loadingShader == null && !loadingShaderFailed) {
         try {
            loadingShader = new LhShaderProgram("earthhack_menu.vert", "earthhack_loading.frag");
         } catch (Throwable cause) {
            loadingShaderFailed = true;
            logCompileFailure("loading", cause);
         }
      }

      return loadingShader;
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private static boolean applyShaderPass(DrawContext context, LhShaderProgram lhShaderProgram, int count, int count2, int count3, int count4, float amount, boolean flag) {
      if (count3 > 0 && count4 > 0) {
         int count5 = 0;
         boolean flag2 = false;
         boolean flag3 = false /* VF: Semaphore variable */;

         boolean flag4;
         label79: {
            boolean flag5;
            label86: {
               boolean flag6;
               try {
                  flag3 = true;
                  context.drawDeferredElements();
                  count5 = GL11C.glGetInteger(35725);
                  flag2 = true;
                  if (!bindMainFramebuffer()) {
                     flag4 = false;
                     flag3 = false;
                     break label79;
                  }

                  Window window = constantValue.getWindow();
                  float value = (float)window.getFramebufferWidth() / (float)window.getScaledWidth();
                  float value2 = (float)window.getFramebufferHeight() / (float)window.getScaledHeight();
                  GlStateManager._disableDepthTest();
                  GlStateManager._enableBlend();
                  GlStateManager._blendFuncSeparate(770, 771, 1, 771);
                  lhShaderProgram._glUseProgram();
                  lhShaderProgram.glUniform2f("InputResolution", (double)window.getFramebufferWidth(), (double)window.getFramebufferHeight());
                  lhShaderProgram.glUniform1f("time", (double)getShaderTime());
                  if (flag) {
                     lhShaderProgram.glUniform4f("color", 1.0, 1.0, 1.0, (double)max(amount));
                  }

                  ScreenQuadRenderer.submitQuad(
                     (float)count * value, (float)count2 * value2, (float)count3 * value, (float)count4 * value2, (float)window.getFramebufferWidth(), (float)window.getFramebufferHeight()
                  );
                  flag5 = true;
                  flag3 = false;
                  break label86;
               } catch (Throwable cause) {
                  lalahack.LaLaHack.LOGGER.error("Failed to render Earthhack menu shader", cause);
                  flag6 = false;
                  flag3 = false;
               } finally {
                  if (flag3) {
                     if (flag2) {
                        GlStateManager._glUseProgram(count5);
                     }

                     GlStateManager._enableBlend();
                  }
               }

               if (flag2) {
                  GlStateManager._glUseProgram(count5);
               }

               GlStateManager._enableBlend();
               return flag6;
            }

            GlStateManager._glUseProgram(count5);
            GlStateManager._enableBlend();
            return flag5;
         }

         GlStateManager._glUseProgram(count5);
         GlStateManager._enableBlend();
         return flag4;
      } else {
         return false;
      }
   }

   private static boolean bindMainFramebuffer() {
      if (constantValue.getFramebuffer().getColorAttachment() instanceof GlTexture glTexture) {
         int index = glTexture.getOrCreateFramebuffer(((GlBackend)RenderSystem.getDevice()).getBufferManager(), null);
         if (index <= 0) {
            return false;
         } else {
            Window window = constantValue.getWindow();
            GL30C.glBindFramebuffer(36160, index);
            GlStateManager._viewport(0, 0, window.getFramebufferWidth(), window.getFramebufferHeight());
            return true;
         }
      } else {
         return false;
      }
   }

   private static float getShaderTime() {
      return (float)(System.nanoTime() - timeValue) / 1.0E9F * 0.6F;
   }

   private static float max(float value) {
      return Math.max(0.0F, Math.min(1.0F, value));
   }

   private static void logCompileFailure(String text, Throwable cause) {
      lalahack.LaLaHack.LOGGER.error("Unable to compile Earthhack {} shader; vanilla rendering will be used for that surface", text, cause);
   }
}
