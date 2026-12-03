package lalahack.util.gui;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import lalahack.util.misc.media.LhLanguage;

public final class TextUtil {
   private static final Map<LhLanguage, Map<String, String>> mapValue = new HashMap<>();
   private static volatile boolean flagValue;

   private TextUtil() {
   }

   private static void ensureLanguageMapsLoaded() {
      if (!flagValue) {
         synchronized (mapValue) {
            if (!flagValue) {
               MinecraftClient client = MinecraftClient.getInstance();
               if (client != null && client.getResourceManager() != null) {
                  mapValue.put(LhLanguage.CHINESE, loadLanguageMap("zh_cn"));
                  mapValue.put(LhLanguage.ENGLISH, loadLanguageMap("en_us"));
                  flagValue = true;
               }
            }
         }
      }
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static void reloadLanguageMaps() {
      Map map = mapValue;
      synchronized (mapValue){} // $VF: monitorenter 
      boolean flag = false /* VF: Semaphore variable */;

      try {
         flag = true;
         mapValue.clear();
         flagValue = false;
         // $VF: monitorexit
         flag = false;
      } finally {
         if (flag) {
            // $VF: monitorexit
         }
      }

      ensureLanguageMapsLoaded();
   }

   private static Map loadLanguageMap(String map) {
      HashMap map2 = new HashMap();
      MinecraftClient client = MinecraftClient.getInstance();
      if (client != null && client.getResourceManager() != null) {
         byte[] data = readResourceBytes(client, "lang/" + map + ".dat");
         boolean flag = data != null;
         if (!flag) {
            data = readResourceBytes(client, "lang/" + map + ".json");
         }

         if (data == null) {
            return map2;
         } else {
            byte[] data2 = flag ? decryptLanguageData(data) : data;

            try {
               HashMap map3;
               try (InputStreamReader inputStreamReader = new InputStreamReader(new ByteArrayInputStream(data2), StandardCharsets.UTF_8)) {
                  JsonElement element = JsonParser.parseReader(inputStreamReader);
                  if (element.isJsonObject()) {
                     for (Entry entry : element.getAsJsonObject().entrySet()) {
                        JsonElement element2 = (JsonElement)entry.getValue();
                        if (element2.isJsonPrimitive()) {
                           map2.put((String)entry.getKey(), element2.getAsString());
                        }
                     }

                     return map2;
                  }

                  map3 = map2;
               }

               return map3;
            } catch (Throwable cause) {
               return map2;
            }
         }
      } else {
         return map2;
      }
   }

   private static byte[] readResourceBytes(MinecraftClient client, String text) {
      Identifier id = Identifier.of("lalahack", text);

      try {
         byte[] data;
         try (InputStream stream = client.getResourceManager().open(id)) {
            data = stream.readAllBytes();
         }

         return data;
      } catch (Throwable cause) {
         return null;
      }
   }

   private static byte[] decryptLanguageData(byte[] data) {
      long time = -1985678460233510884L;
      long time2 = -462824951903407251L;
      byte[] data2 = new byte[data.length];

      for (int i = 0; i < data.length; i++) {
         long time3 = time ^ (long)i * -7046029254386353131L;
         time3 ^= time3 >>> 33;
         time3 *= -49064778989728563L;
         time3 ^= time3 >>> 33;
         data2[i] = (byte)((int)((long)data[i] ^ time3 >>> 56 ^ time2 >>> (i & 7) * 8));
         if ((i & 3) == 3) {
            time ^= time2;
            time2 = Long.rotateLeft(time2, 13) ^ 2685821657736338717L;
         }
      }

      int index = data2.length - 1;

      for (int j = 0; j < (index + 1) / 2; j++) {
         byte value = data2[j];
         data2[j] = data2[index - j];
         data2[index - j] = value;
      }

      return data2;
   }

   private static String getTranslation(LhLanguage lhLanguage, String text) {
      ensureLanguageMapsLoaded();
      Map<String, String> map = mapValue.getOrDefault(lhLanguage, Collections.emptyMap());
      String text2 = (String)map.get(text);
      if (text2 == null && lhLanguage == LhLanguage.CHINESE && text.startsWith("setting.") && text.endsWith(".name")) {
         String text3 = text.substring(8);
         int index = text3.indexOf(46);
         int index2 = text3.lastIndexOf(".name");
         if (index >= 0 && index2 > index) {
            String text4 = text3.substring(index + 1, index2);
            String text5 = "." + text4 + ".name";

            for (Entry entry : map.entrySet()) {
               if (((String)entry.getKey()).startsWith("setting.") && ((String)entry.getKey()).endsWith(text5)) {
                  text2 = (String)entry.getValue();
                  break;
               }
            }

            if (text2 == null) {
               text2 = humanizeKey(map, text4);
            }
         }
      }

      return text2 != null && !text2.isEmpty() ? text2 : null;
   }

   private static String humanizeKey(Map map, String text) {
      String text2 = text.replaceAll("(?<=[a-z0-9])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])", " ");
      String[] names = text2.replace('-', ' ').split("[^A-Za-z0-9]+");
      StringBuilder stringBuilder = new StringBuilder();

      for (String text4 : names) {
         if (!text4.isEmpty()) {
            String text3 = (String)map.get("setting._words." + text4 + ".name");
            if (text3 == null) {
               return null;
            }

            stringBuilder.append(text3);
         }
      }

      return stringBuilder.isEmpty() ? null : stringBuilder.toString();
   }

   public static String translateOrFallback(LhLanguage lhLanguage, String text, String text2) {
      if (lhLanguage != null && lhLanguage != LhLanguage.ENGLISH) {
         String text3 = getTranslation(lhLanguage, text);
         return text3 == null ? text2 : text3;
      } else {
         String text4 = getTranslation(LhLanguage.ENGLISH, text);
         return text4 == null ? text2 : text4;
      }
   }

   public static String moduleNameKey(String text) {
      return "module." + text + ".name";
   }

   public static String moduleDescKey(String text) {
      return "module." + text + ".desc";
   }

   public static String settingNameKey(String text, String text2) {
      return "setting." + text + "." + text2 + ".name";
   }

   public static String settingDescKey(String text, String text2) {
      return "setting." + text + "." + text2 + ".desc";
   }
}
