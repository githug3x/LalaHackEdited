package lalahack.util.security;

import lalahack.core.auth.status.AuthStatus;

// $VF: synthetic class
public class AuthStatusSwitchMap {
   static final int[] intArray = new int[AuthStatus.values().length];

   static {
      try {
         intArray[AuthStatus.NETWORK_FAILURE.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         intArray[AuthStatus.SERVER_REJECTED.ordinal()] = 2;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[AuthStatus.REPLAYED_LEASE.ordinal()] = 3;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[AuthStatus.INVALID_LEASE.ordinal()] = 4;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[AuthStatus.EXPIRED.ordinal()] = 5;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[AuthStatus.OK.ordinal()] = 6;
      } catch (NoSuchFieldError caught) {
      }
   }
}
