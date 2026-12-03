package lalahack.util.render.graphics;

import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.util.BufferAllocator;
public class ChamsBufferSlot {
   public final boolean flagValue;
   public final boolean depthEnabled;
   public BufferAllocator bufferAllocator;
   public BufferBuilder bufferBuilder;

   public ChamsBufferSlot(boolean flag, boolean flag2) {
      this.flagValue = flag;
      this.depthEnabled = flag2;
   }
}
