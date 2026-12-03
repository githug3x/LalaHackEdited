package lalahack.util.security;

public class AuthChallengeResult {
   private final boolean flagValue;
   private final String label;
   private final String challengeValue;
   private final String errorMessage;

   private AuthChallengeResult(
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlI1l,
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1ll1,
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1lll,
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllll11I
   ) {
      this.flagValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlI1l;
      this.label = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1ll1;
      this.challengeValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1lll;
      this.errorMessage = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllll11I;
   }

   static AuthChallengeResult createAuthChallengeResult(String text, String text2) {
      return new AuthChallengeResult(true, text, text2, "");
   }

   static AuthChallengeResult createFailedResult(String text) {
      return new AuthChallengeResult(false, "", "", text);
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public String getLabel() {
      return this.label;
   }

   public String getLabel2() {
      return this.challengeValue;
   }

   public String getLabel3() {
      return this.errorMessage;
   }
}
