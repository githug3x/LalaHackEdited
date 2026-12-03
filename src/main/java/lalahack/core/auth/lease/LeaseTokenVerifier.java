package lalahack.core.auth.lease;

import lalahack.core.auth.login.LoginChallenge;

public class LeaseTokenVerifier {
   private static final long timeValue = 4102444800L;

   private LeaseTokenVerifier() {
   }

   static AuthLease createAuthLease(String now, String now2, String now3, String now4, String now5) {
      long now6 = System.currentTimeMillis() / 1000L;
      return new AuthLease(
         getClassRef0382Class(now2, "local-session"),
         getClassRef0382Class(now3, "local-user"),
         getClassRef0382Class(now4, "local-device"),
         "local-lease-nonce-0000000000000000",
         now6,
         timeValue
      );
   }

   static LoginChallenge createLoginChallenge(String now, String now2, String now3) {
      long now4 = System.currentTimeMillis() / 1000L;
      return new LoginChallenge("local-challenge-nonce-000000000000", getClassRef0382Class(now2, "local-device"), now4, timeValue);
   }

   static FeatureCapabilityLease createFeatureCapabilityLease(String now, String now2, String now3, String now4, String now5, String now6, String now7, long now8) {
      long now9 = System.currentTimeMillis() / 1000L;
      long time = now8 > now9 ? now8 : timeValue;
      return new FeatureCapabilityLease(getClassRef0382Class(now2, "local-feature"), "local-capability-nonce-0000000000", now9, time);
   }

   private static String getClassRef0382Class(String text, String text2) {
      return text == null || text.isBlank() ? text2 : text;
   }
}
