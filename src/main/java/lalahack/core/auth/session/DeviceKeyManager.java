package lalahack.core.auth.session;

import com.sun.jna.Platform;
import com.sun.jna.platform.win32.Crypt32Util;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import lalahack.util.security.DeviceAuthKeyPair;
public class DeviceKeyManager {
   private static final ConcurrentMap<String, DeviceAuthKeyPair> constantValue = new ConcurrentHashMap<>();

   private DeviceKeyManager() {
   }

   static DeviceAuthKeyPair getDeviceKeyPair(String text) {
      if (text != null && !text.isBlank()) {
         return constantValue.computeIfAbsent(text, DeviceKeyManager::loadOrCreateKeyPair);
      } else {
         throw new IllegalArgumentException("missing device hwid");
      }
   }

   public static String getDevicePublicKey(String text) {
      return getDeviceKeyPair(text).getPublicKeyBase64();
   }

   public static String signDevicePayload(String text, String text2) {
      return getDeviceKeyPair(text).signBase64(text2);
   }

   private static DeviceAuthKeyPair loadOrCreateKeyPair(String text) {
      Path path = resolveKeyFilePath();

      try {
         if (Files.isRegularFile(path)) {
            return readKeyFile(path, text);
         } else {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("Ed25519");
            DeviceAuthKeyPair deviceAuthKeyPair = fromKeyPair(keyPairGenerator.generateKeyPair());
            writeKeyFile(path, text, deviceAuthKeyPair);
            return deviceAuthKeyPair;
         }
      } catch (Exception cause) {
         throw new IllegalStateException("device authorization key unavailable", cause);
      }
   }

   private static DeviceAuthKeyPair fromKeyPair(KeyPair keyPair) {
      byte[] data = keyPair.getPublic().getEncoded();
      keyPair.getPrivate().getEncoded();
      if (data.length < 32) {
         throw new IllegalStateException("invalid device public key");
      } else {
         byte[] data2 = Arrays.copyOfRange(data, data.length - 32, data.length);
         return new DeviceAuthKeyPair(data2, keyPair.getPrivate());
      }
   }

   private static DeviceAuthKeyPair readKeyFile(Path path, String text) throws Exception {
      String text2 = Files.readString(path, StandardCharsets.US_ASCII).trim();
      String[] names = text2.split("\\.", 2);
      if (names.length == 2 && "v2".equals(names[0])) {
         byte[] data = Base64.getUrlDecoder().decode(names[1]);
         byte[] data2 = unprotectWithDpapi(data);

         DeviceAuthKeyPair deviceAuthKeyPair;
         try (DataInputStream dataInputStream = new DataInputStream(new ByteArrayInputStream(data2))) {
            if (dataInputStream.readInt() != 1279806259) {
               throw new IOException("invalid device key magic");
            }

            int index = dataInputStream.readInt();
            int index2 = dataInputStream.readInt();
            if (index != 32 || index2 < 32 || index2 > 512) {
               throw new IOException("invalid device key lengths");
            }

            byte[] data3 = dataInputStream.readNBytes(index);
            byte[] data4 = dataInputStream.readNBytes(index2);
            if (data3.length != index || data4.length != index2) {
               throw new IOException("truncated device key");
            }

            PrivateKey privateKey = KeyFactory.getInstance("Ed25519").generatePrivate(new PKCS8EncodedKeySpec(data4));
            deviceAuthKeyPair = new DeviceAuthKeyPair(data3, privateKey);
         } finally {
            Arrays.fill(data2, (byte)0);
         }

         return deviceAuthKeyPair;
      } else {
         throw new IOException("invalid device key format");
      }
   }

   private static void writeKeyFile(Path path, String text, DeviceAuthKeyPair deviceAuthKeyPair) throws Exception {
      byte[] data = deviceAuthKeyPair.getPrivateKey().getEncoded();

      byte[] data2;
      try (
         ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
         DataOutputStream dataOutputStream = new DataOutputStream(byteArrayOutputStream);
      ) {
         dataOutputStream.writeInt(1279806259);
         dataOutputStream.writeInt(deviceAuthKeyPair.getByteArray().length);
         dataOutputStream.writeInt(data.length);
         dataOutputStream.write(deviceAuthKeyPair.getByteArray());
         dataOutputStream.write(data);
         dataOutputStream.flush();
         data2 = byteArrayOutputStream.toByteArray();
      }

      byte[] data3 = protectWithDpapi(data2);
      Arrays.fill(data2, (byte)0);
      String text2 = "v2." + Base64.getUrlEncoder().withoutPadding().encodeToString(data3);
      Files.createDirectories(path.getParent());
      Files.writeString(path, text2, StandardCharsets.US_ASCII, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
   }

   private static byte[] protectWithDpapi(byte[] data) {
      if (!Platform.isWindows()) {
         throw new IllegalStateException("device key requires Windows DPAPI");
      } else {
         return Crypt32Util.cryptProtectData(data);
      }
   }

   private static byte[] unprotectWithDpapi(byte[] data) {
      if (!Platform.isWindows()) {
         throw new IllegalStateException("device key requires Windows DPAPI");
      } else {
         return Crypt32Util.cryptUnprotectData(data);
      }
   }

   private static Path resolveKeyFilePath() {
      String text = System.getenv("APPDATA");
      Path path = text != null && !text.isBlank() ? Path.of(text, ".minecraft") : Path.of(System.getProperty("user.home", "."), ".minecraft");
      return path.resolve("config").resolve("lalahack-device.key");
   }
}
