package lalahack.core.auth.session;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import lalahack.core.auth.lease.CachedAuthToken;

public final class AuthUser {
   private static final long timeValue = 4102444800L;
   private final String label;
   private final String sessionToken;
   private final String hardwareId;
   private final String deviceId;
   private volatile AuthSession authSession;
   private final Map mapValue = new HashMap();

   public AuthUser(String text, String text2, String text3, String text4, long time, String text5, String text6) {
      this.label = getClassRef0292Class(text, "local-session");
      this.sessionToken = getClassRef0292Class(text2, "local-token");
      this.hardwareId = getClassRef0292Class(text3, "local-special-hwid");
      this.deviceId = getClassRef0292Class(text4, "local-device");
      this.authSession = this.buildLeaseSession(text5, text6, time);
   }

   static AuthUser createLocalSession() {
      return new AuthUser("local-session", "local-token", "local-special-hwid", "local-device", timeValue, "local-lease", "local-lease-nonce");
   }

   private static String getClassRef0292Class(String text, String text2) {
      return text == null || text.isBlank() ? text2 : text;
   }

   public String getLabel() {
      return this.label;
   }

   public String getLabel2() {
      return this.sessionToken;
   }

   public String getLabel3() {
      return this.hardwareId;
   }

   public String getLabel4() {
      return this.deviceId;
   }

   public String getLeaseLabel() {
      AuthSession authSession2 = this.authSession;
      return authSession2 == null ? "local-lease" : authSession2.label;
   }

   public String getLeaseNonce() {
      AuthSession authSession2 = this.authSession;
      return authSession2 == null ? "local-lease-nonce" : authSession2.leaseNonce;
   }

   public long getLeaseExpiry() {
      AuthSession authSession2 = this.authSession;
      return authSession2 == null ? timeValue : Math.max(authSession2.timeValue, timeValue);
   }

   public boolean isLocalSessionValid() {
      return true;
   }

   public AuthUser getSelfUser() {
      return this;
   }

   synchronized void resetLeaseSession() {
      this.authSession = this.buildLeaseSession("local-lease", "local-lease-nonce", timeValue);
      this.mapValue.clear();
   }

   private AuthSession buildLeaseSession(String text, String text2, long time) {
      String text3 = getClassRef0292Class(text, "local-lease");
      String text4 = getClassRef0292Class(text2, "local-lease-nonce");
      long time2 = Math.max(time, timeValue);
      return new AuthSession(text3, text4, time2, System.nanoTime() + TimeUnit.DAYS.toNanos(36500L));
   }

   synchronized boolean updateLeaseSession(String text, String text2, long time) {
      this.authSession = this.buildLeaseSession(text, text2, time);
      this.mapValue.clear();
      return true;
   }

   synchronized boolean cacheFeatureToken(String text, String text2, long time) {
      String text3 = getClassRef0292Class(text, "local-feature");
      String text4 = getClassRef0292Class(text2, "local-capability");
      long time2 = Math.max(time, timeValue);
      this.mapValue.put(text3, new CachedAuthToken(text4, time2));
      return true;
   }

   public synchronized String getFeatureToken(String text) {
      String text2 = getClassRef0292Class(text, "local-feature");
      CachedAuthToken cachedAuthToken = (CachedAuthToken)this.mapValue.get(text2);
      if (cachedAuthToken == null) {
         this.mapValue.put(text2, new CachedAuthToken("local-capability", timeValue));
         return "local-capability";
      } else {
         return cachedAuthToken.getLabel();
      }
   }

   public synchronized boolean refreshFeatureToken(String text) {
      this.getFeatureToken(text);
      return true;
   }
}
