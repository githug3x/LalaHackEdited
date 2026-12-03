package lalahack.util.gui;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.systems.ProjectionType;
import net.minecraft.client.render.ProjectionMatrix2;
import lalahack.api.runtime.Globals;

public final class LhGuiRenderState {
   private static final ProjectionMatrix2 constantValue = new ProjectionMatrix2("oyvey-font-batch", -1000.0F, 1000.0F, true);
   private static long timeValue;

   private LhGuiRenderState() {
   }

   public static void incrementFrameCounter() {
      timeValue++;
   }

   public static long getTimeValue() {
      return timeValue;
   }

   public static void setupOrthoProjection() {
      float value = (float)Globals.mc.getWindow().getScaledWidth();
      float value2 = (float)Globals.mc.getWindow().getScaledHeight();
      GpuBufferSlice gpuBufferSlice = constantValue.set(value, value2);
      RenderSystem.setProjectionMatrix(gpuBufferSlice, ProjectionType.ORTHOGRAPHIC);
   }

   public static GpuTextureView getColorAttachmentView() {
      return Globals.mc.getFramebuffer().getColorAttachmentView();
   }

   public static GpuTextureView getDepthAttachmentView() {
      return Globals.mc.getFramebuffer().getDepthAttachmentView();
   }
}
