package lalahack.api.runtime;

public class SparseStrideController {
   private int countValue = 4;
   private int strideCursor;
   private int shrinkTicks;

   public int getCountValue() {
      return this.countValue;
   }

   public void updateStride(double value, double value2, double value3, int index) {
      if (Double.isFinite(value) && Double.isFinite(value2) && !(value <= 0.0) && index == this.countValue) {
         double value4 = Math.max(0.5, value3 * 4.0 - Math.max(0.0, value2 - value));
         if (value > value4 * 1.3 && this.countValue < 4) {
            this.countValue *= 2;
            this.strideCursor = this.shrinkTicks = 0;
         } else if (value * 4.0 < value4 * 0.8 && this.countValue > 2) {
            if (++this.shrinkTicks >= 8) {
               this.countValue /= 2;
               this.strideCursor = this.shrinkTicks = 0;
            }
         } else {
            this.shrinkTicks = 0;
         }
      }
   }

   public int getRowIndex() {
      return deinterleaveBits(this.strideCursor, this.countValue, 0);
   }

   public int getColumnIndex() {
      return deinterleaveBits(this.strideCursor, this.countValue, 1);
   }

   public void advanceStride() {
      this.strideCursor = (this.strideCursor + 1) % (this.countValue * this.countValue);
   }

   static int deinterleaveBits(int count, int count2, int count3) {
      int count4 = 0;
      int index = count2 >> 1;

      for (int i = count3; index > 0; i += 2) {
         if ((count & 1 << i) != 0) {
            count4 |= index;
         }

         index >>= 1;
      }

      return count4;
   }

   public void resetStride() {
      this.countValue = 4;
      this.strideCursor = this.shrinkTicks = 0;
   }
}
