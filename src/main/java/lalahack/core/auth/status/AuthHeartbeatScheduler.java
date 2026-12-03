package lalahack.core.auth.status;

import java.util.concurrent.atomic.AtomicBoolean;
import lalahack.core.auth.session.AuthUser;
import lalahack.util.security.AuthHeartbeatTimer;

public final class AuthHeartbeatScheduler {
   static final AtomicBoolean constantValue = new AtomicBoolean();
   public static final AuthHeartbeatTimer heartbeatMarker = new AuthHeartbeatTimer();

   private AuthHeartbeatScheduler() {
   }

   public static synchronized void stopHeartbeat(AuthUser authUser) {
      constantValue.set(false);
      heartbeatMarker.onHeartbeatSuccess();
   }

   public static synchronized void resetHeartbeat() {
      constantValue.set(false);
      heartbeatMarker.resetHeartbeatTimer();
   }
}
