package lalahack.mod.render.geometry;

import org.joml.Matrix4f;

public final class TriangleStripVertexWriter {
   private final ImmediateVertexChannel immediateVertexChannel;

   public TriangleStripVertexWriter(ImmediateVertexChannel immediateVertexChannel2) {
      this.immediateVertexChannel = immediateVertexChannel2;
   }

   public void writeVertex(Matrix4f matrix, float value, float value2, float value3, int index) {
      this.immediateVertexChannel.writePosition(matrix, value, value2, value3);
      this.immediateVertexChannel.writeColor(index);
      this.immediateVertexChannel.uploadBuffer();
   }

   public void render() {
      this.immediateVertexChannel.render();
   }
}
