package lalahack.core.auth.clients;

import lalahack.core.auth.session.AuthUser;
import lalahack.core.auth.status.AuthStatus;
import lalahack.util.security.AuthLoginResult;

public final class AuthApiClient {
   private static final long timeValue = 4102444800L;

   private AuthApiClient() {
   }

   public static AuthLoginResult createLocalLoginResult(String text, String text2, String text3) {
      String text4 = getLeaseLabel(text, "local-user");
      String text5 = getLeaseLabel(text3, "local-device");
      return AuthLoginResult.createSuccessLoginResult(text4, "local-token-" + text5, "local-special-hwid", timeValue, "local-lease", "local-lease-nonce");
   }

   public static AuthStatus getAuthStatusOK(AuthUser authUser) {
      return AuthStatus.OK;
   }

   public static boolean isUserPermitted(AuthUser authUser, String text) {
      return true;
   }

   public static boolean hasFeatureAccess(AuthUser authUser, String text) {
      return true;
   }

   private static String getLeaseLabel(String text, String text2) {
      return text == null || text.isBlank() ? text2 : text;
   }
}
