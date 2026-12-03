package lalahack.mod.render.shaders;

public final class ShaderTimeAccumulator {
   private long timeValue;
   private double ratio;
   private boolean flagValue;

   public double accumulateTime(long time, double value) {
      if (this.flagValue) {
         double value2 = Math.clamp((double)(time - this.timeValue) / 1.0E9, 0.0, 0.1);
         if (Double.isFinite(value)) {
            this.ratio = this.ratio + value2 * Math.clamp(value, 0.0, 5.0);
         }
      }

      this.timeValue = time;
      this.flagValue = true;
      return this.ratio;
   }

   public void reset() {
      this.timeValue = 0L;
      this.ratio = 0.0;
      this.flagValue = false;
   }
}
