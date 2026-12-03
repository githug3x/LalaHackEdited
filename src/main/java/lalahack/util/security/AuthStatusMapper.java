package lalahack.util.security;

import lalahack.core.auth.status.AuthStatus;

public class AuthStatusMapper {
   private AuthStatusMapper() {
   }

   static AuthStatus getAuthStatusOK(int index, boolean flag) {
      return AuthStatus.OK;
   }
}
