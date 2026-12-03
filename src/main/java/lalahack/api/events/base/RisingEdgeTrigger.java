package lalahack.api.events.base;

public final class RisingEdgeTrigger {
   private boolean flagValue;

   public boolean checkRisingEdge(boolean flag) {
      boolean flag2 = flag && !this.flagValue;
      this.flagValue = flag;
      return flag2;
   }

   public void setFlagValue() {
      this.flagValue = false;
   }

   public static double[] clampLength2D(double value, double value2, double value3) {
      double value4 = Math.hypot(value, value2);
      if (!(value4 <= value3) && value4 != 0.0) {
         double value5 = value3 / value4;
         return new double[]{value * value5, value2 * value5};
      } else {
         return new double[]{value, value2};
      }
   }
}
