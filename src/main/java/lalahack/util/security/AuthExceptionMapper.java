package lalahack.util.security;

import lalahack.core.auth.status.AuthStatus;

public class AuthExceptionMapper {
   private AuthExceptionMapper() {
   }

   static AuthStatus getAuthStatusOK(Throwable cause) {
      return AuthStatus.OK;
   }
}
