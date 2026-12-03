package lalahack.core.auth.credentials;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.Optional;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

public final class CredentialStore {
   private static final byte[] byteArray = "CredentialStore-v1".getBytes(StandardCharsets.UTF_8);
   private static final SecureRandom constantValue = new SecureRandom();

   private CredentialStore() {
   }

   public static Optional loadToken(String text) {
      Path path = resolveStorePath();
      if (!Files.isRegularFile(path)) {
         return Optional.empty();
      } else {
         try {
            String text2 = Files.readString(path, StandardCharsets.US_ASCII).trim();
            String[] names = text2.split("\\.", 3);
            if (names.length == 3 && "v1".equals(names[0])) {
               byte[] data = Base64.getUrlDecoder().decode(names[1]);
               byte[] data2 = Base64.getUrlDecoder().decode(names[2]);
               Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
               cipher.init(2, deriveKey(text), new GCMParameterSpec(128, data));
               byte[] data3 = cipher.doFinal(data2);

               Optional optional;
               try (DataInputStream dataInputStream = new DataInputStream(new ByteArrayInputStream(data3))) {
                  if (dataInputStream.readInt() != 1279804209) {
                     return Optional.empty();
                  }

                  String text3 = dataInputStream.readUTF();
                  String text4 = dataInputStream.readUTF();
                  if (!text3.isBlank() && text3.length() <= 64 && text4.length() <= 256) {
                     return Optional.of(new StoredCredentials(text3, text4));
                  }

                  optional = Optional.empty();
               } finally {
                  Arrays.fill(data3, (byte)0);
               }

               return optional;
            } else {
               return Optional.empty();
            }
         } catch (Exception cause) {
            return Optional.empty();
         }
      }
   }

   public static void saveToken(String text, String text2, String text3) throws IOException {
      if (text2 == null || text2.isBlank() || text2.length() > 64) {
         throw new IOException("Invalid username for credential storage.");
      } else if (text3 != null && text3.length() <= 256) {
         byte[] data = null;

         try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

            try (DataOutputStream dataOutputStream = new DataOutputStream(byteArrayOutputStream)) {
               dataOutputStream.writeInt(1279804209);
               dataOutputStream.writeUTF(text2);
               dataOutputStream.writeUTF(text3);
            }

            data = byteArrayOutputStream.toByteArray();
            byte[] data2 = new byte[12];
            constantValue.nextBytes(data2);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(1, deriveKey(text), new GCMParameterSpec(128, data2));
            byte[] data3 = cipher.doFinal(data);
            String text4 = "v1."
               + Base64.getUrlEncoder().withoutPadding().encodeToString(data2)
               + "."
               + Base64.getUrlEncoder().withoutPadding().encodeToString(data3);
            Path path = resolveStorePath();
            Files.createDirectories(path.getParent());
            Path path2 = path.resolveSibling(path.getFileName() + ".tmp");
            Files.writeString(path2, text4, StandardCharsets.US_ASCII, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);

            try {
               Files.move(path2, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
               Files.move(path2, path, StandardCopyOption.REPLACE_EXISTING);
            }
         } catch (GeneralSecurityException generalSecurityException) {
            throw new IOException("Unable to encrypt stored credentials.", generalSecurityException);
         } finally {
            if (data != null) {
               Arrays.fill(data, (byte)0);
            }
         }
      } else {
         throw new IOException("Invalid password for credential storage.");
      }
   }

   public static void deleteIfExists() throws IOException {
      Files.deleteIfExists(resolveStorePath());
   }

   private static SecretKey deriveKey(String text) throws GeneralSecurityException {
      PBEKeySpec pBEKeySpec = new PBEKeySpec(("lalahack.LaLaHack-local-" + text).toCharArray(), byteArray, 120000, 256);

      SecretKeySpec secretKeySpec;
      try {
         SecretKeyFactory secretKeyFactory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
         secretKeySpec = new SecretKeySpec(secretKeyFactory.generateSecret(pBEKeySpec).getEncoded(), "AES");
      } finally {
         pBEKeySpec.clearPassword();
      }

      return secretKeySpec;
   }

   private static Path resolveStorePath() {
      String text = System.getenv("APPDATA");
      Path path = text != null && !text.isBlank() ? Path.of(text, ".minecraft") : Path.of(System.getProperty("user.home", "."), ".minecraft");
      return path.resolve("config").resolve("lalahack-auth.dat");
   }
}
