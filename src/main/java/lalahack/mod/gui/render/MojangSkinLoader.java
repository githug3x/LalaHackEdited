package lalahack.mod.gui.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import lalahack.util.domain.ui.SkinTextureEntry;
import lalahack.util.domain.ui.SkinTextureInfo;

public final class MojangSkinLoader {
   private static final Map mapValue = new ConcurrentHashMap();

   private MojangSkinLoader() {
   }

   public static SkinTextureEntry loadSkin(String text) {
      String text2 = normalizeKey(text);
      SkinTextureEntry skinTextureEntry = getCachedSkin(text);
      if (skinTextureEntry != null) {
         return skinTextureEntry;
      } else {
         try {
            String text3 = fetchMojangUuid(text);
            if (text3 == null) {
               return null;
            } else {
               SkinTextureInfo skinTextureInfo = fetchSkinProfile(text3);
               if (skinTextureInfo == null) {
                  return null;
               } else {
                  NativeImage nativeImage = downloadSkinImage(skinTextureInfo);
                  if (nativeImage == null) {
                     return null;
                  } else {
                     Identifier id = Identifier.of("lalahack", "skin/custom_" + sanitizeFileName(text2));
                     SkinTextureEntry now = new SkinTextureEntry(id, skinTextureInfo.isFlagValue(), text, System.currentTimeMillis());
                     mapValue.put(text2, now);
                     MinecraftClient client = MinecraftClient.getInstance();
                     client.execute(() -> registerSkinOnClientThread(client, text2, now, nativeImage));
                     return now;
                  }
               }
            }
         } catch (Exception cause) {
            return null;
         }
      }
   }

   public static SkinTextureEntry getCachedSkin(String text) {
      String text2 = normalizeKey(text);
      SkinTextureEntry skinTextureEntry = (SkinTextureEntry)mapValue.get(text2);
      if (skinTextureEntry != null && !skinTextureEntry.isExpired()) {
         return skinTextureEntry;
      } else {
         if (skinTextureEntry != null) {
            mapValue.remove(text2, skinTextureEntry);
         }

         return null;
      }
   }

   public static void invalidateSkinCache(String text) {
      mapValue.remove(normalizeKey(text));
   }

   private static void registerSkinTexture(MinecraftClient client, String text, SkinTextureEntry skinTextureEntry, NativeImage nativeImage) {
      NativeImageBackedTexture nativeImageBackedTexture = null;

      try {
         nativeImageBackedTexture = new NativeImageBackedTexture(() -> skinTextureName(skinTextureEntry), nativeImage);
         client.getTextureManager().registerTexture(skinTextureEntry.getIdentifier(), nativeImageBackedTexture);
         skinTextureEntry.setFlagValue2();
      } catch (Throwable cause) {
         if (nativeImageBackedTexture != null) {
            nativeImageBackedTexture.close();
         } else {
            nativeImage.close();
         }

         mapValue.remove(text, skinTextureEntry);
      }
   }

   private static String fetchMojangUuid(String text) throws Exception {
      String text2 = URLEncoder.encode(text, StandardCharsets.UTF_8).replace("+", "%20");
      URL url = URI.create("https://api.mojang.com/users/profiles/minecraft/" + text2).toURL();
      HttpURLConnection httpURLConnection = openHttpConnection(url, 5000);

      Object object;
      try {
         if (httpURLConnection.getResponseCode() == 200) {
            JsonObject json = readJsonResponse(httpURLConnection);
            return json.has("id") ? json.get("id").getAsString() : null;
         }

         object = null;
      } finally {
         httpURLConnection.disconnect();
      }

      return (String)object;
   }

   private static SkinTextureInfo fetchSkinProfile(String text) throws Exception {
      URL url = URI.create("https://sessionserver.mojang.com/session/minecraft/profile/" + text.replace("-", "")).toURL();
      HttpURLConnection httpURLConnection = openHttpConnection(url, 5000);

      SkinTextureInfo skinTextureInfo;
      try {
         if (httpURLConnection.getResponseCode() != 200) {
            return null;
         }

         JsonObject json = readJsonResponse(httpURLConnection);
         JsonArray array = json.has("properties") && json.get("properties").isJsonArray() ? json.getAsJsonArray("properties") : null;
         if (array == null) {
            return null;
         }

         String text2 = null;

         for (int i = 0; i < array.size(); i++) {
            JsonObject json2 = array.get(i).getAsJsonObject();
            if ("textures".equals(json2.has("name") ? json2.get("name").getAsString() : "")) {
               text2 = json2.has("value") ? json2.get("value").getAsString() : null;
               break;
            }
         }

         if (text2 == null) {
            return null;
         }

         JsonObject json3 = JsonParser.parseString(new String(Base64.getDecoder().decode(text2), StandardCharsets.UTF_8)).getAsJsonObject();
         JsonObject json4 = json3.getAsJsonObject("textures");
         if (json4 == null) {
            return null;
         }

         JsonObject json5 = json4.getAsJsonObject("SKIN");
         if (json5 == null || !json5.has("url")) {
            return null;
         }

         JsonObject json6 = json5.getAsJsonObject("metadata");
         boolean flag = json6 != null && json6.has("model") && "slim".equals(json6.get("model").getAsString());
         skinTextureInfo = new SkinTextureInfo(json5.get("url").getAsString(), flag);
      } finally {
         httpURLConnection.disconnect();
      }

      return skinTextureInfo;
   }

   private static NativeImage downloadSkinImage(SkinTextureInfo skinTextureInfo) throws Exception {
      HttpURLConnection httpURLConnection = openHttpConnection(URI.create(skinTextureInfo.getLabel()).toURL(), 10000);

      Object object;
      try {
         if (httpURLConnection.getResponseCode() == 200) {
            try (InputStream stream = httpURLConnection.getInputStream()) {
               return NativeImage.read(stream);
            }
         }

         object = null;
      } finally {
         httpURLConnection.disconnect();
      }

      return (NativeImage)object;
   }

   private static HttpURLConnection openHttpConnection(URL url, int index) throws Exception {
      HttpURLConnection httpURLConnection = (HttpURLConnection)url.openConnection();
      httpURLConnection.setRequestMethod("GET");
      httpURLConnection.setConnectTimeout(5000);
      httpURLConnection.setReadTimeout(index);
      httpURLConnection.setRequestProperty("User-Agent", "Onyx/1.0");
      return httpURLConnection;
   }

   private static JsonObject readJsonResponse(HttpURLConnection httpURLConnection) throws Exception {

      JsonObject json;
      try (InputStream stream = httpURLConnection.getInputStream()) {
         json = JsonParser.parseString(new String(stream.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
      }

      return json;
   }

   private static String normalizeKey(String text) {
      return text.toLowerCase(Locale.ROOT);
   }

   private static String sanitizeFileName(String text) {
      return text.replaceAll("[^a-z0-9/._-]", "_");
   }

   private static String skinTextureName(SkinTextureEntry skinTextureEntry) {
      return skinTextureEntry.getIdentifier().toString();
   }

   private static void registerSkinOnClientThread(MinecraftClient client, String text, SkinTextureEntry skinTextureEntry, NativeImage nativeImage) {
      registerSkinTexture(client, text, skinTextureEntry, nativeImage);
   }
}
