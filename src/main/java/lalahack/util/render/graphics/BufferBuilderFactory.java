package lalahack.util.render.graphics;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteOrder;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import lalahack.mod.gui.render.DirectionalLineRenderer;
import lalahack.mod.gui.text.TexturedQuadRenderer;
import lalahack.mod.render.geometry.ColorQuadBatch;
import lalahack.mod.render.geometry.ImmediateVertexChannel;
import lalahack.mod.render.geometry.QuadVertexWriter;
import lalahack.mod.render.geometry.TriangleStripVertexWriter;

public final class BufferBuilderFactory {
   private static final boolean flagValue = ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN;
   private static final ImmediateVertexChannel constantValue = new ImmediateVertexChannel(VertexFormats.POSITION_COLOR, com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS);
   private static final ImmediateVertexChannel triangleStripChannel = new ImmediateVertexChannel(VertexFormats.POSITION_COLOR, com.mojang.blaze3d.vertex.VertexFormat.DrawMode.TRIANGLE_STRIP);
   private static final ImmediateVertexChannel triangleFanChannel = new ImmediateVertexChannel(VertexFormats.POSITION_COLOR, com.mojang.blaze3d.vertex.VertexFormat.DrawMode.TRIANGLE_FAN);
   private static final ImmediateVertexChannel texturedQuadChannel = new ImmediateVertexChannel(VertexFormats.POSITION_TEXTURE_COLOR, com.mojang.blaze3d.vertex.VertexFormat.DrawMode.QUADS);
   private static final ImmediateVertexChannel lineChannel = new ImmediateVertexChannel(VertexFormats.POSITION_COLOR_NORMAL_LINE_WIDTH, com.mojang.blaze3d.vertex.VertexFormat.DrawMode.LINES);

   private BufferBuilderFactory() {
   }

   public static QuadVertexWriter createQuadVertexWriter(RenderPipeline renderPipeline) {
      return new QuadVertexWriter(constantValue.begin(renderPipeline, null));
   }

   public static TriangleStripVertexWriter createTriangleStripVertexWriter(RenderPipeline renderPipeline) {
      return new TriangleStripVertexWriter(triangleStripChannel.begin(renderPipeline, null));
   }

   public static ColorQuadBatch createColorQuadBatch(RenderPipeline renderPipeline) {
      return new ColorQuadBatch(triangleFanChannel.begin(renderPipeline, null));
   }

   public static TexturedQuadRenderer createTexturedQuadRenderer(RenderPipeline renderPipeline, Identifier id) {
      return new TexturedQuadRenderer(texturedQuadChannel.begin(renderPipeline, id));
   }

   public static DirectionalLineRenderer createDirectionalLineRenderer(RenderPipeline renderPipeline) {
      return new DirectionalLineRenderer(lineChannel.begin(renderPipeline, null));
   }

   public static void resetAllBuilders() {
      constantValue.reset();
      triangleStripChannel.reset();
      triangleFanChannel.reset();
      texturedQuadChannel.reset();
      lineChannel.reset();
   }
}
