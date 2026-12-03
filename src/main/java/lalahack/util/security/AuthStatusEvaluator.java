package lalahack.util.security;

import lalahack.core.auth.session.AuthUser;
import lalahack.core.auth.status.AuthStatus;

public class AuthStatusEvaluator {
   private AuthStatusEvaluator() {
   }

   static AuthStatus getAuthStatusOK(AuthUser authUser) {
      return AuthStatus.OK;
   }
}
