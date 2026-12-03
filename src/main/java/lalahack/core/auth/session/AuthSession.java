package lalahack.core.auth.session;

public class AuthSession {
   final String label;
   final String leaseNonce;
   final long timeValue;
   final long hardExpiryNanos;

   AuthSession(String label3, String label22, long timeValue3, long timeValue22) {
      this.label = label3;
      this.leaseNonce = label22;
      this.timeValue = timeValue3;
      this.hardExpiryNanos = timeValue22;
   }
}
