package lalahack.mod.render.geometry;

import com.mojang.blaze3d.opengl.GlStateManager;
import java.nio.ByteBuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL15C;
import org.lwjgl.opengl.GL30C;
import lalahack.util.render.graphics.GlStateHelper;
public class CubeMesh implements AutoCloseable {
   private final int countValue;
   private final int vertexBuffer;

   private CubeMesh() {
      float[] values = new float[]{
         -1.0F,
         -1.0F,
         -1.0F,
         1.0F,
         -1.0F,
         1.0F,
         -1.0F,
         -1.0F,
         1.0F,
         -1.0F,
         -1.0F,
         -1.0F,
         1.0F,
         -1.0F,
         -1.0F,
         1.0F,
         -1.0F,
         1.0F,
         -1.0F,
         1.0F,
         -1.0F,
         -1.0F,
         1.0F,
         1.0F,
         1.0F,
         1.0F,
         1.0F,
         -1.0F,
         1.0F,
         -1.0F,
         1.0F,
         1.0F,
         1.0F,
         1.0F,
         1.0F,
         -1.0F,
         -1.0F,
         -1.0F,
         -1.0F,
         1.0F,
         -1.0F,
         -1.0F,
         1.0F,
         1.0F,
         -1.0F,
         -1.0F,
         -1.0F,
         -1.0F,
         1.0F,
         1.0F,
         -1.0F,
         -1.0F,
         1.0F,
         -1.0F,
         -1.0F,
         -1.0F,
         1.0F,
         -1.0F,
         1.0F,
         1.0F,
         1.0F,
         1.0F,
         1.0F,
         -1.0F,
         -1.0F,
         1.0F,
         1.0F,
         1.0F,
         1.0F,
         1.0F,
         -1.0F,
         1.0F,
         -1.0F,
         -1.0F,
         -1.0F,
         -1.0F,
         -1.0F,
         1.0F,
         -1.0F,
         1.0F,
         1.0F,
         -1.0F,
         -1.0F,
         -1.0F,
         -1.0F,
         1.0F,
         1.0F,
         -1.0F,
         1.0F,
         -1.0F,
         1.0F,
         -1.0F,
         -1.0F,
         1.0F,
         1.0F,
         1.0F,
         1.0F,
         -1.0F,
         1.0F,
         1.0F,
         -1.0F,
         -1.0F,
         1.0F,
         1.0F,
         -1.0F,
         1.0F,
         1.0F,
         1.0F
      };
      this.countValue = GlStateManager._glGenVertexArrays();
      this.vertexBuffer = GlStateManager._glGenBuffers();
      GlStateHelper._glBindVertexArray(this.countValue);
      GlStateManager._glBindBuffer(34962, this.vertexBuffer);
      ByteBuffer byteBuffer = BufferUtils.createByteBuffer(values.length * 4);
      byteBuffer.asFloatBuffer().put(values);
      GlStateManager._glBufferData(34962, byteBuffer, 35044);
      GlStateManager._enableVertexAttribArray(0);
      GlStateManager._vertexAttribPointer(0, 3, 5126, false, 12, 0L);
      GlStateHelper._glBindVertexArray(0);
   }

   public static CubeMesh createCubeMesh() {
      return new CubeMesh();
   }

   public void _glBindVertexArray() {
      GlStateHelper._glBindVertexArray(this.countValue);
   }

   public void glDrawArrays() {
      GL11C.glDrawArrays(4, 0, 36);
   }

   @Override
   public void close() {
      GL15C.glDeleteBuffers(this.vertexBuffer);
      GL30C.glDeleteVertexArrays(this.countValue);
   }
}
