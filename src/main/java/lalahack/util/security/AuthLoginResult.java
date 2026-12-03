package lalahack.util.security;

import lalahack.core.auth.session.AuthUser;

public class AuthLoginResult {
   private final boolean flagValue;
   private final String label;
   private final String token;
   private final String hardwareId;
   private final long timeValue;
   private final String leaseId;
   private final String leaseNonce;
   private final String message;

   public AuthLoginResult(
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1I1I1,
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11llI,
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11lll,
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11ll1,
      long IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1I1l,
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11lI1,
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11l1I,
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11lIl
   ) {
      this.flagValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1I1I1;
      this.label = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11llI;
      this.token = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11lll;
      this.hardwareId = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11ll1;
      this.timeValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1I1l;
      this.leaseId = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11lI1;
      this.leaseNonce = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11l1I;
      this.message = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11lIl;
   }

   public static AuthLoginResult createSuccessLoginResult(String text, String text2, String text3, long time, String text4, String text5) {
      return new AuthLoginResult(true, text, text2, text3, time, text4, text5, "");
   }

   static AuthLoginResult createAuthLoginResult(String text) {
      return new AuthLoginResult(false, "", "", "", 0L, "", "", text);
   }

   AuthUser createAuthUser(String text) {
      return new AuthUser(this.label, this.token, this.hardwareId, text, this.timeValue, this.leaseId, this.leaseNonce);
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public String getLabel() {
      return this.label;
   }

   public String getLabel2() {
      return this.token;
   }

   public String getLabel3() {
      return this.hardwareId;
   }

   public long getTimeValue() {
      return this.timeValue;
   }

   public String getLabel4() {
      return this.leaseId;
   }

   public String getLabel5() {
      return this.leaseNonce;
   }

   public String getLabel6() {
      return this.message;
   }
}
