package lalahack.core.media;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.imageio.ImageIO;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import lalahack.mod.gui.text.AlbumArtTexture;
import lalahack.util.domain.common.media.AlbumArtRequest;
import lalahack.util.domain.common.media.SongInfo;
import lalahack.util.render.graphics.TextureLruCache;
import lalahack.util.security.RetryBackoffEntry;

public final class AlbumArtCacheManager {
   private static final ExecutorService constantValue = Executors.newFixedThreadPool(4, AlbumArtCacheManager::fetchExecutorThreadFactory);
   private static final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(AlbumArtCacheManager::schedulerThreadFactory);
   private final MusicApiClient musicApiClient;
   private final Set<Long> setValue = ConcurrentHashMap.newKeySet();
   private final Map<Long, AlbumArtRequest> mapValue = new ConcurrentHashMap();
   private final Map<Long, RetryBackoffEntry> retryBackoffEntries = new ConcurrentHashMap();
   private final Map<Long, String> artUrlCache = new ConcurrentHashMap();
   private final Object objectValue = new Object();
   private ScheduledFuture scheduledFuture;
   private long timeValue;
   private volatile long retryDelayMillis = 5000L;
   private volatile long nextRetryAtMillis;
   private volatile int countValue;
   private volatile int lastBatchTotal;
   private volatile int lastBatchCachedCount;
   private volatile String label = "";
   private volatile String lastStatusDetail = "";
   private final Map<Long, AlbumArtTexture> textureCache = new TextureLruCache(this, 16, 0.75F, true);

   public AlbumArtCacheManager(MusicApiClient musicApiClient2) {
      this.musicApiClient = musicApiClient2;
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public String buildDebugSummary() {
      Map map = this.textureCache;
      synchronized (this.textureCache){} // $VF: monitorenter 
      boolean flag = false /* VF: Semaphore variable */;

      int index;
      try {
         flag = true;
         index = this.textureCache.size();
         // $VF: monitorexit
         flag = false;
      } finally {
         if (flag) {
            // $VF: monitorexit
         }
      }

      StringBuilder stringBuilder = new StringBuilder("albumArt pending=")
         .append(this.mapValue.size())
         .append(" inflight=")
         .append(this.setValue.size())
         .append(" cached=")
         .append(index)
         .append(" misses=")
         .append(this.retryBackoffEntries.size())
         .append(" batch=")
         .append(this.countValue)
         .append("->")
         .append(this.lastBatchTotal)
         .append(" pics=")
         .append(this.lastBatchCachedCount);
      long now = this.nextRetryAtMillis - System.currentTimeMillis();
      if (now > 0L) {
         stringBuilder.append(" blocked=").append((now + 999L) / 1000L).append('s');
         if (!this.label.isEmpty()) {
            stringBuilder.append('(').append(this.label).append(')');
         }
      }

      if (!this.lastStatusDetail.isEmpty()) {
         stringBuilder.append(' ').append(this.lastStatusDetail);
      }

      return stringBuilder.toString();
   }

   public Identifier getOrRequestAlbumArt(long time, String text) {
      if (text != null && !text.isBlank()) {
         Identifier id = this.getCachedTextureId(time);
         if (id != null) {
            return id;
         } else if (time > 0L && !this.isInRetryCooldown(time) && !this.setValue.contains(time)) {
            this.startAsyncFetch(time, () -> albumArtUrlSupplier(text));
            return null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public Identifier getOrRequestAlbumArtForSong(SongInfo song, Function<SongInfo, String> function) {
      if (song == null) {
         return null;
      } else {
         long time = song.getTimeValue();
         Identifier id = this.getCachedTextureId(time);
         if (id != null) {
            return id;
         } else if (time <= 0L) {
            return null;
         } else {
            AlbumArtRequest albumArtRequest = (AlbumArtRequest)this.mapValue.get(time);
            if (albumArtRequest != null) {
               albumArtRequest.requestedAtMillis = System.currentTimeMillis();
            }

            if (!this.isInRetryCooldown(time) && !this.setValue.contains(time)) {
               String text = song.getLabel4();
               if (text == null || text.isBlank()) {
                  text = (String)this.artUrlCache.get(time);
               }

               if (text != null && !text.isBlank()) {
                  String imageUrl = text;
                  this.startAsyncFetch(time, () -> cachedArtUrlSupplier(imageUrl));
                  return null;
               } else {
                  long time2 = isNeteaseSource(song) ? parseSongId(song) : -1L;
                  if (time2 > 0L) {
                     this.enqueueBatchFetch(time, time2);
                     return null;
                  } else {
                     if (function != null) {
                        this.startAsyncFetch(time, () -> resolveArtUrlFromFunction(function, song));
                     }

                     return null;
                  }
               }
            } else {
               return null;
            }
         }
      }
   }

   public void clearAll() {
      MinecraftClient client = MinecraftClient.getInstance();
      client.execute(this::destroyAllCachedTextures);
      this.setValue.clear();
      this.mapValue.clear();
      this.retryBackoffEntries.clear();
      this.artUrlCache.clear();
      this.retryDelayMillis = 5000L;
      this.nextRetryAtMillis = 0L;
      this.countValue = 0;
      this.lastBatchTotal = 0;
      this.lastBatchCachedCount = 0;
      this.label = "";
      this.lastStatusDetail = "";
   }

   public void cleanupExpired(long now) {
      long now2 = System.currentTimeMillis();
      this.retryBackoffEntries.entrySet().removeIf(entry -> isRetryBackoffExpired(now2, entry));
      this.mapValue.entrySet().removeIf(entry -> isStalePendingRequest(now2, entry));
      MinecraftClient client = MinecraftClient.getInstance();
      client.execute(() -> this.evictExpiredTextures(now2, now));
   }

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private Identifier getCachedTextureId(long time) {
      Map map = this.textureCache;
      synchronized (this.textureCache){} // $VF: monitorenter 

      try {
         AlbumArtTexture albumArtTexture = (AlbumArtTexture)this.textureCache.get(time);
         if (albumArtTexture == null) {
            // $VF: monitorexit
            return null;
         } else {
            albumArtTexture.timeValue = System.currentTimeMillis();
            // $VF: monitorexit
            return albumArtTexture.identifier;
         }
      } finally {
         // $VF: monitorexit
      }
   }

   private void enqueueBatchFetch(long now, long now2) {
      this.mapValue.computeIfAbsent(now, key -> createQueuedRequest(now2, key)).requestedAtMillis = System.currentTimeMillis();
      this.scheduleProcessing(200L);
   }

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void scheduleProcessing(long now) {
      long now2 = System.currentTimeMillis();
      long time = Math.max(Math.max(0L, now), this.nextRetryAtMillis - now2);
      long time2 = now2 + time;
      Object object = this.objectValue;
      synchronized (this.objectValue){} // $VF: monitorenter 

      try {
         if (this.scheduledFuture != null && !this.scheduledFuture.isDone() && this.timeValue <= time2) {
            // $VF: monitorexit
         } else {
            if (this.scheduledFuture != null) {
               this.scheduledFuture.cancel(false);
            }

            this.timeValue = time2;
            this.scheduledFuture = scheduler.schedule(this::processScheduledQueue, time, TimeUnit.MILLISECONDS);
            // $VF: monitorexit
         }
      } finally {
         // $VF: monitorexit
      }
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void processScheduledQueue() {
      Object object = this.objectValue;
      synchronized (this.objectValue){} // $VF: monitorenter 
      boolean flag = false /* VF: Semaphore variable */;

      try {
         flag = true;
         this.scheduledFuture = null;
         // $VF: monitorexit
         flag = false;
      } finally {
         if (flag) {
            // $VF: monitorexit
         }
      }

      long now = System.currentTimeMillis();
      this.mapValue.entrySet().removeIf(entry -> isStaleQueuedRequest(now, entry));
      if (!this.mapValue.isEmpty()) {
         long time = this.nextRetryAtMillis - now;
         if (time > 0L) {
            this.scheduleProcessing(time);
         } else {
            if (this.nextRetryAtMillis != 0L) {
               this.nextRetryAtMillis = 0L;
               logMessage("album art batching resumed, " + this.mapValue.size() + " pending");
            }

            LinkedHashMap<Long, Long> map = new LinkedHashMap<>();

            for (Entry entry2 : this.mapValue.entrySet()) {
               if (map.size() >= 50) {
                  break;
               }

               map.putIfAbsent(((AlbumArtRequest)entry2.getValue()).timeValue, (Long)entry2.getKey());
            }

            int size = map.size();
            this.countValue = size;

            List<SongInfo> list;
            try {
               list = this.musicApiClient.fetchSongDetails(new ArrayList(map.keySet()));
            } catch (InterruptedException interruptedException) {
               Thread.interrupted();
               this.handleBatchFailure("interrupted", size);
               return;
            } catch (Throwable cause) {
               this.handleBatchFailure(cause.getClass().getSimpleName() + (cause.getMessage() == null ? "" : ": " + cause.getMessage()), size);
               return;
            }

            if (list.isEmpty()) {
               this.handleBatchFailure("empty response", size);
            } else {
               this.retryDelayMillis = 5000L;
               this.label = "";
               int count = 0;

               for (SongInfo song : list) {
                  Long value = (Long)map.remove(song.getTimeValue());
                  if (value != null) {
                     this.mapValue.remove(value);
                     String text = song.getLabel4();
                     if (text != null && !text.isBlank()) {
                        count++;
                        this.cacheArtUrl(value, text);
                        this.startAsyncFetch(value, () -> songArtUrlSupplier(text));
                     } else {
                        this.markPermanentFailure(value);
                     }
                  }
               }

               int size2 = map.size();

               for (Long value2 : map.values()) {
                  this.mapValue.remove(value2);
                  this.escalateRetryBackoff(value2);
               }

               this.lastBatchTotal = list.size();
               this.lastBatchCachedCount = count;
               int size3 = list.size();
               String text2 = size2 > 0 ? ", " + size2 + " unanswered" : "";
               int index = size3;
               logMessage("album art batch " + size + " ids -> " + index + " songs, " + count + " covers" + text2);
               if (!this.mapValue.isEmpty()) {
                  this.scheduleProcessing(200L);
               }
            }
         }
      }
   }

   private void handleBatchFailure(String text, int index) {
      long time = this.retryDelayMillis;
      this.nextRetryAtMillis = System.currentTimeMillis() + time;
      this.retryDelayMillis = Math.min(time * 2L, 20000L);
      this.label = text;
      this.lastBatchTotal = 0;
      this.lastBatchCachedCount = 0;
      logMessage("album art batch " + index + " ids failed (" + text + "), retry in " + time + "ms");
      this.scheduleProcessing(time);
   }

   private void cacheArtUrl(long time, String text) {
      if (this.artUrlCache.size() >= 512) {
         this.artUrlCache.clear();
      }

      this.artUrlCache.put(time, text);
   }

   private void startAsyncFetch(long time, Supplier<String> supplier) {
      if (this.setValue.add(time)) {
         MinecraftClient client = MinecraftClient.getInstance();
         Identifier id = Identifier.of("lalahack", "music/album_" + time);
         CompletableFuture.runAsync(() -> this.runFetchTask(supplier, time, client, id), constantValue);
      }
   }

   private void registerAlbumTexture(MinecraftClient client, long time, Identifier id, NativeImage nativeImage) {
      NativeImageBackedTexture nativeImageBackedTexture = null;

      try {
         nativeImageBackedTexture = new NativeImageBackedTexture(() -> textureIdToString(id), nativeImage);
         client.getTextureManager().registerTexture(id, nativeImageBackedTexture);
         synchronized (this.textureCache) {
            this.textureCache.put(time, new AlbumArtTexture(id, nativeImageBackedTexture));
         }

         this.retryBackoffEntries.remove(time);
         this.lastStatusDetail = "ok id=" + time;
      } catch (Throwable cause) {
         if (nativeImageBackedTexture != null) {
            nativeImageBackedTexture.close();
         } else {
            nativeImage.close();
         }

         this.handleFetchFailure(time, "register failed");
      }
   }

   private boolean isInRetryCooldown(long time) {
      RetryBackoffEntry retryBackoffEntry = (RetryBackoffEntry)this.retryBackoffEntries.get(time);
      if (retryBackoffEntry == null) {
         return false;
      } else if (System.currentTimeMillis() - retryBackoffEntry.timeValue < retryBackoffEntry.cooldownMillis) {
         return true;
      } else {
         this.retryBackoffEntries.remove(time, retryBackoffEntry);
         return false;
      }
   }

   private void markPermanentFailure(long time) {
      this.retryBackoffEntries.put(time, new RetryBackoffEntry(600000L));
   }

   private void escalateRetryBackoff(long time) {
      RetryBackoffEntry retryBackoffEntry = (RetryBackoffEntry)this.retryBackoffEntries.get(time);
      this.retryBackoffEntries.put(time, new RetryBackoffEntry(retryBackoffEntry == null ? 5000L : Math.min(retryBackoffEntry.cooldownMillis * 2L, 60000L)));
   }

   private void handleFetchFailure(long time, String text) {
      boolean flag = this.retryBackoffEntries.get(time) == null;
      this.escalateRetryBackoff(time);
      this.lastStatusDetail = text + " id=" + time;
      if (flag) {
         logMessage("album art " + text + " id=" + time);
      }
   }

   private static void logMessage(String text) {
      System.out.println("[MusicPlayer] " + text);
   }

   private static boolean isNeteaseSource(SongInfo song) {
      String text = song.getLabel5();
      return text == null || text.isBlank() || text.trim().equalsIgnoreCase("netease");
   }

   private static long parseSongId(SongInfo song) {
      String text = song.getLabel();
      if (text != null && !text.isBlank()) {
         try {
            return Long.parseLong(text.trim());
         } catch (NumberFormatException numberFormatException) {
            return -1L;
         }
      } else {
         return song.getTimeValue();
      }
   }

   private static NativeImage downloadAlbumArt(String text) {
      NativeImage nativeImage = fetchImage(text, true);
      return nativeImage != null ? nativeImage : fetchImage(text, false);
   }

   private static NativeImage fetchImage(String text, boolean flag) {

      try {
         String text2 = text;
         if (text.startsWith("http://")) {
            text2 = "https://" + text.substring(7);
         }

         if (flag && !text2.contains("param=")) {
            text2 = text2 + (text2.contains("?") ? "&" : "?") + "param=130y130";
         }

         HttpURLConnection httpURLConnection = (HttpURLConnection)URI.create(text2).toURL().openConnection();
         httpURLConnection.setInstanceFollowRedirects(true);
         httpURLConnection.setConnectTimeout(6000);
         httpURLConnection.setReadTimeout(10000);
         httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; Trident/7.0; rv:11.0) like Gecko");
         httpURLConnection.setRequestProperty("Accept", "image/jpeg, image/png");
         int index = httpURLConnection.getResponseCode();
         if (index == 200) {
            NativeImage nativeImage;
            try (InputStream stream = httpURLConnection.getInputStream()) {
               nativeImage = decodeImage(stream.readAllBytes());
            }

            return nativeImage;
         }
      } catch (Throwable cause) {
      }

      return null;
   }

   private static NativeImage decodeImage(byte[] data) {
      if (data != null && data.length >= 8) {
         boolean flag = (data[0] & 255) == 137 && data[1] == 80 && data[2] == 78 && data[3] == 71;
         if (flag) {
            try {
               return NativeImage.read(new ByteArrayInputStream(data));
            } catch (Throwable cause) {
            }
         }

         try {
            BufferedImage bufferedImage = ImageIO.read(new ByteArrayInputStream(data));
            return bufferedImage == null ? null : toNativeImage(bufferedImage);
         } catch (Throwable caught) {
            return null;
         }
      } else {
         return null;
      }
   }

   private static NativeImage toNativeImage(BufferedImage bufferedImage) {
      int index = bufferedImage.getWidth();
      int index2 = bufferedImage.getHeight();
      NativeImage nativeImage = new NativeImage(index, index2, false);

      for (int i = 0; i < index2; i++) {
         for (int j = 0; j < index; j++) {
            int index3 = bufferedImage.getRGB(j, i);
            int index4 = index3 >> 16 & 0xFF;
            int index5 = index3 >> 8 & 0xFF;
            int index6 = index3 & 0xFF;
            nativeImage.setColorArgb(j, i, index3 & 0xFF000000 | index6 << 16 | index5 << 8 | index4);
         }
      }

      return nativeImage;
   }

   private static String textureIdToString(Identifier id) {
      return id.toString();
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void runFetchTask(Supplier supplier, long time, MinecraftClient client, Identifier id) {
      boolean flag = false;
      boolean flag2 = false /* VF: Semaphore variable */;

      label87: {
         label96: {
            try {
               flag2 = true;
               String text = (String)supplier.get();
               if (text == null || text.isBlank()) {
                  this.handleFetchFailure(time, "nourl");
                  flag2 = false;
                  break label87;
               }

               NativeImage nativeImage = downloadAlbumArt(text);
               if (nativeImage == null) {
                  this.handleFetchFailure(time, "download failed");
                  flag2 = false;
                  break label96;
               }

               flag = true;

               try {
                  client.execute(() -> this.onAlbumArtLoaded(client, time, id, nativeImage));
                  flag2 = false;
                  return;
               } catch (Throwable cause) {
                  flag = false;
                  nativeImage.close();
                  throw cause;
               }
            } catch (Throwable caught) {
               this.handleFetchFailure(time, "ex " + caught.getClass().getSimpleName());
               flag2 = false;
            } finally {
               if (flag2) {
                  if (!flag) {
                     this.setValue.remove(time);
                  }
               }
            }

            if (!flag) {
               this.setValue.remove(time);
            }

            return;
         }

         this.setValue.remove(time);
         return;
      }

      this.setValue.remove(time);
   }

   private void onAlbumArtLoaded(MinecraftClient client, long time, Identifier id, NativeImage nativeImage) {
      try {
         this.registerAlbumTexture(client, time, id, nativeImage);
      } finally {
         this.setValue.remove(time);
      }
   }

   private static String songArtUrlSupplier(String text) {
      return text;
   }

   private static boolean isStaleQueuedRequest(long time, Entry entry) {
      return time - ((AlbumArtRequest)entry.getValue()).requestedAtMillis > 1500L;
   }

   private static AlbumArtRequest createQueuedRequest(long time, Long value) {
      return new AlbumArtRequest(time);
   }

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void evictExpiredTextures(long time, long time2) {
      Map map = this.textureCache;
      synchronized (this.textureCache){} // $VF: monitorenter 

      try {
         Iterator iterator = this.textureCache.entrySet().iterator();

         while (iterator.hasNext()) {
            Entry entry = (Entry)iterator.next();
            if (time - ((AlbumArtTexture)entry.getValue()).timeValue > time2) {
               ((AlbumArtTexture)entry.getValue()).destroyAlbumArtTexture();
               iterator.remove();
            }
         }

         // $VF: monitorexit
      } finally {
         // $VF: monitorexit
      }
   }

   private static boolean isStalePendingRequest(long time, Entry entry) {
      return time - ((AlbumArtRequest)entry.getValue()).requestedAtMillis > 1500L;
   }

   private static boolean isRetryBackoffExpired(long time, Entry entry) {
      return time - ((RetryBackoffEntry)entry.getValue()).timeValue > ((RetryBackoffEntry)entry.getValue()).cooldownMillis;
   }

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void destroyAllCachedTextures() {
      Map map = this.textureCache;
      synchronized (this.textureCache){} // $VF: monitorenter 

      try {
         for (AlbumArtTexture albumArtTexture : this.textureCache.values()) {
            albumArtTexture.destroyAlbumArtTexture();
         }

         this.textureCache.clear();
         // $VF: monitorexit
      } finally {
         // $VF: monitorexit
      }
   }

   private static String resolveArtUrlFromFunction(Function function, SongInfo song) {
      return (String)function.apply(song);
   }

   private static String cachedArtUrlSupplier(String text) {
      return text;
   }

   private static String albumArtUrlSupplier(String text) {
      return text;
   }

   private static Thread schedulerThreadFactory(Runnable action) {
      Thread thread = new Thread(action, "lalahack-album-batch");
      thread.setDaemon(true);
      return thread;
   }

   private static Thread fetchExecutorThreadFactory(Runnable action) {
      Thread thread = new Thread(action, "lalahack-album-art");
      thread.setDaemon(true);
      return thread;
   }
}
