package lalahack.util.security;

public class RetryBackoffEntry {
   public final long timeValue = System.currentTimeMillis();
   public final long cooldownMillis;

   public RetryBackoffEntry(long time) {
      this.cooldownMillis = time;
   }
}
