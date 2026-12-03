package lalahack.util.security;

import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.Signature;
import java.util.Base64;
public class DeviceAuthKeyPair {
   private final byte[] byteArray;
   private final PrivateKey privateKey;

   public DeviceAuthKeyPair(
      byte[] IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1l1l, PrivateKey IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1llI
   ) {
      IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1l1l = (byte[])IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1l1l.clone();
      this.byteArray = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1l1l;
      this.privateKey = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1llI;
   }

   public String getPublicKeyBase64() {
      return Base64.getUrlEncoder().withoutPadding().encodeToString(this.byteArray);
   }

   public String signBase64(String text) {
      try {
         Signature signature = Signature.getInstance("Ed25519");
         signature.initSign(this.privateKey);
         signature.update(text.getBytes(StandardCharsets.UTF_8));
         return Base64.getUrlEncoder().withoutPadding().encodeToString(signature.sign());
      } catch (Exception cause) {
         throw new IllegalStateException("device authorization proof unavailable", cause);
      }
   }

   public byte[] getByteArray() {
      return this.byteArray;
   }

   public PrivateKey getPrivateKey() {
      return this.privateKey;
   }
}
