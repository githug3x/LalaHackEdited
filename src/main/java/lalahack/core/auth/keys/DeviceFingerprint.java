package lalahack.core.auth.keys;

import java.net.NetworkInterface;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HexFormat;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public final class DeviceFingerprint {
   private DeviceFingerprint() {
   }

   public static String getOrCreateDeviceId() {
      String text = readWindowsMachineGuid();
      if (text == null || text.isBlank()) {
         text = getNetworkFingerprint();
      }

      if (text == null || text.isBlank()) {
         String text2 = System.getProperty("os.name", "unknown");
         String text3 = System.getProperty("os.arch", "unknown");
         String text4 = System.getProperty("user.name", "unknown");
         String text5 = text3;
         String text6 = text2;
         text = "fallback:" + text6 + "\u0000" + text5 + "\u0000" + text4;
      }

      return sha256Hex("lalahack.LaLaHack-Device-v1\u0000" + text);
   }

   private static String readWindowsMachineGuid() {
      if (!System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("windows")) {
         return null;
      } else {
         try {
            Process process = new ProcessBuilder("reg", "query", "HKLM\\SOFTWARE\\Microsoft\\Cryptography", "/v", "MachineGuid").redirectErrorStream(true).start();
            if (!process.waitFor(2L, TimeUnit.SECONDS)) {
               process.destroyForcibly();
               return null;
            }

            String text = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

            for (String text3 : text.split("\\R")) {
               String text2 = text3.trim();
               if (text2.toLowerCase(Locale.ROOT).startsWith("machineguid")) {
                  String[] names = text2.split("\\s+", 3);
                  if (names.length == 3 && !names[2].isBlank()) {
                     return "windows-machine-guid:" + names[2].trim();
                  }
               }
            }
         } catch (Exception cause) {
         }

         return null;
      }
   }

   private static String getNetworkFingerprint() {

      try {
         ArrayList list = new ArrayList();
         Enumeration enumeration = NetworkInterface.getNetworkInterfaces();

         while (enumeration != null && enumeration.hasMoreElements()) {
            NetworkInterface networkInterface = (NetworkInterface)enumeration.nextElement();

            try {
               if (!networkInterface.isLoopback() && !networkInterface.isVirtual() && !networkInterface.isPointToPoint()) {
                  byte[] data = networkInterface.getHardwareAddress();
                  if (data != null && data.length > 0) {
                     list.add(HexFormat.of().formatHex(data));
                  }
               }
            } catch (Exception cause) {
            }
         }

         Collections.sort(list);
         return list.isEmpty() ? null : "hardware-addresses:" + String.join("|", list);
      } catch (Exception caught) {
         return null;
      }
   }

   private static String sha256Hex(String text) {
      try {
         return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
      } catch (Exception cause) {
         throw new IllegalStateException("SHA-256 is unavailable.", cause);
      }
   }
}
