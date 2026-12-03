package lalahack.mod.gui.render;

import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.awt.Color;
import java.util.Collection;
import java.util.List;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import lalahack.core.render.RenderLayerRegistry;
import lalahack.util.entity.player.EntityTrailPath;
public final class PredictionLineRenderer {
   private PredictionLineRenderer() {
   }

   public static void renderTrails(MatrixStack matrices, Collection<EntityTrailPath> collection, Color color, float value) {
      if (matrices != null && collection != null && !collection.isEmpty() && color != null && !(value <= 0.0F)) {
         Vec3d vec = MinecraftClient.getInstance().getEntityRenderDispatcher().camera.getCameraPos();
         BufferBuilder buffer = Tessellator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.DrawMode.LINES, VertexFormats.POSITION_COLOR_NORMAL_LINE_WIDTH);
         net.minecraft.client.util.math.MatrixStack.Entry entry = matrices.peek();
         int index = color.getRGB();
         boolean flag = false;

         for (EntityTrailPath entityTrailPath : collection) {
            List list = entityTrailPath.getListValue();

            for (int i = 1; i < list.size(); i++) {
               Vec3d vec2 = (Vec3d)list.get(i - 1);
               Vec3d vec3 = (Vec3d)list.get(i);
               if (!(vec2.squaredDistanceTo(vec3) <= 1.0E-8)) {
                  float value2 = (float)(vec2.x - vec.x);
                  float value3 = (float)(vec2.y - vec.y);
                  float value4 = (float)(vec2.z - vec.z);
                  float value5 = (float)(vec3.x - vec.x);
                  float value6 = (float)(vec3.y - vec.y);
                  float value7 = (float)(vec3.z - vec.z);
                  float value8 = value5 - value2;
                  float value9 = value6 - value3;
                  float value10 = value7 - value4;
                  buffer.vertex(entry, value2, value3, value4).color(index).normal(entry, value8, value9, value10).lineWidth(value);
                  buffer.vertex(entry, value5, value6, value7).color(index).normal(entry, value8, value9, value10).lineWidth(value);
                  flag = true;
               }
            }
         }

         if (flag) {
            RenderLayerRegistry.getRenderLayer3().draw(buffer.end());
         }
      }
   }
}
