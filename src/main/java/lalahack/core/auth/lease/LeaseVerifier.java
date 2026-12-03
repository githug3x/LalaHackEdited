package lalahack.core.auth.lease;

import lalahack.core.auth.session.AuthUser;
import lalahack.core.auth.session.DeviceKeyManager;

public class LeaseVerifier {
   private LeaseVerifier() {
   }

   static AuthLease verifyLease(String text, AuthUser authUser) {
      return LeaseTokenVerifier.createAuthLease(text, authUser.getLabel2(), authUser.getLabel(), authUser.getLabel4(), DeviceKeyManager.getDevicePublicKey(authUser.getLabel4()));
   }
}
