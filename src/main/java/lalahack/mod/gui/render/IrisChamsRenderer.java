package lalahack.mod.gui.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.BuiltBuffer;
import org.joml.Matrix4fStack;
import lalahack.core.render.RenderLayerRegistry;
import lalahack.mod.modules.render.ChamsModule;
import lalahack.mod.modules.render.CrystalChamsModule;
import lalahack.util.domain.common.integration.IrisPipelineBridge;
import lalahack.util.render.graphics.ChamsBufferSlot;

public final class IrisChamsRenderer {
   private static final ChamsBufferSlot[] chamsBufferSlotArray = new ChamsBufferSlot[]{
      new ChamsBufferSlot(false, true), new ChamsBufferSlot(false, false), new ChamsBufferSlot(true, true), new ChamsBufferSlot(true, false)
   };
   private static boolean flagValue;
   private static boolean irisDetectionWarned;
   private static boolean flushErrorLogged;

   private IrisChamsRenderer() {
   }

   private static boolean isAnyChamsEnabled() {
      return ChamsModule.INSTANCE != null && ChamsModule.INSTANCE.isEnabled()
         || CrystalChamsModule.INSTANCE != null && CrystalChamsModule.INSTANCE.isEnabled();
   }

   public static void ensureChamsBuffers() {
      resetBufferSlots();
      flagValue = false;
      if (!isAnyChamsEnabled()) {
         for (ChamsBufferSlot chamsBufferSlot : chamsBufferSlotArray) {
            if (chamsBufferSlot.bufferAllocator != null) {
               chamsBufferSlot.bufferAllocator.close();
            }

            chamsBufferSlot.bufferAllocator = null;
         }
      } else {
         try {
            flagValue = IrisPipelineBridge.isShaderPackActive();
         } catch (ReflectiveOperationException reflectiveOperationException) {
            if (!irisDetectionWarned) {
               irisDetectionWarned = true;
               lalahack.LaLaHack.LOGGER.warn("Could not detect Iris for Chams", reflectiveOperationException);
            }
         }
      }
   }

   public static boolean isFlagValue() {
      return flagValue;
   }

   public static boolean isShadowPassActive() {

      try {
         return IrisPipelineBridge.isDeferredActive();
      } catch (ReflectiveOperationException reflectiveOperationException) {
         if (!irisDetectionWarned) {
            irisDetectionWarned = true;
            lalahack.LaLaHack.LOGGER.warn("Could not inspect Iris shadow pass for Chams", reflectiveOperationException);
         }

         return true;
      }
   }

   public static VertexConsumer getChamsBuffer(boolean flag, boolean flag2) {
      ChamsBufferSlot chamsBufferSlot = chamsBufferSlotArray[(flag ? 2 : 0) + (flag2 ? 0 : 1)];
      if (chamsBufferSlot.bufferAllocator == null) {
         chamsBufferSlot.bufferAllocator = new BufferAllocator(65536);
      }

      if (chamsBufferSlot.bufferBuilder == null) {
         chamsBufferSlot.bufferBuilder = new BufferBuilder(
            chamsBufferSlot.bufferAllocator, flag ? com.mojang.blaze3d.vertex.VertexFormat.DrawMode.LINES : com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS, flag ? VertexFormats.POSITION_COLOR_NORMAL_LINE_WIDTH : VertexFormats.POSITION_COLOR
         );
      }

      return chamsBufferSlot.bufferBuilder;
   }

   public static void flushChamsBuffer() {
      if (flagValue) {
         flagValue = false;
         if (!isAnyChamsEnabled()) {
            resetBufferSlots();
         } else {
            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride;
            GpuTextureView gpuTextureView2 = RenderSystem.outputDepthTextureOverride;
            Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
            matrix4fStack.pushMatrix();

            try {
               matrix4fStack.identity();
               RenderSystem.outputColorTextureOverride = framebuffer.getColorAttachmentView();
               RenderSystem.outputDepthTextureOverride = framebuffer.getDepthAttachmentView();

               for (ChamsBufferSlot chamsBufferSlot : chamsBufferSlotArray) {
                  if (chamsBufferSlot.bufferBuilder != null) {
                     BuiltBuffer builtBuffer = chamsBufferSlot.bufferBuilder.endNullable();
                     chamsBufferSlot.bufferBuilder = null;
                     if (builtBuffer != null) {
                        (chamsBufferSlot.flagValue ? RenderLayerRegistry.getLineRenderLayer(chamsBufferSlot.depthEnabled) : RenderLayerRegistry.getFillRenderLayer(chamsBufferSlot.depthEnabled)).draw(builtBuffer);
                     }
                  }
               }

               flushErrorLogged = false;
            } catch (RuntimeException runtimeException) {
               if (!flushErrorLogged) {
                  flushErrorLogged = true;
                  lalahack.LaLaHack.LOGGER.error("Failed to draw Chams after Iris world rendering", runtimeException);
               }
            } finally {
               RenderSystem.outputColorTextureOverride = gpuTextureView;
               RenderSystem.outputDepthTextureOverride = gpuTextureView2;
               matrix4fStack.popMatrix();
               resetBufferSlots();
            }
         }
      }
   }

   private static void resetBufferSlots() {
      ChamsBufferSlot[] value = chamsBufferSlotArray;

      for (ChamsBufferSlot chamsBufferSlot : value) {
         chamsBufferSlot.bufferBuilder = null;
         if (chamsBufferSlot.bufferAllocator != null) {
            chamsBufferSlot.bufferAllocator.clear();
         }
      }
   }
}
