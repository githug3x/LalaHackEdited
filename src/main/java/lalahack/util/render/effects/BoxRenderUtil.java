package lalahack.util.render.effects;

import java.util.List;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.client.render.VertexConsumer;
import lalahack.mod.render.geometry.VertexBufferProvider;
import lalahack.mod.render.geometry.VertexBufferProvider2;
public final class BoxRenderUtil {
   private static final int[] intArray = new int[]{0, 1, 5, 4, 2, 6, 7, 3, 0, 2, 3, 1, 1, 3, 7, 5, 4, 5, 7, 6, 0, 4, 6, 2};
   private static final int[] edgeVertexIndices = new int[]{0, 1, 1, 5, 5, 4, 4, 0, 0, 2, 1, 3, 5, 7, 4, 6, 2, 3, 3, 7, 7, 6, 6, 2};

   private BoxRenderUtil() {
   }

   public static void renderBoxes(MatrixStack matrices, Vec3d vec, List<BoxRenderData> list) {
      VertexBufferProvider2 vertexBufferProvider2 = new VertexBufferProvider2();

      for (BoxRenderData boxRenderData : list) {
         writeBoxVertices(vertexBufferProvider2, matrices.peek(), vec, boxRenderData);
      }

      vertexBufferProvider2.flush();
   }

   static void writeBoxVertices(VertexBufferProvider vertexBufferProvider, net.minecraft.client.util.math.MatrixStack.Entry entry, Vec3d vec, BoxRenderData boxRenderData) {
      Box box = boxRenderData.box;
      float value = (float)(box.minX - vec.x);
      float value2 = (float)(box.maxX - vec.x);
      float value3 = (float)(box.minY - vec.y);
      float value4 = (float)(box.maxY - vec.y);
      float value5 = (float)(box.minZ - vec.z);
      float value6 = (float)(box.maxZ - vec.z);
      if (boxRenderData.countValue >>> 24 != 0) {
         writeCubeVertices(vertexBufferProvider.getVertexConsumer(false), entry, value, value3, value5, value2, value4, value6, boxRenderData.countValue, boxRenderData.countValue, boxRenderData.flagValue ? 4 : 24);
      }

      if (boxRenderData.outlineColor >>> 24 != 0 && boxRenderData.amount > 0.0F && (boxRenderData.flagValue || box.maxY > box.minY)) {
         VertexConsumer consumer = vertexBufferProvider.getVertexConsumer(true);
         int index = boxRenderData.flagValue ? 8 : edgeVertexIndices.length;

         for (byte value7 = 0; value7 < index; value7 += 2) {
            int index2 = edgeVertexIndices[value7];
            int index3 = edgeVertexIndices[value7 + 1];
            float value8 = (index2 & 1) == 0 ? value : value2;
            float value9 = (index3 & 1) == 0 ? value : value2;
            float value10 = (index2 & 2) == 0 ? value3 : value4;
            float value11 = (index3 & 2) == 0 ? value3 : value4;
            float value12 = (index2 & 4) == 0 ? value5 : value6;
            float value13 = (index3 & 4) == 0 ? value5 : value6;
            consumer.vertex(entry, value8, value10, value12)
               .color(boxRenderData.outlineColor)
               .normal(entry, value9 - value8, value11 - value10, value13 - value12)
               .lineWidth(boxRenderData.amount);
            consumer.vertex(entry, value9, value11, value13)
               .color(boxRenderData.outlineColor)
               .normal(entry, value9 - value8, value11 - value10, value13 - value12)
               .lineWidth(boxRenderData.amount);
         }
      }

      if (boxRenderData.flagValue && boxRenderData.glowColor >>> 24 != 0 && box.maxY > box.minY) {
         writeCubeVertices(vertexBufferProvider.getVertexConsumer(false), entry, value, value3, value5, value2, value4, value6, boxRenderData.glowColor, 0, 24);
      }
   }

   private static void writeCubeVertices(
      VertexConsumer consumer, net.minecraft.client.util.math.MatrixStack.Entry entry, float amount, float amount2, float amount3, float amount4, float amount5, float amount6, int count, int count2, int count3
   ) {
      for (int i = 0; i < count3; i++) {
         int index = intArray[i];
         consumer.vertex(entry.getPositionMatrix(), (index & 1) == 0 ? amount : amount4, (index & 2) == 0 ? amount2 : amount5, (index & 4) == 0 ? amount3 : amount6)
            .color((index & 2) == 0 ? count : count2);
      }
   }
}
