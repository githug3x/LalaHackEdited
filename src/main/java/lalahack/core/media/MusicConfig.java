package lalahack.core.media;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;

public final class MusicConfig {
   private static final Gson constantValue = new GsonBuilder().setPrettyPrinting().create();
   public boolean flagValue = true;
   public boolean searchOpen = true;
   public float amount = 0.8F;
   public String label = "netease";
   public int countValue = 320;
   public List<String> listValue = new ArrayList();
   public String searchQuery = "";
   public int playlistIndex = 0;

   public static Path getConfigPath() {
      Path path = FabricLoader.getInstance().getGameDir().resolve("lalahack").resolve("music");
      return path.resolve("config.json");
   }

   public static MusicConfig load() {
      Path path = getConfigPath();

      try {
         if (!Files.exists(path)) {
            return new MusicConfig();
         } else {
            String text = Files.readString(path, StandardCharsets.UTF_8);
            MusicConfig musicConfig = (MusicConfig)constantValue.fromJson(text, MusicConfig.class);
            if (musicConfig == null) {
               return new MusicConfig();
            } else {
               if (musicConfig.listValue == null) {
                  musicConfig.listValue = new ArrayList();
               }

               musicConfig.amount = clampVolume(musicConfig.amount);
               if (!isSupportedSource(musicConfig.label)) {
                  musicConfig.label = "netease";
               }

               if (!isSupportedBitrate(musicConfig.countValue)) {
                  musicConfig.countValue = 320;
               }

               if (musicConfig.searchQuery == null) {
                  musicConfig.searchQuery = "";
               }

               if (musicConfig.playlistIndex < 0) {
                  musicConfig.playlistIndex = 0;
               }

               return musicConfig;
            }
         }
      } catch (Throwable cause) {
         return new MusicConfig();
      }
   }

   public void save() {
      Path path = getConfigPath();

      try {
         Files.createDirectories(path.getParent());
         Files.writeString(path, constantValue.toJson(this), StandardCharsets.UTF_8);
      } catch (IOException iOException) {
      }
   }

   public void addSearchHistory(String text) {
      if (text != null) {
         String text2 = text.trim();
         if (!text2.isEmpty()) {
            this.listValue.removeIf(entry -> matchesSearchEntry(text2, entry));
            this.listValue.add(0, text2);
            if (this.listValue.size() > 30) {
               this.listValue = new ArrayList(this.listValue.subList(0, 30));
            }
         }
      }
   }

   private static float clampVolume(float value) {
      if (value < 0.0F) {
         return 0.0F;
      } else {
         return value > 1.0F ? 1.0F : value;
      }
   }

   private static boolean isSupportedSource(String text) {
      if (text == null) {
         return false;
      } else {
         String text2 = text.trim().toLowerCase();

         return switch (text2) {
            case "netease", "kuwo", "joox" -> true;
            default -> false;
         };
      }
   }

   private static boolean isSupportedBitrate(int index) {
      return index == 128 || index == 192 || index == 320 || index == 740 || index == 999;
   }

   private static boolean matchesSearchEntry(String text, String text2) {
      return text2 != null && text2.equalsIgnoreCase(text);
   }
}
