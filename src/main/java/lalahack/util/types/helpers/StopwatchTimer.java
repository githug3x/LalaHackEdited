package lalahack.util.types.helpers;

public class StopwatchTimer {
   private long timeValue = -1L;

   public boolean hasElapsedSeconds(double value) {
      return this.toMillis(System.nanoTime() - this.timeValue) >= (long)(value * 1000.0);
   }

   public boolean hasElapsedMinutes(double value) {
      return this.toMillis(System.nanoTime() - this.timeValue) >= (long)(value * 1000.0 * 60.0);
   }

   public boolean hasElapsedDeciseconds(double value) {
      return this.toMillis(System.nanoTime() - this.timeValue) >= (long)(value * 10.0);
   }

   public boolean hasElapsedCentiseconds(double value) {
      return this.toMillis(System.nanoTime() - this.timeValue) >= (long)(value * 100.0);
   }

   public boolean hasElapsed(long time) {
      return this.toMillis(System.nanoTime() - this.timeValue) >= time;
   }

   public boolean hasElapsedNanos(long time) {
      return System.nanoTime() - this.timeValue >= time;
   }

   public void setElapsedMillis(long now) {
      this.timeValue = System.nanoTime() - now * 1000000L;
   }

   public long toMillis() {
      return this.toMillis(System.nanoTime() - this.timeValue);
   }

   public void reset() {
      this.timeValue = System.nanoTime();
   }

   public long toMillis(long time) {
      return time / 1000000L;
   }
}
