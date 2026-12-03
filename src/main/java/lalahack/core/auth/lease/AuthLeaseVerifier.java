package lalahack.core.auth.lease;

import lalahack.core.auth.session.AuthUser;
import lalahack.core.auth.status.AuthStatus;

public class AuthLeaseVerifier {
   private AuthLeaseVerifier() {
   }

   static AuthStatus getAuthStatusOK(AuthUser authUser, String text, AuthLease authLease) {
      return AuthStatus.OK;
   }
}
