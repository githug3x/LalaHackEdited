package lalahack.core.media;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import net.fabricmc.loader.api.FabricLoader;
import lalahack.util.domain.common.game_state.ScanListener;
import lalahack.util.types.records.ScanState;
public class NeteaseLoginManager {
   private final String label;
   private static final HttpClient constantValue = HttpClient.newBuilder().followRedirects(Redirect.NORMAL).build();
   private String unikey;
   private ScanState scanState = ScanState.NONE;
   private Map<String, String> mapValue = new HashMap<>();
   private static NeteaseLoginManager neteaseLoginManager;
   private ScheduledExecutorService scheduledExecutorService;
   private AtomicBoolean atomicBoolean = new AtomicBoolean(false);
   private Consumer<Map<String, String>> consumer;

   private static Path getSessionFilePath() {
      return FabricLoader.getInstance().getGameDir().resolve("lalahack").resolve("music").resolve("login.json");
   }

   public static synchronized NeteaseLoginManager getInstance() {
      if (neteaseLoginManager == null) {
         neteaseLoginManager = new NeteaseLoginManager();
      }

      return neteaseLoginManager;
   }

   public void setConsumer(Consumer<Map<String, String>> consumer2) {
      this.consumer = consumer2;
   }

   public NeteaseLoginManager() {
      String text = UUID.randomUUID().toString().replace("-", "");
      this.label = "os=pc; appver=2.9.7; osver=Microsoft-Windows-10-Professional-build-19044-64bit; channel=netease; __csrf=" + text;
      this.loadSession();
   }

   private void loadSession() {
      try {
         Path path = getSessionFilePath();
         if (!Files.exists(path)) {
            return;
         }

         String text = Files.readString(path, StandardCharsets.UTF_8);
         JsonObject json = JsonParser.parseString(text).getAsJsonObject();
         HashMap<String, String> map = new HashMap<>();

         for (Entry<String, JsonElement> entry : json.entrySet()) {
            map.put((String)entry.getKey(), ((JsonElement)entry.getValue()).getAsString());
         }

         if (!map.isEmpty()) {
            this.mapValue.putAll(map);
            this.scanState = ScanState.SUCCESS;
            System.out.println("[NeteaseLoginManager] Loaded saved cookies, auto logged in.");
            if (this.consumer != null) {
               this.consumer.accept(new HashMap(this.mapValue));
            }
         }
      } catch (Throwable cause) {
         System.err.println("[NeteaseLoginManager] Failed to load cookies: " + cause.getMessage());
      }
   }

   private void saveSession() {

      try {
         Path path = getSessionFilePath();
         Files.createDirectories(path.getParent());
         JsonObject json = new JsonObject();

         for (Entry<String, String> entry : this.mapValue.entrySet()) {
            json.addProperty((String)entry.getKey(), (String)entry.getValue());
         }

         Files.writeString(path, new GsonBuilder().setPrettyPrinting().create().toJson(json), StandardCharsets.UTF_8);
         System.out.println("[NeteaseLoginManager] Cookies saved to disk.");
      } catch (Throwable cause) {
         System.err.println("[NeteaseLoginManager] Failed to save cookies: " + cause.getMessage());
      }
   }

   private void deleteSessionFile() {
      try {
         Path path = getSessionFilePath();
         Files.deleteIfExists(path);
      } catch (Throwable cause) {
      }
   }

   public void logout() {
      this.stopPolling();
      this.scanState = ScanState.NONE;
      this.mapValue.clear();
      this.unikey = null;
      this.deleteSessionFile();
      if (this.consumer != null) {
         this.consumer.accept(null);
      }
   }

   public CompletableFuture supplyAsync() {
      return CompletableFuture.supplyAsync(this::fetchUnikey);
   }

   public BufferedImage generateQrImage(String text) {

      try {
         String text2 = "https://music.163.com/login?codekey=" + text;
         QRCodeWriter qRCodeWriter = new QRCodeWriter();
         BitMatrix bitMatrix = qRCodeWriter.encode(text2, BarcodeFormat.QR_CODE, 200, 200);
         BufferedImage bufferedImage = new BufferedImage(200, 200, 1);

         for (int i = 0; i < 200; i++) {
            for (int j = 0; j < 200; j++) {
               bufferedImage.setRGB(i, j, bitMatrix.get(i, j) ? -16777216 : -1);
            }
         }

         return bufferedImage;
      } catch (Exception cause) {
         cause.printStackTrace();
         return null;
      }
   }

   public void startLoginPolling(String text, ScanListener scanListener) {
      if (!this.atomicBoolean.get()) {
         if (this.scheduledExecutorService == null || this.scheduledExecutorService.isShutdown()) {
            this.scheduledExecutorService = Executors.newSingleThreadScheduledExecutor(NeteaseLoginManager::threadFactory);
         }

         this.atomicBoolean.set(true);
         this.scheduledExecutorService.scheduleAtFixedRate(() -> this.pollScanState(text, scanListener), 0L, 2L, TimeUnit.SECONDS);
      }
   }

   public void stopPolling() {
      this.atomicBoolean.set(false);
      if (this.scheduledExecutorService != null && !this.scheduledExecutorService.isShutdown()) {
         this.scheduledExecutorService.shutdown();

         try {
            if (!this.scheduledExecutorService.awaitTermination(2L, TimeUnit.SECONDS)) {
               this.scheduledExecutorService.shutdownNow();
            }
         } catch (InterruptedException interruptedException) {
            this.scheduledExecutorService.shutdownNow();
         }

         this.scheduledExecutorService = null;
      }
   }

   public ScanState getScanState() {
      return this.scanState;
   }

   public Map createHashMap() {
      return new HashMap(this.mapValue);
   }

   public boolean isScanSuccess() {
      return this.scanState == ScanState.SUCCESS && !this.mapValue.isEmpty();
   }

   private void pollScanState(String now, ScanListener now2) {
      if (this.atomicBoolean.get()) {
         try {
            long now3 = System.currentTimeMillis();
            String text = "https://music.163.com/api/login/qrcode/client/login?t=" + now3;
            String text2 = "key=" + now + "&type=1";
            HttpRequest httpRequest = HttpRequest.newBuilder()
               .uri(URI.create(text))
               .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
               .header("Referer", "https://music.163.com/")
               .header("Content-Type", "application/x-www-form-urlencoded")
               .header("Cookie", this.label)
               .POST(BodyPublishers.ofString(text2))
               .build();
            java.net.http.HttpResponse httpResponse = constantValue.send(httpRequest, BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (httpResponse.statusCode() == 200) {
               JsonObject json = JsonParser.parseString((String)httpResponse.body()).getAsJsonObject();
               int index = json.get("code").getAsInt();
               switch (index) {
                  case 800:
                     this.scanState = ScanState.EXPIRED;
                     this.atomicBoolean.set(false);
                     now2.postStateChange(this.scanState, "\u4e8c\u7ef4\u7801\u5df2\u8fc7\u671f\uff0c\u8bf7\u70b9\u51fb\u5237\u65b0");
                     break;
                  case 801:
                     this.scanState = ScanState.WAITING_SCAN;
                     now2.postStateChange(this.scanState, "\u8bf7\u4f7f\u7528\u7f51\u6613\u4e91\u97f3\u4e50 APP \u626b\u7801");
                     break;
                  case 802:
                     this.scanState = ScanState.SCANNED;
                     now2.postStateChange(this.scanState, "\u5df2\u626b\u7801\uff0c\u8bf7\u5728\u624b\u673a\u4e0a\u786e\u8ba4\u767b\u5f55");
                     break;
                  case 803:
                     this.scanState = ScanState.SUCCESS;
                     this.atomicBoolean.set(false);

                     for (String text3 : httpResponse.headers().allValues("Set-Cookie")) {
                        String[] names = text3.split(";")[0].split("=", 2);
                        if (names.length == 2) {
                           this.mapValue.put(names[0].trim(), names[1].trim());
                        }
                     }

                     if (json.has("cookie")) {
                        String[] names2 = json.get("cookie").getAsString().split("; ");

                        for (String text4 : names2) {
                           String[] names3 = text4.split("=", 2);
                           if (names3.length == 2) {
                              this.mapValue.put(names3[0].trim(), names3[1].trim());
                           }
                        }
                     }

                     this.saveSession();
                     if (this.consumer != null) {
                        this.consumer.accept(new HashMap(this.mapValue));
                     }

                     now2.onLoginResponse(this.mapValue);
                     now2.postStateChange(this.scanState, "\u767b\u5f55\u6210\u529f");
                     break;
                  case 8821:
                     this.scanState = ScanState.FAILED;
                     this.atomicBoolean.set(false);
                     now2.postStateChange(this.scanState, "\u7f51\u6613\u4e91\u98ce\u63a7\u62e6\u622a\uff0c\u8bf7\u5237\u65b0\u91cd\u8bd5");
                     break;
                  default:
                     System.out.println("[NeteaseLoginManager] Unknown code: " + index);
               }
            }
         } catch (Exception cause) {
            now2.postStateChange(ScanState.FAILED, "\u7f51\u7edc\u9519\u8bef: " + cause.getMessage());
            this.atomicBoolean.set(false);
         }
      }
   }

   private static Thread threadFactory(Runnable action) {
      Thread thread = new Thread(action, "NeteaseLogin-Polling");
      thread.setDaemon(true);
      return thread;
   }

   private String fetchUnikey() {

      try {
         String text = "https://music.163.com/api/login/qrcode/unikey";
         HttpRequest httpRequest = HttpRequest.newBuilder()
            .uri(URI.create(text))
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
            .header("Referer", "https://music.163.com/")
            .header("Content-Type", "application/x-www-form-urlencoded")
            .header("Cookie", this.label)
            .POST(BodyPublishers.ofString("type=1"))
            .build();
         java.net.http.HttpResponse httpResponse = constantValue.send(httpRequest, BodyHandlers.ofString(StandardCharsets.UTF_8));
         if (httpResponse.statusCode() == 200) {
            JsonObject json = JsonParser.parseString((String)httpResponse.body()).getAsJsonObject();
            if (json.has("unikey")) {
               this.unikey = json.get("unikey").getAsString();
               return this.unikey;
            }

            if (json.has("data")) {
               JsonObject json2 = json.getAsJsonObject("data");
               if (json2.has("unikey")) {
                  this.unikey = json2.get("unikey").getAsString();
                  return this.unikey;
               }
            }
         }

         this.scanState = ScanState.FAILED;
         throw new IOException("Failed to get unikey: HTTP " + httpResponse.statusCode());
      } catch (Exception cause) {
         this.scanState = ScanState.FAILED;
         throw new RuntimeException("Error in fetchUnikey: " + cause.getMessage(), cause);
      }
   }
}
