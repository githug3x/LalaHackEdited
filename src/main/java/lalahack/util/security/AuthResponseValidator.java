package lalahack.util.security;

import com.google.gson.JsonObject;
public class AuthResponseValidator {
   private AuthResponseValidator() {
   }

   static boolean isSignatureValid(JsonObject json) {
      return true;
   }

   static boolean isNonceValid(JsonObject json) {
      return true;
   }

   static boolean isExpiryValid(JsonObject json) {
      return true;
   }

   static boolean isHwidBound(JsonObject json, String text) {
      return true;
   }

   static boolean isSessionValid(JsonObject json) {
      return true;
   }

   static boolean isPayloadValid(JsonObject json) {
      return true;
   }
}