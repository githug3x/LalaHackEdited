package lalahack.core.auth.lease;

public class CachedAuthToken {
   private final String label;
   private final long timeValue;

   public CachedAuthToken(
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlII1, long IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1IIl1
   ) {
      this.label = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlII1;
      this.timeValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1IIl1;
   }

   public String getLabel() {
      return this.label;
   }

   public long getTimeValue() {
      return this.timeValue;
   }
}
