package lalahack.mod.gui.support;

import java.util.Arrays;
public class RollingAverage {
   private final double[] doubleArray;
   private int countValue = 0;
   private int sampleCount = 0;
   private double ratio = 0.0;
   private final long timeValue;
   private long lastResetTime = System.currentTimeMillis();

   public RollingAverage(int index) {
      this.doubleArray = new double[index];
      this.timeValue = -1L;
   }

   public RollingAverage(int index, long time) {
      this.doubleArray = new double[index];
      this.timeValue = time;
   }

   public void addValue(double now) {
      this.lastResetTime = System.currentTimeMillis();
      if (this.sampleCount < this.doubleArray.length) {
         this.doubleArray[this.countValue] = now;
         this.ratio += now;
         this.sampleCount++;
      } else {
         this.ratio = this.ratio - this.doubleArray[this.countValue];
         this.doubleArray[this.countValue] = now;
         this.ratio += now;
      }

      if (++this.countValue == this.doubleArray.length) {
         this.countValue = 0;
      }
   }

   public double getAverage() {
      if (this.timeValue != -1L && System.currentTimeMillis() - this.lastResetTime > this.timeValue) {
         this.reset();
      }

      return this.sampleCount == 0 ? 0.0 : this.ratio / (double)this.sampleCount;
   }

   public void reset() {
      this.countValue = 0;
      this.sampleCount = 0;
      this.ratio = 0.0;
      Arrays.fill(this.doubleArray, 0.0);
   }
}
