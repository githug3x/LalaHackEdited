package mixin.render;
import net.minecraft.entity.Entity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.ByteBuffer;
import javax.imageio.ImageIO;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.glfw.GLFWImage.Buffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import lalahack.LaLaHack;
import lalahack.api.events.lifecycle.PostTickEvent;
import lalahack.api.events.lifecycle.PreTickEvent;
import lalahack.api.runtime.Globals;
import lalahack.mod.gui.render.RoundedBlurRenderer;
import lalahack.mod.modules.client.SilentDisconnectModule;
import lalahack.mod.modules.player.SwitchEatModule;
import lalahack.mod.modules.render.DeadESPModule;
import lalahack.mod.modules.render.ShaderModule;

@Mixin({MinecraftClient.class})
public abstract class MixinMinecraft {
   @Unique
   private String lalahack$currentTitlePart = "lalahack.LaLaHack";
   @Unique
   private boolean lalahack$iconApplied = false;

   @Inject(
      method = {"disconnect(Lnet/minecraft/client/gui/screen/Screen;Z)V"},
      at = {@At("HEAD")}
   )
   private void lalahack$markManualDisconnshouldEntityAppearGlowect(Screen screen, boolean flag, CallbackInfo callbackInfo) {
      SilentDisconnectModule.cacheNetworkHandler((MinecraftClient)(Object)this);
   }

   @Inject(
      method = {"disconnect(Lnet/minecraft/client/gui/screen/Screen;ZZ)V"},
      at = {@At("HEAD")}
   )
   private void lalahack$markManualDisconnectWithProgress(Screen screen, boolean flag, boolean flag2, CallbackInfo callbackInfo) {
      SilentDisconnectModule.cacheNetworkHandler((MinecraftClient)(Object)this);
   }

   @Shadow
   public abstract void updateWindowTitle();

   @Inject(
      method = {"render"},
      at = {@At("HEAD")}
   )
   private void lalahack$runTickPre(boolean flag, CallbackInfo callbackInfo) {
      Globals.eventBus.post(new PreTickEvent());
      MinecraftClient client = (MinecraftClient)(Object)this;
      if (client.getWindow() != null) {
         if (!this.lalahack$iconApplied) {
            this.lalahack$iconApplied = true;
            lalahack$applyCustomIcon(client.getWindow().getHandle());
         }

         String now = lalahack$computeTypewriterText(System.currentTimeMillis());
         if (!now.equals(this.lalahack$currentTitlePart)) {
            this.lalahack$currentTitlePart = now;
            this.updateWindowTitle();
         }
      }
   }

   @Inject(
      method = {"render"},
      at = {@At("RETURN")}
   )
   private void lalahack$runTickPost(boolean flag, CallbackInfo callbackInfo) {
      Globals.eventBus.post(new PostTickEvent());
   }

   @Inject(
      method = {"getWindowTitle"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void didahack$windowTitle(CallbackInfoReturnable callbackInfoReturnable) {
      String text = this.lalahack$currentTitlePart;
      if (text == null) {
         text = "lalahack.LaLaHack";
      }

      callbackInfoReturnable.setReturnValue(text + "-7ff15e20-1.0.4");
   }

   @Inject(
      method = {"doItemUse"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$switchEatImmediately(CallbackInfo callbackInfo) {
      if (SwitchEatModule.isSwapEatingActive()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"onResolutionChanged"},
      at = {@At("TAIL")}
   )
   private void lalahack$resizeBlurTargets(CallbackInfo callbackInfo) {
      RoundedBlurRenderer.releaseAllResources();
   }

   @Inject(
      method = {"hasOutline"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void lalahack$selectShaderEntities(Entity entity, CallbackInfoReturnable callbackInfoReturnable) {
      if (DeadESPModule.isTrackedEntity(entity)) {
         callbackInfoReturnable.setReturnValue(false);
      } else {
         MinecraftClient client = (MinecraftClient)(Object)this;
         if (client.currentScreen != null && entity == client.player) {
            callbackInfoReturnable.setReturnValue(false);
         } else {
            ShaderModule shaderModule = ShaderModule.getShaderModule();
            if (shaderModule != null && shaderModule.isEnabled()) {
               boolean flag = shaderModule.shouldRenderEntity(entity);
               if (flag && LaLaHack.renderShaderManager != null) {
                  LaLaHack.renderShaderManager.setFlagValue2();
               }

               callbackInfoReturnable.setReturnValue(flag);
            }
         }
      }
   }

   @Unique
   private static void lalahack$applyCustomIcon(long time) {
      if (time != 0L) {
         try {
            InputStream stream = MinecraftClient.class.getResourceAsStream("/assets/lalahack/textures/title.png");
            if (stream == null) {
               stream = MinecraftClient.class.getClassLoader().getResourceAsStream("assets/lalahack/textures/title.png");
            }

            if (stream == null) {
               return;
            }

            BufferedImage bufferedImage = ImageIO.read(stream);
            stream.close();
            if (bufferedImage == null) {
               return;
            }

            int index = bufferedImage.getWidth();
            int index2 = bufferedImage.getHeight();
            int[] values = bufferedImage.getRGB(0, 0, index, index2, null, 0, index);
            ByteBuffer byteBuffer = ByteBuffer.allocateDirect(index * index2 * 4);

            for (int i = 0; i < index2; i++) {
               for (int j = 0; j < index; j++) {
                  int index3 = values[i * index + j];
                  byteBuffer.put((byte)(index3 >> 16 & 0xFF));
                  byteBuffer.put((byte)(index3 >> 8 & 0xFF));
                  byteBuffer.put((byte)(index3 & 0xFF));
                  byteBuffer.put((byte)(index3 >> 24 & 0xFF));
               }
            }

            byteBuffer.flip();
            Buffer buffer = GLFWImage.malloc(1);
            GLFWImage gLFWImage = GLFWImage.malloc();
            gLFWImage.set(index, index2, byteBuffer);
            buffer.put(0, gLFWImage);
            GLFW.glfwSetWindowIcon(time, buffer);
            buffer.free();
            gLFWImage.free();
         } catch (Throwable cause) {
         }
      }
   }

   @Unique
   private static String lalahack$computeTypewriterText(long count) {
      byte value = 8;
      long time = 2240L;
      long time2 = 2240L;
      long time3 = 6480L;
      long time4 = count % time3;
      if (time4 < time) {
         int index = (int)(time4 / 280L) + 1;
         return "lalahack.LaLaHack".substring(0, Math.min(value, index));
      } else {
         time4 -= time;
         if (time4 < 1600L) {
            return "lalahack.LaLaHack";
         } else {
            time4 -= 1600L;
            if (time4 < time2) {
               int index2 = (int)(time4 / 280L) + 1;
               int index3 = Math.max(0, value - index2);
               return "lalahack.LaLaHack".substring(0, index3);
            } else {
               return "";
            }
         }
      }
   }
}
