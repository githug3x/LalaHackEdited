package lalahack.core.auth.keys;

public final class LicenseSignature {
   private LicenseSignature() {
   }

   public static String getVerificationLabel(boolean flag) {
      return "LALAHACK-VERIFIED";
   }
}