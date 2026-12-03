package lalahack.mod.gui.support;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBuffer.MappedView;
import com.mojang.blaze3d.buffers.GpuBuffer.Usage;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import org.lwjgl.system.MemoryUtil;
import lalahack.util.gui.LhGuiRenderState;
public class LuminRingBuffer {
   private final int countValue;
   private final GpuBuffer[] ringBuffers = new GpuBuffer[3];
   private final int[] intArray = new int[3];
   private final List<GpuBuffer> listValue = new ArrayList<>();
   private MappedView mappedView;
   private int currentSlot;
   private boolean flagValue;
   private long timeValue = -9223372036854775808L;

   public LuminRingBuffer(long time, @com.mojang.blaze3d.buffers.GpuBuffer.Usage int index) {
      int index2 = requirePositiveSize(time);
      this.countValue = 26 | index;

      for (int i = 0; i < this.ringBuffers.length; i++) {
         this.ringBuffers[i] = this.createGpuBuffer(i, index2);
         this.intArray[i] = index2;
      }
   }

   public int getSlotCapacity() {
      return this.intArray[this.currentSlot];
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public ByteBuffer getMappedByteBuffer() {
      if (this.mappedView == null) {
         throw new IllegalStateException("LuminRingBuffer is not mapped");
      } else {
         return this.mappedView.data();
      }
   }

   public void ensureCapacity(long time) {
      if (time > (long)this.getSlotCapacity()) {
         this.growCurrentSlot(nextPowerOfTwoAtLeast(this.getSlotCapacity(), time));
      }
   }

   public void mapCurrentSlot() {
      if (!this.flagValue) {
         this.pruneStaleBuffers();
         this.mappedView = RenderSystem.getDevice().createCommandEncoder().mapBuffer(this.getCurrentGpuBuffer(), false, true);
         this.flagValue = true;
      }
   }

   public void unmap() {
      if (this.flagValue) {
         this.mappedView.close();
         this.mappedView = null;
         this.flagValue = false;
      }
   }

   public void advanceSlot() {
      this.pruneStaleBuffers();
      this.currentSlot = (this.currentSlot + 1) % this.ringBuffers.length;
   }

   public GpuBuffer acquireCurrentGpuBuffer() {
      GpuBuffer gpuBuffer = this.getCurrentGpuBuffer();
      this.unmap();
      this.advanceSlot();
      return gpuBuffer;
   }

   public GpuBuffer getCurrentGpuBuffer() {
      return this.ringBuffers[this.currentSlot];
   }

   public void writeBytesAt(CommandEncoder commandEncoder, long time, ByteBuffer byteBuffer) {
      this.ensureCapacity(time + (long)byteBuffer.remaining());
      MappedView mappedView2 = commandEncoder.mapBuffer(this.getCurrentGpuBuffer().slice((long)((int)time), (long)byteBuffer.remaining()), false, true);

      try {
         MemoryUtil.memCopy(byteBuffer, mappedView2.data());
      } catch (Throwable cause) {
         if (mappedView2 != null) {
            try {
               mappedView2.close();
            } catch (Throwable caught) {
               cause.addSuppressed(caught);
            }
         }

         throw cause;
      }

      if (mappedView2 != null) {
         mappedView2.close();
      }
   }

   public void closeAllBuffers() {
      if (this.flagValue) {
         this.unmap();
      }

      for (GpuBuffer gpuBuffer : this.ringBuffers) {
         gpuBuffer.close();
      }

      this.clearRetiredBuffers();
   }

   private void growCurrentSlot(int index) {
      int index2 = this.intArray[this.currentSlot];
      if (index > index2) {
         ByteBuffer byteBuffer = null;
         int index3 = Math.min(index2, index);
         if (this.flagValue && index3 > 0) {
            ByteBuffer byteBuffer2 = this.mappedView.data();
            byteBuffer = MemoryUtil.memAlloc(index3);
            MemoryUtil.memCopy(MemoryUtil.memAddress(byteBuffer2), MemoryUtil.memAddress(byteBuffer), (long)index3);
         }

         if (this.flagValue) {
            this.unmap();
         }

         GpuBuffer gpuBuffer = this.ringBuffers[this.currentSlot];
         GpuBuffer gpuBuffer2 = this.createGpuBuffer(this.currentSlot, index);
         this.ringBuffers[this.currentSlot] = gpuBuffer2;
         this.intArray[this.currentSlot] = index;
         if (byteBuffer != null) {
            try {
               this.mapCurrentSlot();
               MemoryUtil.memCopy(MemoryUtil.memAddress(byteBuffer), MemoryUtil.memAddress(this.mappedView.data()), (long)index3);
            } finally {
               MemoryUtil.memFree(byteBuffer);
            }
         } else if (index3 > 0) {
            RenderSystem.getDevice().createCommandEncoder().copyToBuffer(gpuBuffer.slice(0L, (long)index3), gpuBuffer2.slice(0L, (long)index3));
         }

         this.listValue.add(gpuBuffer);
      }
   }

   private void pruneStaleBuffers() {
      long time = LhGuiRenderState.getTimeValue();
      if (this.timeValue != time) {
         this.timeValue = time;
         this.clearRetiredBuffers();
      }
   }

   private void clearRetiredBuffers() {
      if (!this.listValue.isEmpty()) {
         this.listValue.forEach(GpuBuffer::close);
         this.listValue.clear();
      }
   }

   private static int requirePositiveSize(long time) {
      int index = Math.toIntExact(time);
      if (index <= 0) {
         throw new IllegalArgumentException("size must be positive");
      } else {
         return index;
      }
   }

   private static int nextPowerOfTwoAtLeast(int index, long time) {
      int index2 = requirePositiveSize(time);
      int index3 = index;

      while (index2 > index3) {
         index3 = Math.multiplyExact(index3, 2);
      }

      return index3;
   }

   private GpuBuffer createGpuBuffer(int index, int index2) {
      return RenderSystem.getDevice().createBuffer(() -> bufferName(index), this.countValue, (long)index2);
   }

   private static String bufferName(int index) {
      return "lumin-ring-buffer #" + index;
   }
}
