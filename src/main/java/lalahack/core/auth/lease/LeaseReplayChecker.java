package lalahack.core.auth.lease;

import lalahack.core.auth.session.AuthUser;
import lalahack.core.auth.status.AuthStatus;

public class LeaseReplayChecker {
   private LeaseReplayChecker() {
   }

   static AuthStatus getAuthStatusOK(AuthUser authUser, AuthLease authLease) {
      return AuthStatus.OK;
   }
}
