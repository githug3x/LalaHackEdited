package lalahack.mod.gui.text;

import org.joml.Matrix4f;
import lalahack.mod.render.geometry.ImmediateVertexChannel;

public final class TexturedQuadRenderer {
   private final ImmediateVertexChannel immediateVertexChannel;

   public TexturedQuadRenderer(ImmediateVertexChannel immediateVertexChannel2) {
      this.immediateVertexChannel = immediateVertexChannel2;
   }

   public void writeQuadVertex(Matrix4f matrix, float value, float value2, float value3, float value4, float value5, int index) {
      this.immediateVertexChannel.writePosition(matrix, value, value2, value3);
      this.immediateVertexChannel.writeVec2(value4, value5);
      this.immediateVertexChannel.writeColor(index);
      this.immediateVertexChannel.uploadBuffer();
   }

   public void render() {
      this.immediateVertexChannel.render();
   }
}
