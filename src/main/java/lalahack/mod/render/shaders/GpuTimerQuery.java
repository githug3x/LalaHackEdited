package lalahack.mod.render.shaders;

import org.lwjgl.opengl.GL33C;
import lalahack.api.runtime.SparseStrideController;
import lalahack.mod.gui.support.FrameBudgetThrottle;
public class GpuTimerQuery implements AutoCloseable {
   private final int[][] intArray = new int[4][3];
   private final int[] slotTags = new int[4];
   private int countValue;
   private int writeIndex;
   private int pendingQueryCount;
   private boolean flagValue;

   public GpuTimerQuery() {
      for (int[] values : this.intArray) {
         GL33C.glGenQueries(values);
      }
   }

   public void resolveQueryResults(SparseStrideController sparseStrideController, FrameBudgetThrottle frameBudgetThrottle, double value) {
      if (this.pendingQueryCount != 0 && GL33C.glGetQueryObjecti(this.intArray[this.countValue][2], 34919) != 0) {
         long time = GL33C.glGetQueryObjecti64(this.intArray[this.countValue][0], 34918);
         long time2 = GL33C.glGetQueryObjecti64(this.intArray[this.countValue][1], 34918);
         long time3 = GL33C.glGetQueryObjecti64(this.intArray[this.countValue][2], 34918);
         if (this.slotTags[this.countValue] == 0) {
            frameBudgetThrottle.updateMinInterval((double)(time3 - time) / 1000000.0);
         } else {
            sparseStrideController.updateStride((double)(time2 - time) / 1000000.0, (double)(time3 - time) / 1000000.0, value, this.slotTags[this.countValue]);
            frameBudgetThrottle.updateTargetBudget((double)(time3 - time) / 1000000.0);
         }

         this.countValue = (this.countValue + 1) % 4;
         this.pendingQueryCount--;
      }
   }

   public void beginQuery(int index) {
      this.flagValue = this.pendingQueryCount < 4;
      if (this.flagValue) {
         this.slotTags[this.writeIndex] = index;
         GL33C.glQueryCounter(this.intArray[this.writeIndex][0], 36392);
      }
   }

   public void recordMidTimestamp() {
      if (this.flagValue) {
         GL33C.glQueryCounter(this.intArray[this.writeIndex][1], 36392);
      }
   }

   public void recordEndTimestamp() {
      if (this.flagValue) {
         GL33C.glQueryCounter(this.intArray[this.writeIndex][2], 36392);
         this.writeIndex = (this.writeIndex + 1) % 4;
         this.pendingQueryCount++;
         this.flagValue = false;
      }
   }

   @Override
   public void close() {
      for (int[] values : this.intArray) {
         GL33C.glDeleteQueries(values);
      }
   }
}
