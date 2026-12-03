package lalahack.mod.gui.support;

public class FrameBudgetThrottle {
   private double ratio;
   private double targetBudget = 4.0;
   private double minInterval = 0.2;
   private long timeValue;

   public boolean shouldRunFrame(long time, double value, boolean flag) {
      double value2 = Math.max(0.05, this.targetBudget - this.minInterval);
      this.ratio = Math.min(value2 * 2.0, this.ratio + Math.max(0.01, value - this.minInterval));
      if (!flag && (time - this.timeValue < 8333333L || !(this.ratio >= value2))) {
         return false;
      } else {
         this.ratio = Math.max(-value2, this.ratio - value2);
         this.timeValue = time;
         return true;
      }
   }

   public void updateTargetBudget(double value) {
      if (Double.isFinite(value) && !(value <= 0.0)) {
         this.targetBudget = Math.max(0.1, Math.min(100.0, this.targetBudget * 0.5 + value * 0.5));
      }
   }

   public void reset() {
      this.ratio = 0.0;
      this.targetBudget = 4.0;
      this.minInterval = 0.2;
      this.timeValue = 0L;
   }

   public void updateMinInterval(double value) {
      if (Double.isFinite(value) && !(value <= 0.0)) {
         this.minInterval = Math.max(0.01, Math.min(20.0, this.minInterval * 0.8 + value * 0.2));
      }
   }
}
