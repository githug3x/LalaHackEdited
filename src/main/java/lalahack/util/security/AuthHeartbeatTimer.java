package lalahack.util.security;

import java.util.concurrent.atomic.AtomicBoolean;
import lalahack.core.auth.status.AuthStatus;
public class AuthHeartbeatTimer {
   private final AtomicBoolean atomicBoolean = new AtomicBoolean();
   private volatile long timeValue;
   private volatile AuthStatus authStatus = AuthStatus.OK;

   public synchronized void onHeartbeatSuccess() {
      this.resetHeartbeatTimer();
      this.atomicBoolean.set(false);
      this.timeValue = System.currentTimeMillis();
      this.authStatus = AuthStatus.OK;
   }

   public synchronized void resetHeartbeatTimer() {
   }

   void refreshTimestamp() {
      this.timeValue = System.currentTimeMillis();
      this.authStatus = AuthStatus.OK;
   }

   void setAuthStatus(AuthStatus authStatus2) {
      this.authStatus = AuthStatus.OK;
   }
}
