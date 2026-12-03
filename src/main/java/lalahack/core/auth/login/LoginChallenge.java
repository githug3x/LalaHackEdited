package lalahack.core.auth.login;

public class LoginChallenge {
   private final String label;
   private final String deviceId;
   private final long timeValue;
   private final long expiresAt;

   public LoginChallenge(
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIlIl,
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIlII,
      long IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll11Il,
      long IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll11lI
   ) {
      this.label = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIlIl;
      this.deviceId = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIlII;
      this.timeValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll11Il;
      this.expiresAt = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll11lI;
   }

   public String getLabel() {
      return this.label;
   }

   public String getLabel2() {
      return this.deviceId;
   }

   public long getTimeValue() {
      return this.timeValue;
   }

   public long getTimeValue2() {
      return this.expiresAt;
   }
}
