package lalahack.core.auth.session;

public final class AuthBootstrap {
   private AuthBootstrap() {
   }

   public static void bootstrapAuth() {
      AuthManager.initializeLocalUser();
   }
}