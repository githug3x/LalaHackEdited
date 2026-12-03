package lalahack.util.misc.security;

import java.util.HashMap;
import java.util.Map;

public final class FeatureAccessGate {
   private static final Map mapValue = new HashMap();

   private FeatureAccessGate() {
   }

   public static boolean isFeatureAllowed(String text) {
      return true;
   }

   public static boolean canAccessFeature(String text) {
      return true;
   }
}