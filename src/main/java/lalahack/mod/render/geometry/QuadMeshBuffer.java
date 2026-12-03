package lalahack.mod.render.geometry;

import com.mojang.blaze3d.opengl.GlStateManager;
import java.nio.ByteBuffer;
import net.minecraft.client.util.math.MatrixStack;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.system.MemoryUtil;
import lalahack.mod.gui.clickgui.ScreenQuadRenderer;
import lalahack.util.render.graphics.GlRenderUtil;
public class QuadMeshBuffer {
   private final int countValue;
   private final int vertexBuffer;
   private final int indexBuffer;
   private final ByteBuffer byteBuffer;
   private final long timeValue;
   private final ByteBuffer indexDataBuffer;
   private final long indexBaseAddress;
   private long vertexWritePointer;
   private int vertexCount;
   private int indexCount;
   private boolean flagValue;
   private boolean cullingDisabled;

   public QuadMeshBuffer() {
      int index = GL11C.glGetInteger(34229);
      this.byteBuffer = BufferUtils.createByteBuffer(24576);
      this.timeValue = MemoryUtil.memAddress0(this.byteBuffer);
      this.indexDataBuffer = BufferUtils.createByteBuffer(6144);
      this.indexBaseAddress = MemoryUtil.memAddress0(this.indexDataBuffer);
      this.countValue = GlStateManager._glGenVertexArrays();
      GlRenderUtil._glBindVertexArray(this.countValue);
      this.vertexBuffer = GlStateManager._glGenBuffers();
      GlStateManager._glBindBuffer(34962, this.vertexBuffer);
      this.indexBuffer = GlStateManager._glGenBuffers();
      GlRenderUtil.bindIndexBuffer(this.indexBuffer);
      GlStateManager._enableVertexAttribArray(0);
      GlStateManager._vertexAttribPointer(0, 2, 5126, false, 8, 0L);
      GlRenderUtil._glBindVertexArray(index);
   }

   public void beginFrame() {
      this.vertexWritePointer = this.timeValue;
      this.vertexCount = 0;
      this.indexCount = 0;
      this.flagValue = true;
   }

   public QuadMeshBuffer putFloat2(double value, double value2) {
      long time = this.vertexWritePointer;
      MemoryUtil.memPutFloat(time, (float)value);
      MemoryUtil.memPutFloat(time + 4L, (float)value2);
      this.vertexWritePointer += 8L;
      return this;
   }

   public int nextIndex() {
      return this.vertexCount++;
   }

   public void putQuadInts(int index, int index2, int index3, int index4) {
      long time = this.indexBaseAddress + (long)this.indexCount * 4L;
      MemoryUtil.memPutInt(time, index);
      MemoryUtil.memPutInt(time + 4L, index2);
      MemoryUtil.memPutInt(time + 8L, index3);
      MemoryUtil.memPutInt(time + 12L, index3);
      MemoryUtil.memPutInt(time + 16L, index4);
      MemoryUtil.memPutInt(time + 20L, index);
      this.indexCount += 6;
   }

   public void uploadBuffer() {
      if (this.indexCount > 0) {
         int index = GL11C.glGetInteger(34229);
         GlRenderUtil._glBindVertexArray(this.countValue);
         GlStateManager._glBindBuffer(34962, this.vertexBuffer);
         GlStateManager._glBufferData(34962, this.byteBuffer.limit((int)(this.vertexWritePointer - this.timeValue)), 35048);
         GlRenderUtil.bindIndexBuffer(this.indexBuffer);
         GlStateManager._glBufferData(34963, this.indexDataBuffer.limit(this.indexCount * 4), 35048);
         GlRenderUtil._glBindVertexArray(index);
      }

      this.flagValue = false;
   }

   public void disableCulling(MatrixStack matrices) {
      GlStateManager._disableCull();
      this.cullingDisabled = true;
   }

   public void drawBatch() {
      if (this.flagValue) {
         this.uploadBuffer();
      }

      if (this.indexCount > 0) {
         if (!this.cullingDisabled) {
            this.disableCulling(ScreenQuadRenderer.matrices);
         }

         int index = GL11C.glGetInteger(34229);
         GlRenderUtil._glBindVertexArray(this.countValue);
         GlStateManager._drawElements(4, this.indexCount, 5125, 0L);
         GlRenderUtil._glBindVertexArray(index);
      }
   }

   public void setFlagValue2() {
      this.cullingDisabled = false;
   }
}
