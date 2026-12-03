package lalahack.mod.render.geometry;

import org.joml.Matrix4f;

public final class ColorQuadBatch {
   private final ImmediateVertexChannel immediateVertexChannel;

   public ColorQuadBatch(ImmediateVertexChannel immediateVertexChannel2) {
      this.immediateVertexChannel = immediateVertexChannel2;
   }

   public void addColoredVertex(Matrix4f matrix, float value, float value2, float value3, int index) {
      this.immediateVertexChannel.writePosition(matrix, value, value2, value3);
      this.immediateVertexChannel.writeColor(index);
      this.immediateVertexChannel.uploadBuffer();
   }

   public void render() {
      this.immediateVertexChannel.render();
   }
}
