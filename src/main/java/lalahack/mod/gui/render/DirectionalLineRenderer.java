package lalahack.mod.gui.render;

import net.minecraft.client.util.math.MatrixStack.Entry;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import lalahack.mod.render.geometry.ImmediateVertexChannel;

public final class DirectionalLineRenderer {
   private final ImmediateVertexChannel immediateVertexChannel;
   private final Vector3f vector3f = new Vector3f();

   public DirectionalLineRenderer(ImmediateVertexChannel immediateVertexChannel2) {
      this.immediateVertexChannel = immediateVertexChannel2;
   }

   public void addDirectionalVertex(Matrix4f matrix, net.minecraft.client.util.math.MatrixStack.Entry entry, float value, float value2, float value3, int index, float value4, float value5, float value6, float value7) {
      this.immediateVertexChannel.writePosition(matrix, value, value2, value3);
      this.immediateVertexChannel.writeColor(index);
      entry.transformNormal(value4, value5, value6, this.vector3f).normalize();
      this.immediateVertexChannel.writeColor(this.vector3f.x, this.vector3f.y, this.vector3f.z);
      this.immediateVertexChannel.writeFloat(value7);
      this.immediateVertexChannel.uploadBuffer();
   }

   public void render() {
      this.immediateVertexChannel.render();
   }
}
