package lalahack.util.render.effects;

import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.awt.Color;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3x2f;
import lalahack.api.runtime.Globals;
import lalahack.core.render.RenderLayerRegistry;
import lalahack.mod.gui.text.CustomFontRenderer;
import lalahack.util.render.graphics.GradientQuadRenderState;
public class Render2DUtil implements Globals {
   public static void drawRect(DrawContext context, float value, float value2, float value3, float value4, int index) {
      int index2 = Math.round(value);
      int index3 = Math.round(value2);
      int index4 = Math.round(value3);
      int index5 = Math.round(value4);
      context.fill(index2, index3, index4, index5, index);
   }

   public static void drawBorder(DrawContext context, float value, float value2, float value3, float value4, int index, float value5) {
      int index2 = Math.max(1, Math.round(value5));
      context.fill(Math.round(value), Math.round(value2), Math.round(value3), Math.round(value2) + index2, index);
      context.fill(Math.round(value3) - index2, Math.round(value2), Math.round(value3), Math.round(value4), index);
      context.fill(Math.round(value), Math.round(value4) - index2, Math.round(value3), Math.round(value4), index);
      context.fill(Math.round(value), Math.round(value2), Math.round(value) + index2, Math.round(value4), index);
   }

   public static void drawVerticalGradientRect(DrawContext context, float value, float value2, float value3, float value4, Color color, Color color2) {
      int index = Math.round(value);
      int index2 = Math.round(value2);
      int index3 = Math.round(value3);
      int index4 = Math.round(value4);
      drawGradientQuad(context, index, index2, index3, index4, color.hashCode(), color.hashCode(), color2.hashCode(), color2.hashCode());
   }

   public static void drawHorizontalGradientRect(DrawContext context, float value, float value2, float value3, float value4, Color color, Color color2) {
      int index = Math.round(value);
      int index2 = Math.round(value2);
      int index3 = Math.round(value3);
      int index4 = Math.round(value4);
      drawGradientQuad(context, index, index2, index3, index4, color.hashCode(), color2.hashCode(), color2.hashCode(), color.hashCode());
   }

   public static void drawGradientQuad(DrawContext context, int index, int index2, int index3, int index4, int index5, int index6, int index7, int index8) {
      context.state
         .addSimpleElement(
            new GradientQuadRenderState(
               RenderPipelines.GUI,
               TextureSetup.empty(),
               new Matrix3x2f(context.getMatrices()),
               index,
               index2,
               index3,
               index4,
               index5,
               index6,
               index7,
               index8,
               context.scissorStack.peekLast()
            )
         );
   }

   public static void drawRectInWorld(MatrixStack matrices, float value, float value2, float value3, float value4, int index) {
      drawRectRaw(matrices, value, value2, value3, value4, index);
   }

   public static void drawBorderLines(MatrixStack matrices, float value, float value2, float value3, float value4, int index, float value5) {
      drawHorizontalLineWithThickness(matrices, value, value3, value2, index, value5);
      drawVerticalLineWithThickness(matrices, value3, value2, value4, index, value5);
      drawHorizontalLineWithThickness(matrices, value, value3, value4, index, value5);
      drawVerticalLineWithThickness(matrices, value, value2, value4, index, value5);
   }

   protected static void drawHorizontalLine(MatrixStack matrices, float value, float value2, float value3, int index) {
      if (value2 < value) {
         float value4 = value;
         value = value2;
         value2 = value4;
      }

      drawRectRaw(matrices, value, value3, value2 + 1.0F, value3 + 1.0F, index);
   }

   protected static void drawVerticalLine(MatrixStack matrices, float value, float value2, float value3, int index) {
      if (value3 < value2) {
         float value4 = value2;
         value2 = value3;
         value3 = value4;
      }

      drawRectRaw(matrices, value, value2 + 1.0F, value + 1.0F, value3, index);
   }

   protected static void drawHorizontalLineWithThickness(MatrixStack matrices, float value, float value2, float value3, int index, float value4) {
      if (value2 < value) {
         float value5 = value;
         value = value2;
         value2 = value5;
      }

      drawRectRaw(matrices, value, value3, value2 + value4, value3 + value4, index);
   }

   protected static void drawVerticalLineWithThickness(MatrixStack matrices, float value, float value2, float value3, int index, float value4) {
      if (value3 < value2) {
         float value5 = value2;
         value2 = value3;
         value3 = value5;
      }

      drawRectRaw(matrices, value, value2 + value4, value + value4, value3, index);
   }

   public static void drawRectRaw(MatrixStack matrices, float value, float value2, float value3, float value4, int index) {
      if (value < value3) {
         float value5 = value;
         value = value3;
         value3 = value5;
      }

      if (value2 < value4) {
         float value6 = value2;
         value2 = value4;
         value4 = value6;
      }

      float value7 = (float)(index >> 24 & 0xFF) / 255.0F;
      float value8 = (float)(index >> 16 & 0xFF) / 255.0F;
      float value9 = (float)(index >> 8 & 0xFF) / 255.0F;
      float value10 = (float)(index & 0xFF) / 255.0F;
      BufferBuilder buffer = Tessellator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
      buffer.vertex(matrices.peek().getPositionMatrix(), value, value4, 0.0F).color(value8, value9, value10, value7);
      buffer.vertex(matrices.peek().getPositionMatrix(), value3, value4, 0.0F).color(value8, value9, value10, value7);
      buffer.vertex(matrices.peek().getPositionMatrix(), value3, value2, 0.0F).color(value8, value9, value10, value7);
      buffer.vertex(matrices.peek().getPositionMatrix(), value, value2, 0.0F).color(value8, value9, value10, value7);
      RenderLayerRegistry.getRenderLayer().draw(buffer.end());
   }

   public static void drawHorizontalGradientQuad(MatrixStack matrices, float value, float value2, float value3, float value4, Color color, Color color2) {
      BufferBuilder buffer = Tessellator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
      buffer.vertex(matrices.peek().getPositionMatrix(), value, value2, 0.0F)
         .color((float)color.getRed() / 255.0F, (float)color.getGreen() / 255.0F, (float)color.getBlue() / 255.0F, (float)color.getAlpha() / 255.0F);
      buffer.vertex(matrices.peek().getPositionMatrix(), value, value4, 0.0F)
         .color((float)color.getRed() / 255.0F, (float)color.getGreen() / 255.0F, (float)color.getBlue() / 255.0F, (float)color.getAlpha() / 255.0F);
      buffer.vertex(matrices.peek().getPositionMatrix(), value3, value4, 0.0F)
         .color((float)color2.getRed() / 255.0F, (float)color2.getGreen() / 255.0F, (float)color2.getBlue() / 255.0F, (float)color2.getAlpha() / 255.0F);
      buffer.vertex(matrices.peek().getPositionMatrix(), value3, value2, 0.0F)
         .color((float)color2.getRed() / 255.0F, (float)color2.getGreen() / 255.0F, (float)color2.getBlue() / 255.0F, (float)color2.getAlpha() / 255.0F);
      RenderLayerRegistry.getRenderLayer().draw(buffer.end());
   }

   public static void drawVerticalGradientQuad(MatrixStack matrices, float value, float value2, float value3, float value4, Color color, Color color2) {
      BufferBuilder buffer = Tessellator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
      buffer.vertex(matrices.peek().getPositionMatrix(), value, value2, 0.0F)
         .color((float)color.getRed() / 255.0F, (float)color.getGreen() / 255.0F, (float)color.getBlue() / 255.0F, (float)color.getAlpha() / 255.0F);
      buffer.vertex(matrices.peek().getPositionMatrix(), value, value4, 0.0F)
         .color((float)color2.getRed() / 255.0F, (float)color2.getGreen() / 255.0F, (float)color2.getBlue() / 255.0F, (float)color2.getAlpha() / 255.0F);
      buffer.vertex(matrices.peek().getPositionMatrix(), value3, value4, 0.0F)
         .color((float)color2.getRed() / 255.0F, (float)color2.getGreen() / 255.0F, (float)color2.getBlue() / 255.0F, (float)color2.getAlpha() / 255.0F);
      buffer.vertex(matrices.peek().getPositionMatrix(), value3, value2, 0.0F)
         .color((float)color.getRed() / 255.0F, (float)color.getGreen() / 255.0F, (float)color.getBlue() / 255.0F, (float)color.getAlpha() / 255.0F);
      RenderLayerRegistry.getRenderLayer().draw(buffer.end());
   }

   public static void drawBoxOutline(MatrixStack matrices, Box box, Color color) {
      drawBoxFill(matrices, box, color, false);
   }

   public static void drawBoxFill(MatrixStack matrices, Box box, Color color, boolean flag) {
      float value = (float)(box.minX - mc.getEntityRenderDispatcher().camera.getCameraPos().getX());
      float value2 = (float)(box.minY - mc.getEntityRenderDispatcher().camera.getCameraPos().getY());
      float value3 = (float)(box.minZ - mc.getEntityRenderDispatcher().camera.getCameraPos().getZ());
      float value4 = (float)(box.maxX - mc.getEntityRenderDispatcher().camera.getCameraPos().getX());
      float value5 = (float)(box.maxY - mc.getEntityRenderDispatcher().camera.getCameraPos().getY());
      float value6 = (float)(box.maxZ - mc.getEntityRenderDispatcher().camera.getCameraPos().getZ());
      BufferBuilder buffer = Tessellator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
      buffer.vertex(matrices.peek().getPositionMatrix(), value, value2, value3).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value4, value2, value3).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value4, value2, value6).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value, value2, value6).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value, value5, value3).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value, value5, value6).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value4, value5, value6).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value4, value5, value3).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value, value2, value3).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value, value5, value3).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value4, value5, value3).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value4, value2, value3).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value4, value2, value3).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value4, value5, value3).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value4, value5, value6).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value4, value2, value6).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value, value2, value6).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value4, value2, value6).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value4, value5, value6).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value, value5, value6).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value, value2, value3).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value, value2, value6).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value, value5, value6).color(color.getRGB());
      buffer.vertex(matrices.peek().getPositionMatrix(), value, value5, value3).color(color.getRGB());
      RenderLayerRegistry.getFillRenderLayer(flag).draw(buffer.end());
   }

   public static void drawBoxBottomFace(MatrixStack matrices, Box box, Color color) {
      float value = (float)(box.minX - mc.getEntityRenderDispatcher().camera.getCameraPos().getX());
      float value2 = (float)(box.minY - mc.getEntityRenderDispatcher().camera.getCameraPos().getY());
      float value3 = (float)(box.minZ - mc.getEntityRenderDispatcher().camera.getCameraPos().getZ());
      float value4 = (float)(box.maxX - mc.getEntityRenderDispatcher().camera.getCameraPos().getX());
      float value5 = (float)(box.maxZ - mc.getEntityRenderDispatcher().camera.getCameraPos().getZ());
      BufferBuilder buffer = Tessellator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
      net.minecraft.client.util.math.MatrixStack.Entry entry = matrices.peek();
      buffer.vertex(entry.getPositionMatrix(), value, value2, value3).color(color.getRGB());
      buffer.vertex(entry.getPositionMatrix(), value4, value2, value3).color(color.getRGB());
      buffer.vertex(entry.getPositionMatrix(), value4, value2, value5).color(color.getRGB());
      buffer.vertex(entry.getPositionMatrix(), value, value2, value5).color(color.getRGB());
      RenderLayerRegistry.getRenderLayer().draw(buffer.end());
   }

   public static void drawBoxBottomOutlineWithWidth(MatrixStack matrices, Box box, Color color, float value) {
      float value2 = (float)(box.minX - mc.getEntityRenderDispatcher().camera.getCameraPos().getX());
      float value3 = (float)(box.minY - mc.getEntityRenderDispatcher().camera.getCameraPos().getY());
      float value4 = (float)(box.minZ - mc.getEntityRenderDispatcher().camera.getCameraPos().getZ());
      float value5 = (float)(box.maxX - mc.getEntityRenderDispatcher().camera.getCameraPos().getX());
      float value6 = (float)(box.maxZ - mc.getEntityRenderDispatcher().camera.getCameraPos().getZ());
      BufferBuilder buffer = Tessellator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.DrawMode.LINES, VertexFormats.POSITION_COLOR_NORMAL_LINE_WIDTH);
      net.minecraft.client.util.math.MatrixStack.Entry entry = matrices.peek();
      int index = color.getRGB();
      addLineVertices(buffer, entry, index, value, (double)value2, (double)value3, (double)value4, (double)value5, (double)value3, (double)value4);
      addLineVertices(buffer, entry, index, value, (double)value5, (double)value3, (double)value4, (double)value5, (double)value3, (double)value6);
      addLineVertices(buffer, entry, index, value, (double)value5, (double)value3, (double)value6, (double)value2, (double)value3, (double)value6);
      addLineVertices(buffer, entry, index, value, (double)value2, (double)value3, (double)value6, (double)value2, (double)value3, (double)value4);
      RenderLayerRegistry.getRenderLayer3().draw(buffer.end());
   }

   public static void drawBoxGradientFill(MatrixStack matrices, Box box, Color color, Color color2) {
      if (!(box.maxX <= box.minX) && !(box.maxY <= box.minY) && !(box.maxZ <= box.minZ)) {
         float value = (float)(box.minX - mc.getEntityRenderDispatcher().camera.getCameraPos().getX());
         float value2 = (float)(box.minY - mc.getEntityRenderDispatcher().camera.getCameraPos().getY());
         float value3 = (float)(box.minZ - mc.getEntityRenderDispatcher().camera.getCameraPos().getZ());
         float value4 = (float)(box.maxX - mc.getEntityRenderDispatcher().camera.getCameraPos().getX());
         float value5 = (float)(box.maxY - mc.getEntityRenderDispatcher().camera.getCameraPos().getY());
         float value6 = (float)(box.maxZ - mc.getEntityRenderDispatcher().camera.getCameraPos().getZ());
         BufferBuilder buffer = Tessellator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
         net.minecraft.client.util.math.MatrixStack.Entry entry = matrices.peek();
         int index = color.getRGB();
         int index2 = color2.getRGB();
         buffer.vertex(entry.getPositionMatrix(), value, value2, value3).color(index);
         buffer.vertex(entry.getPositionMatrix(), value4, value2, value3).color(index);
         buffer.vertex(entry.getPositionMatrix(), value4, value2, value6).color(index);
         buffer.vertex(entry.getPositionMatrix(), value, value2, value6).color(index);
         buffer.vertex(entry.getPositionMatrix(), value, value5, value3).color(index2);
         buffer.vertex(entry.getPositionMatrix(), value, value5, value6).color(index2);
         buffer.vertex(entry.getPositionMatrix(), value4, value5, value6).color(index2);
         buffer.vertex(entry.getPositionMatrix(), value4, value5, value3).color(index2);
         buffer.vertex(entry.getPositionMatrix(), value, value2, value3).color(index);
         buffer.vertex(entry.getPositionMatrix(), value, value5, value3).color(index2);
         buffer.vertex(entry.getPositionMatrix(), value4, value5, value3).color(index2);
         buffer.vertex(entry.getPositionMatrix(), value4, value2, value3).color(index);
         buffer.vertex(entry.getPositionMatrix(), value4, value2, value3).color(index);
         buffer.vertex(entry.getPositionMatrix(), value4, value5, value3).color(index2);
         buffer.vertex(entry.getPositionMatrix(), value4, value5, value6).color(index2);
         buffer.vertex(entry.getPositionMatrix(), value4, value2, value6).color(index);
         buffer.vertex(entry.getPositionMatrix(), value, value2, value6).color(index);
         buffer.vertex(entry.getPositionMatrix(), value4, value2, value6).color(index);
         buffer.vertex(entry.getPositionMatrix(), value4, value5, value6).color(index2);
         buffer.vertex(entry.getPositionMatrix(), value, value5, value6).color(index2);
         buffer.vertex(entry.getPositionMatrix(), value, value2, value3).color(index);
         buffer.vertex(entry.getPositionMatrix(), value, value2, value6).color(index);
         buffer.vertex(entry.getPositionMatrix(), value, value5, value6).color(index2);
         buffer.vertex(entry.getPositionMatrix(), value, value5, value3).color(index2);
         RenderLayerRegistry.getRenderLayer().draw(buffer.end());
      }
   }

   public static void drawBoxOutline(MatrixStack matrices, Vec3d vec, Color color) {
      drawBoxOutline(matrices, Box.from(vec), color);
   }

   public static void drawBoxOutline(MatrixStack matrices, BlockPos pos, Color color) {
      drawBoxOutline(matrices, new Box(pos), color);
   }

   public static void drawBoxOutlineWithWidth(MatrixStack matrices, Box box, Color color, float value) {
      drawBoxOutlineRaw(matrices, box, color, value, false);
   }

   public static void drawBoxOutlineRaw(MatrixStack matrices, Box box, Color color, float value, boolean flag) {
      drawShapeOutlineImpl(matrices, VoxelShapes.cuboid(box), color, value, flag);
   }

   public static void drawShapeOutline(MatrixStack matrices, VoxelShape voxelShape, Color color, float value) {
      drawShapeOutlineImpl(matrices, voxelShape, color, value, false);
   }

   public static void drawShapeOutlineImpl(MatrixStack matrices, VoxelShape voxelShape, Color color, float value, boolean flag) {
      if (!voxelShape.isEmpty()
         && !(voxelShape.getBoundingBox().getLengthX() <= 0.0)
         && !(voxelShape.getBoundingBox().getLengthY() <= 0.0)
         && !(voxelShape.getBoundingBox().getLengthZ() <= 0.0)) {
         Vec3d vec = mc.getEntityRenderDispatcher().camera.getCameraPos();
         BufferBuilder buffer = Tessellator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.DrawMode.LINES, VertexFormats.POSITION_COLOR_NORMAL_LINE_WIDTH);
         net.minecraft.client.util.math.MatrixStack.Entry entry = matrices.peek();
         int index = color.getRGB();
         voxelShape.forEachEdge((x1, y1, z1, x2, y2, z2) -> addShapeEdgeLine(buffer, entry, index, value, vec, x1, y1, z1, x2, y2, z2));
         RenderLayerRegistry.getLineRenderLayer(flag).draw(buffer.end());
      }
   }

   private static void addLineVertices(
      BufferBuilder buffer, net.minecraft.client.util.math.MatrixStack.Entry entry, int index, float value, double value2, double value3, double value4, double value5, double value6, double value7
   ) {
      float value8 = (float)(value5 - value2);
      float value9 = (float)(value6 - value3);
      float value10 = (float)(value7 - value4);
      buffer.vertex(entry, (float)value2, (float)value3, (float)value4).color(index).normal(entry, value8, value9, value10).lineWidth(value);
      buffer.vertex(entry, (float)value5, (float)value6, (float)value7).color(index).normal(entry, value8, value9, value10).lineWidth(value);
   }

   public static void drawBoxOutlineWithWidth(MatrixStack matrices, Vec3d vec, Color color, float value) {
      drawBoxOutlineWithWidth(matrices, Box.from(vec), color, value);
   }

   public static void drawBoxOutlineWithWidth(MatrixStack matrices, BlockPos pos, Color color, float value) {
      drawBoxOutlineWithWidth(matrices, new Box(pos), color, value);
   }

   public static MatrixStack buildBillboardMatrix(Vec3d vec) {
      MatrixStack matrices = new MatrixStack();
      Camera camera = mc.gameRenderer.getCamera();
      matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camera.getYaw() + 180.0F));
      matrices.translate(
         vec.getX() - camera.getCameraPos().x,
         vec.getY() - camera.getCameraPos().y,
         vec.getZ() - camera.getCameraPos().z
      );
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
      matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
      return matrices;
   }

   public static void drawText3D(Vec3d vec, String text, float value, float value2, int index, boolean flag) {
      if (text != null && !text.isEmpty()) {
         MatrixStack matrices = buildBillboardMatrix(vec);
         matrices.scale(-0.025F * value, -0.025F * value, 0.025F);
         net.minecraft.client.render.VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
         if (lalahack.LaLaHack.fontManager != null && !lalahack.LaLaHack.fontManager.isFontDisabled()) {
            CustomFontRenderer customFontRenderer = lalahack.LaLaHack.fontManager.getFontRenderer();
            int index2 = Math.round((float)customFontRenderer.getStringWidth(text) / 4.0F / 2.0F);
            float value3 = customFontRenderer.getTextHeight(text) / 4.0F;
            matrices.push();
            matrices.scale(0.25F, 0.25F, 1.0F);
            customFontRenderer.drawStringImmediate(matrices, immediate, text, (float)(-index2) - value3 - value2 * 4.0F, 0.0F, index, flag);
            matrices.pop();
            immediate.draw(RenderLayerRegistry.getFontRenderLayer(customFontRenderer.getIdentifier()));
         } else {
            int index3 = mc.textRenderer.getWidth(text) / 2;
            mc.textRenderer
               .draw(text, (float)(-index3) - value2, 0.0F, index, flag, matrices.peek().getPositionMatrix(), immediate, net.minecraft.client.font.TextRenderer.TextLayerType.SEE_THROUGH, 0, 15728880);
            immediate.draw();
         }
      }
   }

   private static void addShapeEdgeLine(
      BufferBuilder buffer, net.minecraft.client.util.math.MatrixStack.Entry entry, int index, float value, Vec3d vec, double value2, double value3, double value4, double value5, double value6, double value7
   ) {
      addLineVertices(
         buffer,
         entry,
         index,
         value,
         value2 - vec.x,
         value3 - vec.y,
         value4 - vec.z,
         value5 - vec.x,
         value6 - vec.y,
         value7 - vec.z
      );
   }
}
