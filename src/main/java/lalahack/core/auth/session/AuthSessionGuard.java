package lalahack.core.auth.session;

public final class AuthSessionGuard {
   private AuthSessionGuard() {
   }

   public static void onSessionRefresh() {
      applySessionState();
   }

   public static void onSessionStart() {
      applySessionState();
   }

   public static void applySessionState() {
   }

   public static boolean isSessionTrusted() {
      return true;
   }

   public static boolean isSessionValid() {
      return true;
   }

   public static void onSessionEnd() {
      applySessionState();
   }
}