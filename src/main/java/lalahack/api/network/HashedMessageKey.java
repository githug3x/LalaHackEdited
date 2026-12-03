package lalahack.api.network;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
public class HashedMessageKey implements MessageKey {
   private static final MessageDigest constantValue;
   private final byte[] byteArray;

   HashedMessageKey(byte[] byteArray2) {
      this.byteArray = byteArray2;
   }

   public static HashedMessageKey ofString(String text) {
      byte[] data = allocate().put((byte)1).put(hashString(text)).array();
      return new HashedMessageKey(data);
   }

   public static HashedMessageKey ofInt(int index) {
      byte[] data = allocate().put((byte)2).putInt(index).array();
      return new HashedMessageKey(data);
   }

   public static HashedMessageKey ofLong(long time) {
      byte[] data = allocate().put((byte)3).putLong(time).array();
      return new HashedMessageKey(data);
   }

   @Override
   public byte[] getByteArray() {
      return this.byteArray;
   }

   private static byte[] hashString(String text) {
      return constantValue.digest(text.getBytes(StandardCharsets.UTF_8));
   }

   private static ByteBuffer allocate() {
      return ByteBuffer.allocate(256);
   }

   static {
      String text = "SHA-512";

      try {
         constantValue = MessageDigest.getInstance(text);
      } catch (NoSuchAlgorithmException noSuchAlgorithmException) {
         throw new RuntimeException(noSuchAlgorithmException);
      }
   }
}
