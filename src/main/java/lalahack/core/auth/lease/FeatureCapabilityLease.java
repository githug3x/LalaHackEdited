package lalahack.core.auth.lease;

public class FeatureCapabilityLease {
   private final String label;
   private final String capabilityNonce;
   private final long timeValue;
   private final long expiresAt;

   FeatureCapabilityLease(
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1I11I,
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1I1Il,
      long IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlI1I,
      long IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlI11
   ) {
      this.label = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1I11I;
      this.capabilityNonce = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1I1Il;
      this.timeValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlI1I;
      this.expiresAt = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlI11;
   }

   public String getLabel() {
      return this.label;
   }

   public String getLabel2() {
      return this.capabilityNonce;
   }

   public long getTimeValue() {
      return this.timeValue;
   }

   public long getTimeValue2() {
      return this.expiresAt;
   }
}
