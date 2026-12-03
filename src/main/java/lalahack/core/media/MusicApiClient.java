package lalahack.core.media;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import lalahack.util.domain.common.media.MusicArtistEntry;
import lalahack.util.domain.common.media.SongInfo;
import lalahack.util.misc.media.MusicUserProfile;

public final class MusicApiClient {
   private static final Gson constantValue = new Gson();
   private final HttpClient httpClient = HttpClient.newBuilder().followRedirects(Redirect.NORMAL).connectTimeout(Duration.ofSeconds(10L)).build();
   private volatile Map<String, String> mapValue = new ConcurrentHashMap<>();
   private final Map<String, String> coverUrlCache = new ConcurrentHashMap<>();
   private volatile String label = "netease";
   private volatile int countValue = 320;
   private volatile long timeValue = -1L;

   public void setCookie(String text) {
      if (text != null && !text.isBlank()) {
         String text2 = text.trim().toLowerCase();

         this.label = switch (text2) {
            case "netease", "kuwo", "joox" -> text2;
            default -> "netease";
         };
      } else {
         this.label = "netease";
      }
   }

   public String getLabel() {
      return this.label;
   }

   public void setBitrate(int index) {
      this.countValue = switch (index) {
         case 128, 192, 320, 740, 999 -> index;
         default -> 320;
      };
   }

   public int getCountValue() {
      return this.countValue;
   }

   public void setCookies(Map map) {
      ConcurrentHashMap map2 = new ConcurrentHashMap();
      if (map != null) {
         map2.putAll(map);
      }

      this.mapValue = map2;
      this.timeValue = -1L;
   }

   public void clearSession() {
      this.mapValue = new ConcurrentHashMap();
      this.timeValue = -1L;
   }

   public boolean hasLoginCookie() {
      return this.mapValue.containsKey("MUSIC_U") || this.mapValue.containsKey("__csrf");
   }

   private String buildCookieHeader() {
      if (this.mapValue.isEmpty()) {
         return "";
      } else {
         StringBuilder stringBuilder = new StringBuilder();

         for (Entry<String, String> entry : this.mapValue.entrySet()) {
            if (stringBuilder.length() > 0) {
               stringBuilder.append("; ");
            }

            stringBuilder.append((String)entry.getKey()).append("=").append((String)entry.getValue());
         }

         return stringBuilder.toString();
      }
   }

   public List searchSongs(String text, int index, int index2) throws IOException, InterruptedException {
      String text2 = URLEncoder.encode(text, StandardCharsets.UTF_8);
      int index3 = Math.max(1, Math.min(index, 30));
      int index4 = Math.max(0, index2);
      URI uri = URI.create("https://music.163.com/api/search/get?type=1002&s=" + text2 + "&limit=" + index3 + "&offset=" + index4);
      HttpRequest httpRequest = this.buildRequest(uri).GET().build();
      java.net.http.HttpResponse httpResponse = this.httpClient.send(httpRequest, BodyHandlers.ofString(StandardCharsets.UTF_8));
      if (httpResponse.statusCode() != 200) {
         throw new IOException("user search http " + httpResponse.statusCode());
      } else {
         JsonObject json = (JsonObject)constantValue.fromJson((String)httpResponse.body(), JsonObject.class);
         JsonObject json2 = json == null ? null : json.getAsJsonObject("result");
         JsonArray array = json2 == null ? null : json2.getAsJsonArray("userprofiles");
         ArrayList list = new ArrayList();
         if (array == null) {
            return list;
         } else {
            for (JsonElement element : array) {
               if (element.isJsonObject()) {
                  JsonObject json3 = element.getAsJsonObject();
                  long time = json3.has("userId") ? json3.get("userId").getAsLong() : -1L;
                  String text3 = json3.has("nickname") ? json3.get("nickname").getAsString() : "Unknown";
                  String text4 = json3.has("avatarUrl") ? json3.get("avatarUrl").getAsString() : null;
                  String text5 = json3.has("signature") ? json3.get("signature").getAsString() : "";
                  if (time > 0L) {
                     list.add(new MusicUserProfile(time, text3, text4, text5));
                  }
               }
            }

            return list;
         }
      }
   }

   public List fetchPlaylistTracks(long time, int index) throws IOException, InterruptedException {
      long time2 = this.fetchUserId(time);
      return (List)(time2 <= 0L ? new ArrayList() : this.fetchAlbumTracks(time2, index));
   }

   public List fetchAlbumTracks(long time, int index) throws IOException, InterruptedException {
      List list = this.fetchPlaylistPage(time, Math.min(index, 1000));
      return (List)(list.isEmpty() ? new ArrayList() : this.fetchSongDetails(list));
   }

   private long fetchUserId(long time) throws IOException, InterruptedException {
      URI uri = URI.create("https://music.163.com/api/user/playlist?uid=" + time + "&limit=1&offset=0");
      java.net.http.HttpResponse httpResponse = this.httpClient.send(this.buildRequest(uri).GET().build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
      if (httpResponse.statusCode() != 200) {
         throw new IOException("user playlist http " + httpResponse.statusCode());
      } else {
         JsonArray array = getJsonArray((JsonObject)constantValue.fromJson((String)httpResponse.body(), JsonObject.class), "playlist");
         if (array != null && !array.isEmpty() && array.get(0).isJsonObject()) {
            JsonObject json = array.get(0).getAsJsonObject();
            return json.has("id") && !json.get("id").isJsonNull() ? json.get("id").getAsLong() : -1L;
         } else {
            return -1L;
         }
      }
   }

   private List fetchPlaylistPage(long time, int index) throws IOException, InterruptedException {
      if (time <= 0L) {
         return new ArrayList();
      } else {
         int index2 = Math.max(1, Math.min(index, 10000));
         URI uri = URI.create("https://music.163.com/api/v3/playlist/detail?id=" + time + "&n=" + index2);
         java.net.http.HttpResponse httpResponse = this.httpClient.send(this.buildRequest(uri).GET().build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
         if (httpResponse.statusCode() != 200) {
            throw new IOException("playlist detail http " + httpResponse.statusCode());
         } else {
            JsonArray array = getJsonArray(getJsonObject((JsonObject)constantValue.fromJson((String)httpResponse.body(), JsonObject.class), "playlist"), "trackIds");
            ArrayList list = new ArrayList();
            if (array == null) {
               return list;
            } else {
               int size = Math.min(array.size(), index2);

               for (int i = 0; i < size; i++) {
                  if (array.get(i).isJsonObject()) {
                     JsonObject json = array.get(i).getAsJsonObject();
                     if (json.has("id") && !json.get("id").isJsonNull()) {
                        list.add(json.get("id").getAsLong());
                     }
                  }
               }

               return list;
            }
         }
      }
   }

   public long fetchMyUserId() throws IOException, InterruptedException {
      long time = this.timeValue;
      if (time > 0L) {
         return time;
      } else {
         URI uri = URI.create("https://music.163.com/api/nuser/account/get");
         java.net.http.HttpResponse httpResponse = this.httpClient.send(this.buildRequest(uri).GET().build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
         if (httpResponse.statusCode() != 200) {
            throw new IOException("account http " + httpResponse.statusCode());
         } else {
            JsonObject json = getJsonObject((JsonObject)constantValue.fromJson((String)httpResponse.body(), JsonObject.class), "profile");
            if (json != null && json.has("userId") && !json.get("userId").isJsonNull()) {
               this.timeValue = json.get("userId").getAsLong();
               return this.timeValue;
            } else {
               return -1L;
            }
         }
      }
   }

   public Set fetchLikedSongIds() throws IOException, InterruptedException {
      long time = this.fetchMyUserId();
      if (time <= 0L) {
         return Set.of();
      } else {
         URI uri = URI.create("https://music.163.com/api/song/like/get?uid=" + time);
         java.net.http.HttpResponse httpResponse = this.httpClient.send(this.buildRequest(uri).GET().build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
         if (httpResponse.statusCode() != 200) {
            throw new IOException("likelist http " + httpResponse.statusCode());
         } else {
            JsonArray array = getJsonArray((JsonObject)constantValue.fromJson((String)httpResponse.body(), JsonObject.class), "ids");
            HashSet set = new HashSet();
            if (array != null) {
               for (JsonElement element : array) {
                  if (element != null && !element.isJsonNull()) {
                     try {
                        set.add(element.getAsLong());
                     } catch (Throwable cause) {
                     }
                  }
               }
            }

            if (set.isEmpty()) {
               set.addAll(this.fetchPlaylistPage(this.fetchUserId(time), 10000));
            }

            return set;
         }
      }
   }

   public boolean likeSong(long time, boolean flag) {

      try {
         URI uri = URI.create("https://music.163.com/api/radio/like?alg=itembased&trackId=" + time + "&like=" + flag + "&time=3");
         java.net.http.HttpResponse httpResponse = this.httpClient.send(this.buildAuthedRequest(uri).GET().build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
         if (httpResponse.statusCode() != 200) {
            return false;
         } else {
            JsonObject json = (JsonObject)constantValue.fromJson((String)httpResponse.body(), JsonObject.class);
            return json != null && json.has("code") && json.get("code").getAsInt() == 200;
         }
      } catch (Throwable cause) {
         System.err.println("[MusicPlayer] like failed: " + cause.getMessage());
         return false;
      }
   }

   public List fetchSongDetails(List list) throws IOException, InterruptedException {
      if (list != null && !list.isEmpty()) {
         URI uri = URI.create("https://music.163.com/api/song/detail?ids=" + URLEncoder.encode(toJsonArrayString(list), StandardCharsets.UTF_8));
         HttpRequest httpRequest = this.buildRequest(uri).GET().build();
         java.net.http.HttpResponse httpResponse = this.httpClient.send(httpRequest, BodyHandlers.ofString(StandardCharsets.UTF_8));
         if (httpResponse.statusCode() != 200) {
            throw new IOException("song detail http " + httpResponse.statusCode());
         } else {
            JsonObject json = (JsonObject)constantValue.fromJson((String)httpResponse.body(), JsonObject.class);
            JsonArray array = json == null ? null : json.getAsJsonArray("songs");
            return this.parseSongList(array);
         }
      } else {
         return new ArrayList();
      }
   }

   private List parseSongList(JsonArray list) {
      ArrayList list2 = new ArrayList();
      if (list == null) {
         return list2;
      } else {
         for (JsonElement element : list) {
            if (element.isJsonObject()) {
               JsonObject json = element.getAsJsonObject();
               long time = json.has("id") ? json.get("id").getAsLong() : -1L;
               String text = json.has("name") ? json.get("name").getAsString() : "Unknown";
               long time2 = -1L;
               if (json.has("duration")) {
                  time2 = json.get("duration").getAsLong();
               } else if (json.has("dt")) {
                  time2 = json.get("dt").getAsLong();
               }

               StringBuilder stringBuilder = new StringBuilder();
               JsonArray array = json.has("artists") ? json.getAsJsonArray("artists") : (json.has("ar") ? json.getAsJsonArray("ar") : null);
               if (array != null) {
                  for (JsonElement element2 : array) {
                     if (element2.isJsonObject()) {
                        String text2 = element2.getAsJsonObject().has("name") ? element2.getAsJsonObject().get("name").getAsString() : "";
                        if (!text2.isBlank()) {
                           if (!stringBuilder.isEmpty()) {
                              stringBuilder.append(" / ");
                           }

                           stringBuilder.append(text2);
                        }
                     }
                  }
               }

               String text3 = null;
               JsonObject json2 = json.has("album") && json.get("album").isJsonObject()
                  ? json.getAsJsonObject("album")
                  : (json.has("al") && json.get("al").isJsonObject() ? json.getAsJsonObject("al") : null);
               if (json2 != null && json2.has("picUrl") && !json2.get("picUrl").isJsonNull()) {
                  text3 = json2.get("picUrl").getAsString();
               }

               String text4 = firstString(json2, new String[]{"picId", "picId_str", "pic_str", "pic"});
               if (time > 0L) {
                  list2.add(new SongInfo(time, text, stringBuilder.toString(), text3, time2, "netease", text4, String.valueOf(time)));
               }
            }
         }

         return list2;
      }
   }

   public List searchSongsV1(String text, int index, int index2) throws IOException, InterruptedException {
      String text2 = URLEncoder.encode(text, StandardCharsets.UTF_8);
      int index3 = Math.max(1, Math.min(index, 50));
      int index4 = Math.max(0, index2);
      int index5 = Math.max(1, index4 / index3 + 1);
      String text3 = URLEncoder.encode(this.label, StandardCharsets.UTF_8);
      URI uri = URI.create("https://music-api.gdstudio.xyz/api.php?types=search&source=" + text3 + "&name=" + text2 + "&count=" + index3 + "&pages=" + index5);

      try {
         java.net.http.HttpResponse httpResponse = this.httpClient.send(this.buildHttpRequest(uri).GET().build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
         if (httpResponse.statusCode() == 200) {
            List list = this.parseSongs((String)httpResponse.body());
            if (!list.isEmpty()) {
               return list;
            }
         } else {
            System.err.println("[MusicPlayer] GD search http " + httpResponse.statusCode() + ", fallback to netease api");
         }
      } catch (Throwable cause) {
         System.err.println("[MusicPlayer] GD search failed, fallback to netease api: " + cause.getMessage());
      }

      URI uri2 = URI.create("https://music.163.com/api/search/get?type=1&s=" + text2 + "&limit=" + index3 + "&offset=" + index4);
      HttpRequest httpRequest = this.buildRequest(uri2).GET().build();
      java.net.http.HttpResponse httpResponse2 = this.httpClient.send(httpRequest, BodyHandlers.ofString(StandardCharsets.UTF_8));
      if (httpResponse2.statusCode() != 200) {
         throw new IOException("search http " + httpResponse2.statusCode());
      } else {
         JsonObject json = (JsonObject)constantValue.fromJson((String)httpResponse2.body(), JsonObject.class);
         JsonObject json2 = json == null ? null : json.getAsJsonObject("result");
         JsonArray array = json2 == null ? null : json2.getAsJsonArray("songs");
         if (array != null && !array.isEmpty()) {
            ArrayList list2 = new ArrayList();

            for (JsonElement element : array) {
               if (element.isJsonObject()) {
                  JsonObject json3 = element.getAsJsonObject();
                  if (json3.has("id")) {
                     list2.add(json3.get("id").getAsLong());
                  }
               }
            }

            return this.fetchSongDetails(list2);
         } else {
            return new ArrayList();
         }
      }
   }

   private List parseSongs(String list) {
      ArrayList list2 = new ArrayList();
      JsonArray array = parseJsonArray(list);
      if (array == null) {
         return list2;
      } else {
         for (JsonElement element : array) {
            if (element.isJsonObject()) {
               JsonObject json = element.getAsJsonObject();
               String text = getJsonStringSafe(json, "id");
               if (!text.isBlank()) {
                  long time = parseLongSafe(text);
                  if (time <= 0L) {
                     time = hashString(normalizeOr(getJsonStringSafe(json, "source"), text));
                  }

                  String text2 = getJsonStringSafe(json, "name");
                  if (text2.isBlank()) {
                     text2 = "Unknown";
                  }

                  String text3 = joinStrings(json.has("artist") && json.get("artist").isJsonArray() ? json.getAsJsonArray("artist") : null);
                  String text4 = getJsonStringSafe(json, "source");
                  if (text4.isBlank()) {
                     text4 = this.label;
                  }

                  String text5 = getJsonStringSafe(json, "pic_id");
                  String text6 = getJsonStringSafe(json, "lyric_id");
                  if (text6.isBlank()) {
                     text6 = text;
                  }

                  list2.add(new SongInfo(time, text, text2, text3, null, 0L, text4, text5, text6));
               }
            }
         }

         return list2;
      }
   }

   private static JsonArray parseJsonArray(String text) {

      JsonElement element;
      try {
         element = JsonParser.parseString(text);
      } catch (Throwable cause) {
         return null;
      }

      if (element == null || element.isJsonNull()) {
         return null;
      } else if (element.isJsonArray()) {
         return element.getAsJsonArray();
      } else {
         if (element.isJsonObject()) {
            JsonElement element2 = element.getAsJsonObject().get("value");
            if (element2 != null && element2.isJsonArray()) {
               return element2.getAsJsonArray();
            }
         }

         return null;
      }
   }

   public List searchSongsDetailed(String text, int index, int index2) throws IOException, InterruptedException {
      String text2 = URLEncoder.encode(text, StandardCharsets.UTF_8);
      int index3 = Math.max(1, Math.min(index, 50));
      int index4 = Math.max(0, index2);
      URI uri = URI.create("https://music.163.com/api/search/get?type=100&s=" + text2 + "&limit=" + index3 + "&offset=" + index4);
      java.net.http.HttpResponse httpResponse = this.httpClient.send(this.buildRequest(uri).GET().build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
      if (httpResponse.statusCode() != 200) {
         throw new IOException("artist search http " + httpResponse.statusCode());
      } else {
         JsonObject json = (JsonObject)constantValue.fromJson((String)httpResponse.body(), JsonObject.class);
         JsonObject json2 = json == null ? null : json.getAsJsonObject("result");
         JsonArray array = json2 == null ? null : json2.getAsJsonArray("artists");
         ArrayList list = new ArrayList();
         if (array == null) {
            return list;
         } else {
            for (JsonElement element : array) {
               if (element.isJsonObject()) {
                  JsonObject json3 = element.getAsJsonObject();
                  long time = json3.has("id") ? json3.get("id").getAsLong() : -1L;
                  String text3 = json3.has("name") ? json3.get("name").getAsString() : "Unknown";
                  String text4 = json3.has("picUrl") && !json3.get("picUrl").isJsonNull() ? json3.get("picUrl").getAsString() : null;
                  if (time > 0L) {
                     list.add(new MusicArtistEntry(time, text3, text4));
                  }
               }
            }

            return list;
         }
      }
   }

   public List fetchArtistSongs(long time, int index) throws IOException, InterruptedException {
      int index2 = Math.max(1, Math.min(index, 100));
      URI uri = URI.create("https://music.163.com/api/artist/top/song?id=" + time + "&limit=" + index2);
      java.net.http.HttpResponse httpResponse = this.httpClient.send(this.buildRequest(uri).GET().build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
      if (httpResponse.statusCode() != 200) {
         throw new IOException("artist songs http " + httpResponse.statusCode());
      } else {
         JsonObject json = (JsonObject)constantValue.fromJson((String)httpResponse.body(), JsonObject.class);
         JsonArray array = json == null ? null : json.getAsJsonArray("songs");
         return this.parseSongList(array);
      }
   }

   public List fetchDailyRecommend() throws IOException, InterruptedException {
      URI uri = URI.create("https://music.163.com/api/v3/discovery/recommend/songs");
      java.net.http.HttpResponse httpResponse = this.httpClient.send(this.buildRequest(uri).GET().build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
      if (httpResponse.statusCode() != 200) {
         throw new IOException("daily songs http " + httpResponse.statusCode());
      } else {
         JsonObject json = (JsonObject)constantValue.fromJson((String)httpResponse.body(), JsonObject.class);
         JsonObject json2 = getJsonObject(json, "data");
         return this.parseSongList(getJsonArray(json2, "dailySongs"));
      }
   }

   public List fetchRadioSongs() throws IOException, InterruptedException {
      URI uri = URI.create("https://music.163.com/api/v1/radio/get");
      java.net.http.HttpResponse httpResponse = this.httpClient.send(this.buildRequest(uri).GET().build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
      if (httpResponse.statusCode() != 200) {
         throw new IOException("personal fm http " + httpResponse.statusCode());
      } else {
         JsonObject json = (JsonObject)constantValue.fromJson((String)httpResponse.body(), JsonObject.class);
         return this.parseSongList(getJsonArray(json, "data"));
      }
   }

   public List fetchToplistSongs(long time, int index) throws IOException, InterruptedException {
      int index2 = Math.max(1, Math.min(index, 100));
      URI uri = URI.create("https://music.163.com/api/dj/program/byradio?radioId=" + time + "&limit=" + index2);
      java.net.http.HttpResponse httpResponse = this.httpClient.send(this.buildRequest(uri).GET().build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
      if (httpResponse.statusCode() != 200) {
         throw new IOException("dj programs http " + httpResponse.statusCode());
      } else {
         JsonObject json = (JsonObject)constantValue.fromJson((String)httpResponse.body(), JsonObject.class);
         JsonArray array = getJsonArray(json, "programs");
         JsonArray array2 = new JsonArray();
         if (array != null) {
            for (JsonElement element : array) {
               if (element.isJsonObject()) {
                  JsonObject json2 = getJsonObject(element.getAsJsonObject(), "mainSong");
                  if (json2 != null) {
                     array2.add(json2);
                  }
               }
            }
         }

         return this.parseSongList(array2);
      }
   }

   public List fetchNewSongs(int index) throws IOException, InterruptedException {
      int index2 = Math.max(1, Math.min(index, 200));
      URI uri = URI.create("https://music.163.com/api/djradio/get/subed?limit=10");
      java.net.http.HttpResponse httpResponse = this.httpClient.send(this.buildRequest(uri).GET().build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
      if (httpResponse.statusCode() != 200) {
         throw new IOException("subscribed dj http " + httpResponse.statusCode());
      } else {
         JsonObject json = (JsonObject)constantValue.fromJson((String)httpResponse.body(), JsonObject.class);
         JsonArray array = getJsonArray(json, "djRadios");
         ArrayList list = new ArrayList();
         if (array != null && !array.isEmpty()) {
            int size = Math.max(1, (index2 + array.size() - 1) / array.size());

            for (JsonElement element : array) {
               if (list.size() >= index2) {
                  break;
               }

               if (element.isJsonObject()) {
                  JsonObject json2 = element.getAsJsonObject();
                  if (json2.has("id") && !json2.get("id").isJsonNull()) {
                     list.addAll(this.fetchToplistSongs(json2.get("id").getAsLong(), Math.min(size, index2 - list.size())));
                  }
               }
            }

            return list;
         } else {
            return list;
         }
      }
   }

   public String fetchSongUrlById(long time) throws IOException, InterruptedException {
      return this.fetchSongUrl(new SongInfo(time, "", "", null, 0L));
   }

   public String fetchSongUrl(SongInfo song) throws IOException, InterruptedException {
      long time = song == null ? -1L : song.getTimeValue();
      String text = this.normalizeKey(song == null ? "" : song.getLabel5());
      String text2 = song == null ? "" : song.getLabel7();
      if (text2 == null || text2.isBlank()) {
         text2 = song == null ? "" : song.getLabel();
      }

      if (text2 == null || text2.isBlank()) {
         text2 = String.valueOf(time);
      }

      try {
         URI uri = URI.create(
            "https://music-api.gdstudio.xyz/api.php?types=lyric&source="
               + URLEncoder.encode(text, StandardCharsets.UTF_8)
               + "&id="
               + URLEncoder.encode(text2, StandardCharsets.UTF_8)
         );
         java.net.http.HttpResponse httpResponse = this.httpClient.send(this.buildHttpRequest(uri).GET().build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
         if (httpResponse.statusCode() == 200) {
            JsonObject json = (JsonObject)constantValue.fromJson((String)httpResponse.body(), JsonObject.class);
            String text3 = json == null ? "" : getJsonStringSafe(json, "lyric");
            String text4 = json == null ? "" : getJsonStringSafe(json, "tlyric");
            if (!text3.isBlank()) {
               if (!text4.isBlank()) {
                  return text3 + "\n" + text4;
               }

               return text3;
            }
         }
      } catch (Throwable cause) {
         System.err.println("[MusicPlayer] GD lyric failed, fallback to netease api: " + cause.getMessage());
      }

      URI uri2 = URI.create("https://music.163.com/api/song/lyric?id=" + time + "&lv=1&kv=1&tv=-1");
      HttpRequest httpRequest = this.buildRequest(uri2).GET().build();
      java.net.http.HttpResponse httpResponse2 = this.httpClient.send(httpRequest, BodyHandlers.ofString(StandardCharsets.UTF_8));
      if (httpResponse2.statusCode() != 200) {
         throw new IOException("lyric http " + httpResponse2.statusCode());
      } else {
         JsonObject json2 = (JsonObject)constantValue.fromJson((String)httpResponse2.body(), JsonObject.class);
         if (json2 == null) {
            return "";
         } else {
            JsonObject json3 = json2.has("lrc") && json2.get("lrc").isJsonObject() ? json2.getAsJsonObject("lrc") : null;
            return json3 != null && json3.has("lyric") ? json3.get("lyric").getAsString() : "";
         }
      }
   }

   public URI fetchSongUriById(long time) throws IOException, InterruptedException {
      return this.fetchSongUri(new SongInfo(time, "", "", null, 0L));
   }

   public URI fetchSongUri(SongInfo song) throws IOException, InterruptedException {
      long time = song == null ? -1L : song.getTimeValue();
      String text = this.normalizeKey(song == null ? "" : song.getLabel5());
      String text2 = song == null ? "" : song.getLabel();
      if (text2 == null || text2.isBlank()) {
         text2 = String.valueOf(time);
      }

      try {
         String text3 = URLEncoder.encode(text, StandardCharsets.UTF_8);
         String text4 = URLEncoder.encode(text2, StandardCharsets.UTF_8);
         int index = this.countValue;
         String text5 = text4;
         String text6 = text3;
         URI uri = URI.create("https://music-api.gdstudio.xyz/api.php?types=url&source=" + text6 + "&id=" + text5 + "&br=" + index);
         java.net.http.HttpResponse httpResponse = this.httpClient.send(this.buildHttpRequest(uri).GET().build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
         if (httpResponse.statusCode() == 200) {
            JsonObject json = (JsonObject)constantValue.fromJson((String)httpResponse.body(), JsonObject.class);
            String text7 = json == null ? "" : getJsonStringSafe(json, "url");
            if (!text7.isBlank()) {
               return URI.create(text7);
            }

            throw new IOException("GD returned empty url (GD\u97f3\u4e50\u53f0(music.gdstudio.xyz))");
         }
      } catch (Throwable cause) {
         System.err.println("[MusicPlayer] GD url failed, fallback to netease api: " + cause.getMessage());
      }

      if (this.hasLoginCookie()) {
         try {
            String text8 = "ids=[" + time + "]&level=exhigh&encodeType=mp3&csrf_token=";
            String text9 = this.mapValue.getOrDefault("__csrf", "");
            text8 = text8 + text9;
            URI uri2 = URI.create("https://music.163.com/api/song/enhance/player/url/v1");
            HttpRequest httpRequest = HttpRequest.newBuilder(uri2)
               .timeout(Duration.ofSeconds(10L))
               .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
               .header("Referer", "https://music.163.com/")
               .header("Content-Type", "application/x-www-form-urlencoded")
               .header("Cookie", this.buildCookieHeader())
               .POST(BodyPublishers.ofString(text8))
               .build();
            java.net.http.HttpResponse httpResponse2 = this.httpClient.send(httpRequest, BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (httpResponse2.statusCode() == 200) {
               JsonObject json2 = (JsonObject)constantValue.fromJson((String)httpResponse2.body(), JsonObject.class);
               JsonArray array = json2 == null ? null : json2.getAsJsonArray("data");
               if (array != null && !array.isEmpty()) {
                  JsonObject json3 = array.get(0).getAsJsonObject();
                  if (json3.has("url") && !json3.get("url").isJsonNull()) {
                     String text10 = json3.get("url").getAsString();
                     if (text10 != null && !text10.isBlank()) {
                        return URI.create(text10);
                     }
                  }
               }
            }
         } catch (Throwable caught) {
            System.err.println("[NeteaseApi] VIP url fetch failed, fallback: " + caught.getMessage());
         }
      }

      return URI.create("https://music.163.com/song/media/outer/url?id=" + time + ".mp3");
   }

   public String resolveSongFile(SongInfo song) {
      if (song == null) {
         return null;
      } else if (song.getLabel4() != null && !song.getLabel4().isBlank()) {
         return song.getLabel4();
      } else {
         String text = song.getLabel6();
         if (text != null && !text.isBlank()) {
            String text2 = song.getLabel5();
            if (text2 == null || text2.isBlank()) {
               text2 = "netease";
            }

            String text3 = text2 + ":" + text;
            String text4 = (String)this.coverUrlCache.get(text3);
            if (text4 != null) {
               return text4.isBlank() ? null : text4;
            } else {
               try {
                  URI uri = URI.create(
                     "https://music-api.gdstudio.xyz/api.php?types=pic&source="
                        + URLEncoder.encode(text2, StandardCharsets.UTF_8)
                        + "&id="
                        + URLEncoder.encode(text, StandardCharsets.UTF_8)
                        + "&size=300"
                  );
                  java.net.http.HttpResponse httpResponse = this.httpClient.send(this.buildHttpRequest(uri).GET().build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
                  if (httpResponse.statusCode() == 200) {
                     JsonObject json = (JsonObject)constantValue.fromJson((String)httpResponse.body(), JsonObject.class);
                     String text5 = json == null ? "" : getJsonStringSafe(json, "url");
                     this.coverUrlCache.put(text3, text5 == null ? "" : text5);
                     return text5 != null && !text5.isBlank() ? text5 : null;
                  }
               } catch (Throwable cause) {
                  System.err.println("[MusicPlayer] GD pic failed: " + cause.getMessage());
               }

               this.coverUrlCache.put(text3, "");
               return null;
            }
         } else {
            return null;
         }
      }
   }

   private Builder buildRequest(URI uri) {
      Builder builder = HttpRequest.newBuilder(uri)
         .timeout(Duration.ofSeconds(15L))
         .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
         .header("Referer", "https://music.163.com/");
      String text = this.buildCookieHeader();
      if (!text.isEmpty()) {
         builder.header("Cookie", text);
      }

      return builder;
   }

   private Builder buildAuthedRequest(URI uri) {
      String text = this.buildCookieHeader();
      return HttpRequest.newBuilder(uri)
         .timeout(Duration.ofSeconds(15L))
         .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
         .header("Referer", "https://music.163.com/")
         .header(
            "Cookie",
            text.isEmpty()
               ? "os=pc; appver=2.9.7; osver=Microsoft-Windows-10-Professional-build-19044-64bit; channel=netease"
               : text + "; os=pc; appver=2.9.7; osver=Microsoft-Windows-10-Professional-build-19044-64bit; channel=netease"
         );
   }

   private Builder buildHttpRequest(URI uri) {
      return HttpRequest.newBuilder(uri)
         .timeout(Duration.ofSeconds(15L))
         .header("User-Agent", "OyVey/1.0 (GD-Music-Platform; music.gdstudio.xyz)")
         .header("Referer", "https://music.gdstudio.org/");
   }

   private static String toJsonArrayString(List list) {
      StringBuilder stringBuilder = new StringBuilder("[");

      for (int i = 0; i < list.size(); i++) {
         if (i > 0) {
            stringBuilder.append(",");
         }

         stringBuilder.append(list.get(i));
      }

      return stringBuilder.append("]").toString();
   }

   private static JsonObject getJsonObject(JsonObject json, String text) {
      return json != null && json.has(text) && json.get(text).isJsonObject() ? json.getAsJsonObject(text) : null;
   }

   private static JsonArray getJsonArray(JsonObject json, String text) {
      return json != null && json.has(text) && json.get(text).isJsonArray() ? json.getAsJsonArray(text) : null;
   }

   private static String getJsonStringSafe(JsonObject json, String text) {
      if (json != null && json.has(text) && !json.get(text).isJsonNull()) {
         try {
            return json.get(text).getAsString();
         } catch (Throwable cause) {
            return "";
         }
      } else {
         return "";
      }
   }

   private static String firstString(JsonObject json, String[] names) {
      if (json == null) {
         return "";
      } else {
         for (String text2 : names) {
            if (json.has(text2) && !json.get(text2).isJsonNull() && json.get(text2).isJsonPrimitive()) {
               JsonPrimitive jsonPrimitive = json.getAsJsonPrimitive(text2);

               String text;
               try {
                  text = jsonPrimitive.isNumber() ? jsonPrimitive.getAsBigDecimal().toBigInteger().toString() : jsonPrimitive.getAsString().trim();
               } catch (Throwable cause) {
                  continue;
               }

               if (!text.isBlank() && !text.equals("0")) {
                  return text;
               }
            }
         }

         return "";
      }
   }

   private static long parseLongSafe(String text) {
      if (text != null && !text.isBlank()) {
         try {
            return Long.parseLong(text.trim());
         } catch (NumberFormatException numberFormatException) {
            return -1L;
         }
      } else {
         return -1L;
      }
   }

   private static String joinStrings(JsonArray array) {
      if (array != null && !array.isEmpty()) {
         StringBuilder stringBuilder = new StringBuilder();

         for (JsonElement element : array) {
            if (element != null && !element.isJsonNull()) {
               String text;
               try {
                  text = element.getAsString();
               } catch (Throwable cause) {
                  continue;
               }

               if (text != null && !text.isBlank()) {
                  if (!stringBuilder.isEmpty()) {
                     stringBuilder.append(" / ");
                  }

                  stringBuilder.append(text);
               }
            }
         }

         return stringBuilder.toString();
      } else {
         return "";
      }
   }

   private String normalizeKey(String text) {
      if (text != null && !text.isBlank()) {
         return text.trim().toLowerCase();
      } else {
         return this.label != null && !this.label.isBlank() ? this.label : "netease";
      }
   }

   private static String normalizeOr(String text, String text2) {
      String text3 = text != null && !text.isBlank() ? text.trim().toLowerCase() : "netease";
      String text4 = text2 == null ? "" : text2.trim();
      return text3 + ":" + text4;
   }

   private static long hashString(String text) {
      long time = 1125899906842597L;

      for (int i = 0; i < text.length(); i++) {
         time = 31L * time + (long)text.charAt(i);
      }

      return time == -9223372036854775808L ? 9223372036854775807L : Math.abs(time);
   }
}
