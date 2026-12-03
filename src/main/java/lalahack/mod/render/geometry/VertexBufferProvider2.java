package lalahack.mod.render.geometry;

import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexConsumer;
import lalahack.core.render.RenderLayerRegistry;
public class VertexBufferProvider2 implements VertexBufferProvider {
   private BufferBuilder bufferBuilder;
   private boolean flagValue;

   public VertexBufferProvider2() {
   }

   @Override
   public VertexConsumer getVertexConsumer(boolean flag) {
      if (this.bufferBuilder != null && this.flagValue != flag) {
         this.flush();
      }

      if (this.bufferBuilder == null) {
         this.flagValue = flag;
         this.bufferBuilder = Tessellator.getInstance()
            .begin(this.flagValue ? com.mojang.blaze3d.vertex.VertexFormat.DrawMode.LINES : com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS, this.flagValue ? VertexFormats.POSITION_COLOR_NORMAL_LINE_WIDTH : VertexFormats.POSITION_COLOR);
      }

      return this.bufferBuilder;
   }

   public void flush() {
      if (this.bufferBuilder != null) {
         (this.flagValue ? RenderLayerRegistry.getRenderLayer3() : RenderLayerRegistry.getRenderLayer()).draw(this.bufferBuilder.end());
         this.bufferBuilder = null;
      }
   }
}
