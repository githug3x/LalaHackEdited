package lalahack.core.auth.session;

import java.util.concurrent.atomic.AtomicBoolean;
import lalahack.util.security.AuthLoginResult;

public final class AuthManager {
   private static final AtomicBoolean constantValue = new AtomicBoolean();
   private static volatile AuthUser authUser;

   private AuthManager() {
   }

   public static void initializeLocalUser() {
      if (authUser == null) {
         synchronized (AuthManager.class) {
            if (authUser == null) {
               authUser = AuthUser.createLocalSession();
            }
         }
      }

      constantValue.set(true);
   }

   public static synchronized AuthUser applyLoginResult(AuthLoginResult authLoginResult, String text) {
      if (authUser == null) {
         authUser = AuthUser.createLocalSession();
      }

      return authUser;
   }

   public static void setSessionToken(String text) {
   }

   static void ensureLocalUser() {
      if (authUser == null) {
         authUser = AuthUser.createLocalSession();
      }
   }

   public static AuthUser getUser() {
      if (authUser == null) {
         initializeLocalUser();
      }

      return authUser;
   }

   public static String getSessionToken() {
      AuthUser authUser = getUser();
      return authUser == null ? null : authUser.getLabel2();
   }

   public static String getSpecialHwid() {
      AuthUser authUser = getUser();
      return authUser == null ? null : authUser.getLabel3();
   }

   public static String getSessionId() {
      AuthUser authUser = getUser();
      return authUser == null ? null : authUser.getLabel();
   }

   public static String getDeviceId() {
      AuthUser authUser = getUser();
      return authUser == null ? null : authUser.getLabel4();
   }
}
