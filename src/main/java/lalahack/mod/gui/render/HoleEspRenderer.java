package lalahack.mod.gui.render;

import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.List;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.client.render.VertexConsumer;
import lalahack.core.render.RenderLayerRegistry;
import lalahack.util.entity.world.HoleRenderEntry;
import lalahack.util.entity.world.HoleRenderStyle;
public final class HoleEspRenderer {
   private HoleEspRenderer() {
   }

   public static void renderHoleEsp(MatrixStack matrices, Vec3d vec, List<HoleRenderEntry> list, HoleRenderStyle holeRenderStyle, boolean flag, boolean flag2, boolean flag3) {
      if (!list.isEmpty()) {
         net.minecraft.client.util.math.MatrixStack.Entry entry = matrices.peek();
         if (flag) {
            BufferBuilder buffer = null;

            for (HoleRenderEntry holeRenderEntry : list) {
               if (holeRenderEntry.countValue >>> 24 != 0) {
                  if (buffer == null) {
                     buffer = Tessellator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
                  }

                  addHoleFillQuads(buffer, entry, vec, holeRenderEntry.box, holeRenderEntry.countValue, holeRenderStyle);
               }
            }

            if (buffer != null) {
               RenderLayerRegistry.getRenderLayer().draw(buffer.end());
            }
         }

         if (flag2) {
            BufferBuilder buffer2 = null;

            for (HoleRenderEntry holeRenderEntry2 : list) {
               if (holeRenderEntry2.outlineColor >>> 24 != 0 && !(holeRenderEntry2.amount <= 0.0F)) {
                  if (buffer2 == null) {
                     buffer2 = Tessellator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.DrawMode.LINES, VertexFormats.POSITION_COLOR_NORMAL_LINE_WIDTH);
                  }

                  addHoleOutlineLines(buffer2, entry, vec, holeRenderEntry2.box, holeRenderEntry2.outlineColor, holeRenderEntry2.amount, holeRenderStyle, flag3);
               }
            }

            if (buffer2 != null) {
               RenderLayerRegistry.getRenderLayer3().draw(buffer2.end());
            }
         }
      }
   }

   static void addHoleFillQuads(VertexConsumer consumer, net.minecraft.client.util.math.MatrixStack.Entry entry, Vec3d vec, Box box, int index, HoleRenderStyle holeRenderStyle) {
      float value = (float)(box.minX - vec.x);
      float value2 = (float)(box.maxX - vec.x);
      float value3 = (float)(box.minY - vec.y);
      float value4 = (float)(box.maxY - vec.y);
      float value5 = (float)(box.minZ - vec.z);
      float value6 = (float)(box.maxZ - vec.z);
      addVertex(consumer, entry, value2, value3, value5, index);
      addVertex(consumer, entry, value2, value3, value6, index);
      addVertex(consumer, entry, value, value3, value6, index);
      addVertex(consumer, entry, value, value3, value5, index);
      if (holeRenderStyle != HoleRenderStyle.Flat && !(value4 <= value3)) {
         int index2 = holeRenderStyle == HoleRenderStyle.Glow ? index & 16777215 : index;
         addVertex(consumer, entry, value, value3, value5, index);
         addVertex(consumer, entry, value, value3, value6, index);
         addVertex(consumer, entry, value, value4, value6, index2);
         addVertex(consumer, entry, value, value4, value5, index2);
         addVertex(consumer, entry, value2, value3, value6, index);
         addVertex(consumer, entry, value2, value3, value5, index);
         addVertex(consumer, entry, value2, value4, value5, index2);
         addVertex(consumer, entry, value2, value4, value6, index2);
         addVertex(consumer, entry, value2, value3, value5, index);
         addVertex(consumer, entry, value, value3, value5, index);
         addVertex(consumer, entry, value, value4, value5, index2);
         addVertex(consumer, entry, value2, value4, value5, index2);
         addVertex(consumer, entry, value, value3, value6, index);
         addVertex(consumer, entry, value2, value3, value6, index);
         addVertex(consumer, entry, value2, value4, value6, index2);
         addVertex(consumer, entry, value, value4, value6, index2);
         if (holeRenderStyle != HoleRenderStyle.Glow) {
            addVertex(consumer, entry, value, value4, value5, index);
            addVertex(consumer, entry, value, value4, value6, index);
            addVertex(consumer, entry, value2, value4, value6, index);
            addVertex(consumer, entry, value2, value4, value5, index);
         }
      }
   }

   static void addHoleOutlineLines(VertexConsumer consumer, net.minecraft.client.util.math.MatrixStack.Entry entry, Vec3d vec, Box box, int index, float value, HoleRenderStyle holeRenderStyle, boolean flag) {
      float value2 = (float)(box.minX - vec.x);
      float value3 = (float)(box.maxX - vec.x);
      float value4 = (float)(box.minY - vec.y);
      float value5 = (float)(box.maxY - vec.y);
      float value6 = (float)(box.minZ - vec.z);
      float value7 = (float)(box.maxZ - vec.z);
      drawLine3D(consumer, entry, value2, value4, value6, value3, value4, value6, index, index, value);
      drawLine3D(consumer, entry, value3, value4, value6, value3, value4, value7, index, index, value);
      drawLine3D(consumer, entry, value3, value4, value7, value2, value4, value7, index, index, value);
      drawLine3D(consumer, entry, value2, value4, value7, value2, value4, value6, index, index, value);
      if (!(value5 <= value4) && (holeRenderStyle != HoleRenderStyle.Glow || !flag)) {
         int index2 = holeRenderStyle == HoleRenderStyle.Glow ? index & 16777215 : index;
         drawLine3D(consumer, entry, value2, value4, value6, value2, value5, value6, index, index2, value);
         drawLine3D(consumer, entry, value3, value4, value6, value3, value5, value6, index, index2, value);
         drawLine3D(consumer, entry, value3, value4, value7, value3, value5, value7, index, index2, value);
         drawLine3D(consumer, entry, value2, value4, value7, value2, value5, value7, index, index2, value);
         if (holeRenderStyle != HoleRenderStyle.Glow) {
            drawLine3D(consumer, entry, value2, value5, value6, value3, value5, value6, index, index, value);
            drawLine3D(consumer, entry, value3, value5, value6, value3, value5, value7, index, index, value);
            drawLine3D(consumer, entry, value3, value5, value7, value2, value5, value7, index, index, value);
            drawLine3D(consumer, entry, value2, value5, value7, value2, value5, value6, index, index, value);
         }
      }
   }

   private static void addVertex(VertexConsumer consumer, net.minecraft.client.util.math.MatrixStack.Entry entry, float value, float value2, float value3, int index) {
      consumer.vertex(entry.getPositionMatrix(), value, value2, value3).color(index);
   }

   private static void drawLine3D(
      VertexConsumer consumer, net.minecraft.client.util.math.MatrixStack.Entry entry, float value, float value2, float value3, float value4, float value5, float value6, int index, int index2, float value7
   ) {
      float value8 = value4 - value;
      float value9 = value5 - value2;
      float value10 = value6 - value3;
      float value11 = (float)Math.sqrt((double)(value8 * value8 + value9 * value9 + value10 * value10));
      if (!(value11 <= 0.0F)) {
         value8 /= value11;
         value9 /= value11;
         value10 /= value11;
         consumer.vertex(entry, value, value2, value3).color(index).normal(entry, value8, value9, value10).lineWidth(value7);
         consumer.vertex(entry, value4, value5, value6).color(index2).normal(entry, value8, value9, value10).lineWidth(value7);
      }
   }
}
