package lalahack.core.media;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import net.minecraft.util.Identifier;
import lalahack.mod.gui.media.LyricsParser;
import lalahack.mod.gui.media.Mp3StreamPlayer;
import lalahack.mod.gui.support.LyricLine;
import lalahack.util.domain.common.media.AudioStreamSupplier;
import lalahack.util.domain.common.media.SongInfo;
import lalahack.util.types.options.RepeatMode;
import lalahack.util.types.records.PlaybackState;

public final class MusicPlayerManager {
   private final MusicApiClient musicApiClient = new MusicApiClient();
   private final ExecutorService executorService = Executors.newSingleThreadExecutor(MusicPlayerManager::daemonThreadFactory);
   private volatile Mp3StreamPlayer mp3StreamPlayer;
   private volatile Future future;
   private volatile SongInfo songInfo;
   private volatile long timeValue;
   private volatile long playbackPositionMillis;
   private volatile boolean flagValue;
   private volatile float amount = 0.8F;
   private volatile List<LyricLine> listValue = List.of();
   private volatile PlaybackState playbackState = PlaybackState.IDLE;
   private volatile String label = "";
   private final AlbumArtCacheManager albumArtCacheManager = new AlbumArtCacheManager(this.musicApiClient);
   private volatile Identifier identifier;
   private volatile RepeatMode repeatMode = RepeatMode.QUEUE;
   private final List<SongInfo> queue = new CopyOnWriteArrayList<>();
   private volatile int countValue = -1;
   private final Set<Long> setValue = ConcurrentHashMap.newKeySet();
   private final AtomicLong atomicLong = new AtomicLong(0L);
   private volatile AudioStreamSupplier audioStreamSupplier;
   private volatile SongInfo currentSong;
   private volatile boolean audioStreamOpened;
   private volatile boolean trackFinished;
   private volatile LongSupplier longSupplier;
   private volatile long songDurationMillis;

   public MusicPlayerManager() {
      NeteaseLoginManager.getInstance().setConsumer(value -> this.applyLoginSessionCookies((Map)value));
      if (NeteaseLoginManager.getInstance().isScanSuccess()) {
         this.musicApiClient.setCookies(NeteaseLoginManager.getInstance().createHashMap());
         this.runAsync();
      }
   }

   public boolean isLiked(long time) {
      return this.setValue.contains(time);
   }

   public void runAsync() {
      CompletableFuture.runAsync(this::refreshLikedIdCache);
   }

   public void toggleLikeAsync(long time, boolean flag, Consumer consumer) {
      this.setLiked(time, flag);
      CompletableFuture.runAsync(() -> this.syncLikeToServer(time, flag, consumer));
   }

   private void setLiked(long time, boolean flag) {
      if (flag) {
         this.setValue.add(time);
      } else {
         this.setValue.remove(time);
      }
   }

   public MusicApiClient getMusicApiClient() {
      return this.musicApiClient;
   }

   public AlbumArtCacheManager getAlbumArtCacheManager() {
      return this.albumArtCacheManager;
   }

   public synchronized void stopPlayback() {
      this.stop(true);
   }

   private synchronized void stop(boolean flag) {
      this.audioStreamSupplier = null;
      this.currentSong = null;
      this.longSupplier = null;
      this.audioStreamOpened = false;
      this.trackFinished = false;
      this.atomicLong.incrementAndGet();
      if (this.future != null) {
         this.future.cancel(true);
         this.future = null;
      }

      if (this.mp3StreamPlayer != null) {
         this.mp3StreamPlayer.pause();
         this.mp3StreamPlayer.stopAndClose();
         this.mp3StreamPlayer = null;
      }

      this.songInfo = null;
      this.listValue = List.of();
      this.timeValue = 0L;
      this.playbackPositionMillis = 0L;
      this.flagValue = false;
      this.playbackState = PlaybackState.IDLE;
      this.label = "";
      this.identifier = null;
      if (flag) {
         this.queue.clear();
         this.countValue = -1;
      }
   }

   public boolean isFlagValue2() {
      return this.audioStreamOpened;
   }

   public boolean isFlagValue3() {
      return this.trackFinished;
   }

   public boolean isBuffered() {
      Mp3StreamPlayer mp3StreamPlayer2 = this.mp3StreamPlayer;
      return this.currentSong != null && mp3StreamPlayer2 != null && mp3StreamPlayer2.getTimeValue2() + 100L < this.songDurationMillis;
   }

   public synchronized void playTrack(SongInfo song, LongSupplier longSupplier2, AudioStreamSupplier audioStreamSupplier2) {
      this.stop(true);
      this.audioStreamSupplier = audioStreamSupplier2;
      this.currentSong = song;
      this.longSupplier = longSupplier2;
      this.audioStreamOpened = false;
      this.trackFinished = false;
      this.playSong(song, longSupplier2.getAsLong());
   }

   public synchronized void startSong(SongInfo song, boolean flag) {
      this.audioStreamSupplier = null;
      this.currentSong = null;
      this.longSupplier = null;
      this.audioStreamOpened = false;
      this.trackFinished = false;
      Objects.requireNonNull(song, "song");
      this.stop(true);
      this.queue.clear();
      this.countValue = -1;
      this.playSong(song, 0L);
   }

   private InputStream openStream() throws Exception {
      this.audioStreamOpened = true;
      return this.audioStreamSupplier.openStream();
   }

   public synchronized void pause() {
      if (this.songInfo != null && !this.flagValue) {
         this.flagValue = true;
         this.atomicLong.incrementAndGet();
         if (this.mp3StreamPlayer != null) {
            this.playbackPositionMillis = this.mp3StreamPlayer.getTimeValue2();
            this.mp3StreamPlayer.pause();
         } else {
            this.playbackPositionMillis = this.getPlaybackPosition();
         }

         this.playbackState = PlaybackState.IDLE;
      }
   }

   public synchronized void resume() {
      if (this.songInfo != null && this.flagValue) {
         this.flagValue = false;
         this.playSong(this.songInfo, this.playbackPositionMillis);
      }
   }

   public synchronized void seekTo(long time) {
      if (this.songInfo != null) {
         this.playbackPositionMillis = Math.max(0L, time);
         this.flagValue = false;
         this.playSong(this.songInfo, this.playbackPositionMillis);
      }
   }

   private void playSong(SongInfo song, long time) {
      if (this.future != null) {
         this.future.cancel(true);
         this.future = null;
      }

      if (this.mp3StreamPlayer != null) {
         this.mp3StreamPlayer.pause();
         this.mp3StreamPlayer.stopAndClose();
         this.mp3StreamPlayer = null;
      }

      this.songInfo = song;
      this.playbackPositionMillis = Math.max(0L, time);
      this.timeValue = System.currentTimeMillis();
      this.playbackState = PlaybackState.LOADING;
      this.label = "";
      this.identifier = this.albumArtCacheManager.getOrRequestAlbumArtForSong(song, this.musicApiClient::resolveSongFile);
      long time2 = this.atomicLong.incrementAndGet();
      long time3 = this.playbackPositionMillis;
      this.future = this.executorService.submit(() -> this.streamSongInBackground(time2, song, time3));
   }

   private void scheduleNextSongAsync() {
      this.executorService.submit(this::advanceToNextSong);
   }

   private void scheduleNextOnError() {
      this.executorService.submit(this::skipToNextOnError);
   }

   private synchronized void next() {
      if (!this.queue.isEmpty()) {
         int index = this.countValue + 1;
         if (index >= 0 && index < this.queue.size()) {
            this.countValue = index;
            SongInfo song = (SongInfo)this.queue.get(this.countValue);
            this.playbackPositionMillis = 0L;
            this.flagValue = false;
            System.out.println("[MusicPlayer] Skipping to next: " + song.getLabel2());
            this.playSong(song, 0L);
         } else if (!this.queue.isEmpty()) {
            this.countValue = 0;
            SongInfo song2 = (SongInfo)this.queue.get(this.countValue);
            this.playbackPositionMillis = 0L;
            this.flagValue = false;
            this.playSong(song2, 0L);
         }
      }
   }

   private boolean isRetryable(Throwable cause) {
      String text = cause.getMessage();
      return text == null
         ? false
         : text.contains("403")
            || text.contains("404")
            || text.contains("\u4ed8\u8d39")
            || text.contains("VIP")
            || text.contains("\u7248\u6743")
            || text.contains("blocked")
            || text.contains("denied")
            || text.contains("unavailable");
   }

   public synchronized void setPlaylistAndPlay(List list, int index) {
      this.stop(false);
      this.queue.clear();
      if (list != null) {
         this.queue.addAll(list);
      }

      this.countValue = Math.max(0, Math.min(index, this.queue.size() - 1));
      if (this.countValue >= 0 && this.countValue < this.queue.size()) {
         SongInfo song = (SongInfo)this.queue.get(this.countValue);
         this.flagValue = false;
         this.playSong(song, 0L);
      }
   }

   public synchronized void appendPlaylist(List list) {
      if (list != null && !list.isEmpty()) {
         this.queue.addAll(list);
      }
   }

   public int getCurrentIndex() {
      int index = this.countValue;
      return index < 0 ? 0 : Math.max(0, this.queue.size() - 1 - index);
   }

   private synchronized void onTrackFinished() {
      if (this.repeatMode == RepeatMode.LOOP_ONE && this.songInfo != null) {
         if (this.label == null || !this.label.contains("403") && !this.label.contains("404")) {
            this.flagValue = false;
            this.playbackPositionMillis = 0L;
            this.playSong(this.songInfo, 0L);
         } else {
            this.next();
         }
      } else if (!this.queue.isEmpty()) {
         int index = this.countValue + 1;
         if (index >= 0 && index < this.queue.size()) {
            this.countValue = index;
            SongInfo song = (SongInfo)this.queue.get(this.countValue);
            this.playbackPositionMillis = 0L;
            this.flagValue = false;
            this.playSong(song, 0L);
         }
      }
   }

   public synchronized void setVolume(float value) {
      this.amount = Math.max(0.0F, Math.min(1.0F, value));
      if (this.mp3StreamPlayer != null) {
         this.mp3StreamPlayer.setVolume(this.amount);
      }
   }

   public float getAmount() {
      return this.amount;
   }

   public PlaybackState getPlaybackState() {
      return this.playbackState;
   }

   public String getLabel() {
      return this.label;
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public Identifier getAlbumArt() {
      SongInfo song = this.songInfo;
      if (song != null) {
         Identifier id = this.albumArtCacheManager.getOrRequestAlbumArtForSong(song, this.musicApiClient::resolveSongFile);
         if (id != null) {
            this.identifier = id;
         }
      }

      return this.identifier;
   }

   public Identifier resolveAlbumArt(SongInfo song) {
      if (song == null) {
         return null;
      } else {
         Identifier id = this.albumArtCacheManager.getOrRequestAlbumArtForSong(song, this.musicApiClient::resolveSongFile);
         if (song == this.songInfo && id != null) {
            this.identifier = id;
         }

         return id;
      }
   }

   public String getAlbumArtPath() {
      return this.albumArtCacheManager.buildDebugSummary();
   }

   public void setRepeatMode(RepeatMode repeatMode2) {
      if (repeatMode2 != null) {
         this.repeatMode = repeatMode2;
      }
   }

   public RepeatMode getRepeatMode() {
      return this.repeatMode;
   }

   public synchronized boolean hasNext() {
      if (this.queue.isEmpty()) {
         return false;
      } else {
         int index = this.countValue + 1;
         if (index >= 0 && index < this.queue.size()) {
            this.countValue = index;
            this.flagValue = false;
            this.playbackPositionMillis = 0L;
            this.playSong((SongInfo)this.queue.get(this.countValue), 0L);
            return true;
         } else {
            return false;
         }
      }
   }

   public synchronized boolean hasPrevious() {
      if (this.queue.isEmpty()) {
         return false;
      } else {
         int index = this.countValue - 1;
         if (index >= 0 && index < this.queue.size()) {
            this.countValue = index;
            this.flagValue = false;
            this.playbackPositionMillis = 0L;
            this.playSong((SongInfo)this.queue.get(this.countValue), 0L);
            return true;
         } else {
            return false;
         }
      }
   }

   public SongInfo getSongInfo() {
      return this.songInfo;
   }

   public long getPlaybackPosition() {
      if (this.flagValue) {
         return Math.max(0L, this.playbackPositionMillis);
      } else {
         return this.mp3StreamPlayer != null ? Math.max(0L, this.mp3StreamPlayer.getTimeValue2()) : Math.max(0L, this.playbackPositionMillis);
      }
   }

   public List getListValue() {
      return this.listValue;
   }

   public String getLyricLineAt(long time) {
      List list = this.listValue;
      int index = LyricsParser.findLineIndex(list, time);
      return index >= 0 && index < list.size() ? ((LyricLine)list.get(index)).getLabel() : "";
   }

   public String getCurrentLyric(long time) {
      List list = this.listValue;
      int index = LyricsParser.findLineIndex(list, time);
      int index2 = index + 1;
      return index2 >= 0 && index2 < list.size() ? ((LyricLine)list.get(index2)).getLabel() : "";
   }

   public void clearAll() {
      this.stop(true);
      this.albumArtCacheManager.clearAll();
   }

   private static InputStream openUrlStream(URI uri) throws IOException {
      URL url = uri.toURL();
      int count = 0;

      while (count < 5) {
         HttpURLConnection httpURLConnection = (HttpURLConnection)url.openConnection();
         httpURLConnection.setInstanceFollowRedirects(false);
         httpURLConnection.setConnectTimeout(10000);
         httpURLConnection.setReadTimeout(20000);
         httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0");
         httpURLConnection.setRequestProperty("Referer", "https://music.163.com/");
         int index = httpURLConnection.getResponseCode();
         if (index >= 300 && index < 400) {
            String text = httpURLConnection.getHeaderField("Location");
            if (text != null && !text.isBlank()) {
               try {
                  url = url.toURI().resolve(text).toURL();
               } catch (Exception cause) {
                  url = URI.create(text).toURL();
               }

               count++;
               continue;
            }

            throw new IOException("redirect without Location");
         }

         if (index != 200) {
            throw new IOException("http " + index);
         }

         return httpURLConnection.getInputStream();
      }

      throw new IOException("too many redirects");
   }

   private static boolean isMp3Stream(BufferedInputStream stream) throws IOException {
      stream.mark(64);
      byte[] data = new byte[16];
      int index = stream.read(data);
      stream.reset();
      if (index < 4) {
         return false;
      } else if (data[0] == 73 && data[1] == 68 && data[2] == 51) {
         return true;
      } else {
         int index2 = data[0] & 255;
         int index3 = data[1] & 255;
         return index2 == 255 && (index3 & 224) == 224;
      }
   }

   private void skipToNextOnError() {
      synchronized (this) {
         this.next();
      }
   }

   private void advanceToNextSong() {
      synchronized (this) {
         this.onTrackFinished();
      }
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void streamSongInBackground(long time, SongInfo song, long time2) {
      Mp3StreamPlayer mp3StreamPlayer2 = null;
      boolean flag = false /* VF: Semaphore variable */;

      label519: {
         label520: {
            label521: {
               label522: {
                  label523: {
                     label524: {
                        label525: {
                           try {
                              flag = true;
                              if (this.atomicLong.get() != time) {
                                 flag = false;
                                 break label520;
                              }

                              URI uri;
                              try {
                                 uri = this.audioStreamSupplier != null && song.equals(this.currentSong) ? null : this.musicApiClient.fetchSongUri(song);
                              } catch (Throwable cause) {
                                 this.playbackState = PlaybackState.ERROR;
                                 this.label = "Failed to resolve audio url: " + cause.getMessage();
                                 this.scheduleNextOnError();
                                 flag = false;
                                 break label519;
                              }

                              try (InputStream stream = uri == null ? this.openStream() : openUrlStream(uri)) {
                                 label549: {
                                    if (this.atomicLong.get() != time) {
                                       break label521;
                                    }

                                    try {
                                       String text = this.musicApiClient.fetchSongUrl(song);
                                       if (this.atomicLong.get() == time) {
                                          this.listValue = LyricsParser.parseLyrics(text);
                                       }
                                    } catch (Throwable caught) {
                                       if (this.atomicLong.get() == time) {
                                          this.listValue = List.of();
                                       }
                                    }

                                    BufferedInputStream stream2 = new BufferedInputStream(stream);
                                    if (!isMp3Stream(stream2)) {
                                       if (this.atomicLong.get() == time) {
                                          this.playbackState = PlaybackState.ERROR;
                                          this.label = "Stream is not MP3 (possibly VIP/blocked).";
                                          this.scheduleNextOnError();
                                       }
                                       break label522;
                                    }

                                    if (this.atomicLong.get() != time) {
                                       break label523;
                                    }

                                    this.playbackState = PlaybackState.PLAYING;
                                    long time3 = this.longSupplier != null && song.equals(this.currentSong) ? Math.max(0L, this.longSupplier.getAsLong()) : time2;
                                    this.songDurationMillis = time3;
                                    mp3StreamPlayer2 = new Mp3StreamPlayer(stream2, time3);
                                    synchronized (this) {
                                       if (this.atomicLong.get() != time) {
                                          mp3StreamPlayer2.stopAndClose();
                                          break label549;
                                       }

                                       this.mp3StreamPlayer = mp3StreamPlayer2;
                                    }

                                    mp3StreamPlayer2.setVolume(this.amount);
                                    mp3StreamPlayer2.playStream();
                                    if (this.atomicLong.get() != time) {
                                       break label525;
                                    }

                                    synchronized (this) {
                                       this.playbackPositionMillis = mp3StreamPlayer2.getTimeValue2();
                                       if (song.equals(this.currentSong)) {
                                          this.trackFinished = true;
                                       }

                                       this.playbackState = PlaybackState.IDLE;
                                    }

                                    this.scheduleNextSongAsync();
                                    break label525;
                                 }
                              }
                           } catch (Throwable caught2) {
                              Throwable cause4 = caught2;
                              if (this.atomicLong.get() == time) {
                                 synchronized (this) {
                                    this.playbackState = PlaybackState.ERROR;
                                    this.label = cause4.getClass().getSimpleName() + (cause4.getMessage() == null ? "" : ": " + cause4.getMessage());
                                 }

                                 if (!this.isRetryable(caught2) && !this.label.contains("403") && !this.label.contains("404")) {
                                    this.scheduleNextSongAsync();
                                    flag = false;
                                 } else {
                                    System.out.println("[MusicPlayer] VIP/Error song skipped: " + song.getLabel2() + " - " + this.label);
                                    this.scheduleNextOnError();
                                    flag = false;
                                 }
                              } else {
                                 flag = false;
                              }
                              break label524;
                           } finally {
                              if (flag) {
                                 synchronized (this) {
                                    if (this.mp3StreamPlayer == mp3StreamPlayer2 && mp3StreamPlayer2 != null) {
                                       mp3StreamPlayer2.pause();
                                       mp3StreamPlayer2.stopAndClose();
                                       this.mp3StreamPlayer = null;
                                    }

                                    this.future = null;
                                 }
                              }
                           }

                           synchronized (this) {
                              if (this.mp3StreamPlayer == mp3StreamPlayer2 && mp3StreamPlayer2 != null) {
                                 mp3StreamPlayer2.pause();
                                 mp3StreamPlayer2.stopAndClose();
                                 this.mp3StreamPlayer = null;
                              }

                              this.future = null;
                              return;
                           }
                        }

                        synchronized (this) {
                           if (this.mp3StreamPlayer == mp3StreamPlayer2 && mp3StreamPlayer2 != null) {
                              mp3StreamPlayer2.pause();
                              mp3StreamPlayer2.stopAndClose();
                              this.mp3StreamPlayer = null;
                           }

                           this.future = null;
                           return;
                        }
                     }

                     synchronized (this) {
                        if (this.mp3StreamPlayer == mp3StreamPlayer2 && mp3StreamPlayer2 != null) {
                           mp3StreamPlayer2.pause();
                           mp3StreamPlayer2.stopAndClose();
                           this.mp3StreamPlayer = null;
                        }

                        this.future = null;
                        return;
                     }
                  }

                  synchronized (this) {
                     if (this.mp3StreamPlayer == mp3StreamPlayer2) {
                     }

                     this.future = null;
                     return;
                  }
               }

               synchronized (this) {
                  if (this.mp3StreamPlayer == mp3StreamPlayer2) {
                  }

                  this.future = null;
                  return;
               }
            }

            synchronized (this) {
               if (this.mp3StreamPlayer == mp3StreamPlayer2) {
               }

               this.future = null;
               return;
            }
         }

         synchronized (this) {
            if (this.mp3StreamPlayer == mp3StreamPlayer2) {
            }

            this.future = null;
            return;
         }
      }

      synchronized (this) {
         if (this.mp3StreamPlayer == mp3StreamPlayer2) {
         }

         this.future = null;
      }
   }

   private void syncLikeToServer(long time, boolean flag, Consumer consumer) {
      boolean flag2 = this.musicApiClient.likeSong(time, flag);
      if (!flag2) {
         this.setLiked(time, !flag);
      }

      if (consumer != null) {
         consumer.accept(flag2);
      }
   }

   private void refreshLikedIdCache() {
      try {
         Set set = this.musicApiClient.fetchLikedSongIds();
         this.setValue.clear();
         this.setValue.addAll(set);
      } catch (Throwable cause) {
         System.err.println("[MusicPlayer] liked ids failed: " + cause.getMessage());
      }
   }

   private void applyLoginSessionCookies(Map map) {
      if (map != null) {
         this.musicApiClient.setCookies(map);
         this.runAsync();
      } else {
         this.musicApiClient.clearSession();
         this.setValue.clear();
      }
   }

   private static Thread daemonThreadFactory(Runnable action) {
      Thread thread = new Thread(action, "OyVey-MusicPlayer");
      thread.setDaemon(true);
      return thread;
   }
}
