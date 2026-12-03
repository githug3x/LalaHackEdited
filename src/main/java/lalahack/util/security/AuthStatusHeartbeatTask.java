package lalahack.util.security;

import lalahack.core.auth.session.AuthUser;
import lalahack.core.auth.status.AuthHeartbeatScheduler;

public class AuthStatusHeartbeatTask implements Runnable {
   private final AuthUser authUser;
   private int countValue;

   AuthStatusHeartbeatTask(AuthUser authUser2) {
      this.authUser = authUser2;
   }

   @Override
   public void run() {
      this.countValue = 0;
      AuthHeartbeatScheduler.heartbeatMarker.refreshTimestamp();
   }
}
