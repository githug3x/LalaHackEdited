package lalahack.util.domain.common.integration;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.command.OrderedRenderCommandQueueImpl;
import net.minecraft.client.render.command.CustomCommandRenderer;
import net.minecraft.client.render.command.TextCommandRenderer;
import net.minecraft.client.render.command.BatchingRenderCommandQueue;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.util.BufferAllocator;
import org.joml.Matrix4fStack;
import lalahack.core.render.ShaderOverrideSession;
import lalahack.mod.modules.render.NametagsModule;

public final class NametagRenderBridge {
   private static final OrderedRenderCommandQueueImpl constantValue = new OrderedRenderCommandQueueImpl();
   private static final TextCommandRenderer textCommandRenderer = new TextCommandRenderer();
   private static final CustomCommandRenderer customCommandRenderer = new CustomCommandRenderer();
   private static BufferAllocator bufferAllocator;
   private static net.minecraft.client.render.VertexConsumerProvider.Immediate immediateBuffers;
   private static boolean flagValue;
   private static boolean errorLogged;
   private static final String a = "Could not render Nametags text after Iris";

   private NametagRenderBridge() {
   }

   private static boolean isNametagModuleActive() {
      return NametagsModule.nametagsModule != null && NametagsModule.nametagsModule.isEnabled();
   }

   public static void beginFrame() {
      constantValue.clear();
      constantValue.onNextFrame();
      flagValue = false;
      if (!isNametagModuleActive()) {
         releaseResources();
      } else {
         try {
            flagValue = IrisPipelineBridge.isShaderPackActive();
         } catch (ReflectiveOperationException reflectiveOperationException) {
            logErrorOnce(reflectiveOperationException);
         }

         if (!flagValue) {
            releaseResources();
         }
      }
   }

   public static boolean shouldUseDeferredQueue() {
      if (!flagValue) {
         return false;
      } else {
         try {
            return IrisPipelineBridge.isDeferredActive();
         } catch (ReflectiveOperationException reflectiveOperationException) {
            logErrorOnce(reflectiveOperationException);
            return true;
         }
      }
   }

   public static OrderedRenderCommandQueue getRenderQueue(OrderedRenderCommandQueue orderedRenderCommandQueue) {
      return (OrderedRenderCommandQueue)(flagValue ? constantValue : orderedRenderCommandQueue);
   }

   public static MatrixStack getCombinedMatrix(MatrixStack matrices) {
      if (!flagValue) {
         return matrices;
      } else {
         MatrixStack matrices2 = new MatrixStack();
         matrices2.multiplyPositionMatrix(RenderSystem.getModelViewStack());
         matrices2.multiplyPositionMatrix(matrices.peek().getPositionMatrix());
         return matrices2;
      }
   }

   public static void endFrame() {
      if (flagValue) {
         flagValue = false;
         if (!isNametagModuleActive()) {
            constantValue.clear();
         } else {
            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride;
            GpuTextureView gpuTextureView2 = RenderSystem.outputDepthTextureOverride;
            Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
            matrix4fStack.pushMatrix();

            try (ShaderOverrideSession shaderOverrideSession = IrisPipelineBridge.beginShaderOverride()) {
               matrix4fStack.identity();
               RenderSystem.outputColorTextureOverride = framebuffer.getColorAttachmentView();
               RenderSystem.outputDepthTextureOverride = framebuffer.getDepthAttachmentView();
               if (immediateBuffers == null) {
                  bufferAllocator = new BufferAllocator(65536);
                  immediateBuffers = VertexConsumerProvider.immediate(bufferAllocator);
               }

               ObjectIterator objectIterator = constantValue.getBatchingQueues().values().iterator();

               while (objectIterator.hasNext()) {
                  BatchingRenderCommandQueue batchingRenderCommandQueue = (BatchingRenderCommandQueue)objectIterator.next();
                  textCommandRenderer.render(batchingRenderCommandQueue, immediateBuffers);
                  customCommandRenderer.render(batchingRenderCommandQueue, immediateBuffers);
               }

               immediateBuffers.draw();
               errorLogged = false;
            } catch (RuntimeException | ReflectiveOperationException reflectiveOperationException) {
               logErrorOnce(reflectiveOperationException);
               releaseResources();
            } finally {
               RenderSystem.outputColorTextureOverride = gpuTextureView;
               RenderSystem.outputDepthTextureOverride = gpuTextureView2;
               matrix4fStack.popMatrix();
               constantValue.clear();
            }
         }
      }
   }

   private static void releaseResources() {
      immediateBuffers = null;
      if (bufferAllocator != null) {
         bufferAllocator.close();
      }

      bufferAllocator = null;
   }

   private static void logErrorOnce(Exception cause) {
      if (!errorLogged) {
         errorLogged = true;
         lalahack.LaLaHack.LOGGER.error(a, cause);
      }
   }
}
