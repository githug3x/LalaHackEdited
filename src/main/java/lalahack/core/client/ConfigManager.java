package lalahack.core.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.awt.Color;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;
import org.joml.Vector2f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.player.Toggleable;
import lalahack.mod.settings.enums.ui.Configurable;
import lalahack.mod.settings.enums.ui.Keybind;
import lalahack.util.misc.support.EnumJsonConverter;
import lalahack.util.types.settings.Setting;
public class ConfigManager {
   private static final Logger constantValue = LoggerFactory.getLogger("ConfigManager");
   private static final Path rootDir = FabricLoader.getInstance().getGameDir().resolve("lalahack");
   private static final Path configDir = rootDir.resolve("configs");
   private static final Path friendDir = rootDir.resolve("friends");
   private static final Path yegouDir = rootDir.resolve("yegou");
   private static final Gson gsonInstance = new GsonBuilder().setPrettyPrinting().create();
   private final List<Toggleable> listValue = new LinkedList<>();

   public void register(Toggleable toggleable) {
      this.listValue.add(toggleable);
   }

   public void loadAllConfigs() {
      this.createConfigDirectories();

      for (Toggleable toggleable : this.listValue) {
         try {
            Path path = rootDir.resolve(toggleable.getFileName());
            Path path2 = path.getParent();
            if (path2 != null) {
               Files.createDirectories(path2);
            }

            if (!Files.isRegularFile(path)) {
                Files.writeString(path, gsonInstance.toJson(toggleable.toJson()));
                continue;
             }

             String text = Files.readString(path);
            toggleable.fromJson(JsonParser.parseString(text));
         } catch (Throwable cause) {
            constantValue.error("Failed to load", cause);
         }
      }
   }

   public void saveAllConfigs() {
      this.createConfigDirectories();

      for (Toggleable toggleable : this.listValue) {
         try {
            Path path = rootDir.resolve(toggleable.getFileName());
            Path path2 = path.getParent();
            if (path2 != null) {
               Files.createDirectories(path2);
            }

            JsonElement element = toggleable.toJson();
            Files.writeString(path, gsonInstance.toJson(element));
         } catch (Throwable cause) {
            constantValue.error("Failed to write to file", cause);
         }
      }
   }

   public void saveModuleManager() {
      this.createConfigDirectories();
      if (lalahack.LaLaHack.moduleManager != null) {
         this.writeToggleable(rootDir.resolve(lalahack.LaLaHack.moduleManager.getFileName()), lalahack.LaLaHack.moduleManager);
      }
   }

   public boolean resetAllConfigs() {
      if (lalahack.LaLaHack.moduleManager == null) {
         return false;
      } else {
         try {
            for (Module module : lalahack.LaLaHack.moduleManager.getModules()) {
               module.syncState();
               module.resetAllSettings();
            }

            this.saveModuleManager();
            return true;
         } catch (Throwable cause) {
            constantValue.error("Failed to clear live config", cause);
            return false;
         }
      }
   }

   public boolean saveConfig(String text) {
      Path path = resolveConfigPath(text);
      if (path != null && lalahack.LaLaHack.moduleManager != null) {
         try {
            Files.createDirectories(configDir);
            Files.writeString(path, gsonInstance.toJson(lalahack.LaLaHack.moduleManager.toJson()));
            return true;
         } catch (Throwable cause) {
            constantValue.error("Failed to save config {}", text, cause);
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean loadConfig(String text) {
      Path path = resolveConfigPath(text);
      if (path != null && lalahack.LaLaHack.moduleManager != null && Files.isRegularFile(path)) {
         try {
            lalahack.LaLaHack.moduleManager.fromJson(JsonParser.parseString(Files.readString(path)));
            this.saveModuleManager();
            return true;
         } catch (Throwable cause) {
            constantValue.error("Failed to load config {}", text, cause);
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean deleteConfig(String text) {
      Path path = resolveConfigPath(text);
      if (path == null) {
         return false;
      } else {
         try {
            return Files.deleteIfExists(path);
         } catch (Throwable cause) {
            constantValue.error("Failed to delete config {}", text, cause);
            return false;
         }
      }
   }

   public List<String> listConfigs() {
      ArrayList<String> list = new ArrayList<>();

      try {
         if (!Files.isDirectory(configDir)) {
            return list;
         }

         try (Stream<Path> stream = Files.list(configDir)) {
            stream.filter(ConfigManager::isConfigJsonFile).map(ConfigManager::configFileName).sorted(Comparator.naturalOrder()).forEach(list::add);
         }
      } catch (Throwable cause) {
         constantValue.error("Failed to list configs", cause);
      }

      return list;
   }

   public boolean ensureDefaultFriendConfig() {
      Path path = rootDir.resolve("friends.json");
      Path path2 = friendDir.resolve("DefaultFriend.json");

      try {
         if (!Files.exists(path)) {
            return false;
         } else {
            Files.createDirectories(friendDir);
            if (!Files.exists(path2)) {
               try {
                  Files.move(path, path2);
               } catch (Throwable cause) {
                  Files.copy(path, path2);
               }
            }

            Files.deleteIfExists(path);
            constantValue.info("Migrated legacy friends.json to friends/DefaultFriend.json");
            return true;
         }
      } catch (Throwable caught) {
         constantValue.error("Failed to migrate legacy friends.json", caught);
         return false;
      }
   }

   public boolean saveDefaultFriendConfig() {
      if (lalahack.LaLaHack.friendManager == null) {
         return false;
      } else {
         Path path = friendDir.resolve("DefaultFriend.json");

         try {
            Files.createDirectories(friendDir);
            Files.writeString(path, gsonInstance.toJson(lalahack.LaLaHack.friendManager.toJson()));
            return true;
         } catch (Throwable cause) {
            constantValue.error("Failed to save DefaultFriend", cause);
            return false;
         }
      }
   }

   public boolean saveDefaultYegouConfig() {
      if (lalahack.LaLaHack.yegouListManager == null) {
         return false;
      } else {
         Path path = yegouDir.resolve("DefaultYegou.json");

         try {
            Files.createDirectories(yegouDir);
            Files.writeString(path, gsonInstance.toJson(lalahack.LaLaHack.yegouListManager.toJson()));
            return true;
         } catch (Throwable cause) {
            constantValue.error("Failed to save DefaultYegou", cause);
            return false;
         }
      }
   }

   public boolean saveFriendConfig(String text) {
      Path path = resolveFriendConfigPath(text);
      if (path != null && lalahack.LaLaHack.friendManager != null) {
         try {
            Files.createDirectories(friendDir);
            Files.writeString(path, gsonInstance.toJson(lalahack.LaLaHack.friendManager.toJson()));
            return true;
         } catch (Throwable cause) {
            constantValue.error("Failed to save friend list {}", text, cause);
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean loadFriendConfig(String text) {
      Path path = resolveFriendConfigPath(text);
      if (path != null && lalahack.LaLaHack.friendManager != null && Files.isRegularFile(path)) {
         try {
            lalahack.LaLaHack.friendManager.fromJson(JsonParser.parseString(Files.readString(path)));
            this.saveDefaultFriendConfig();
            return true;
         } catch (Throwable cause) {
            constantValue.error("Failed to load friend list {}", text, cause);
            return false;
         }
      } else {
         return false;
      }
   }

   public List<String> listFriendConfigs() {
      ArrayList<String> list = new ArrayList<>();

      try {
         if (!Files.isDirectory(friendDir)) {
            return list;
         }

         try (Stream<Path> stream = Files.list(friendDir)) {
            stream.filter(ConfigManager::isFriendJsonFile)
               .map(ConfigManager::friendFileName)
               .sorted(Comparator.naturalOrder())
               .forEach(list::add);
         }
      } catch (Throwable cause) {
         constantValue.error("Failed to list friend collections", cause);
      }

      return list;
   }

   private void writeToggleable(Path path, Toggleable toggleable) {
      try {
         Files.writeString(path, gsonInstance.toJson(toggleable.toJson()));
      } catch (Throwable cause) {
         constantValue.error("Failed to write {}", path, cause);
      }
   }

   private static Path resolveFriendConfigPath(String text) {
      return text != null && text.matches("[A-Za-z0-9_-]+") ? friendDir.resolve(text + ".json").normalize() : null;
   }

   private static Path resolveConfigPath(String text) {
      return text != null && text.matches("[A-Za-z0-9_-]+") ? configDir.resolve(text + ".json").normalize() : null;
   }

   private void createConfigDirectories() {
      try {
         Files.createDirectories(configDir);
      } catch (Exception cause) {
         throw new RuntimeException("Failed to create needed directories!", cause);
      }
   }

   public static void applyJsonToSetting(Configurable configurable, Setting setting, JsonElement element) {
      if (element != null && !element.isJsonNull()) {
         String text = setting.getTypeName();
         switch (text) {
            case "Boolean":
               setting.setValue(element.getAsBoolean());
               break;
            case "Double":
               setting.setValue(element.getAsDouble());
               break;
            case "Float":
               setting.setValue(element.getAsFloat());
               break;
            case "Integer":
               setting.setValue(element.getAsInt());
               break;
            case "Long":
               setting.setValue(element.getAsLong());
               break;
            case "String":
               setting.setValue(element.getAsString());
               break;
            case "Bind":
               setting.setValue(new Keybind(element.getAsInt()));
               break;
            case "Color":
               try {
                  String text2 = element.getAsString();
                  String[] names = text2.split(",");
                  if (names.length == 4) {
                     int index = Integer.parseInt(names[0]);
                     int index2 = Integer.parseInt(names[1]);
                     int index3 = Integer.parseInt(names[2]);
                     int index4 = Integer.parseInt(names[3]);
                     setting.setValue(new Color(index, index2, index3, index4));
                  }
               } catch (Exception cause) {
                  constantValue.error("Error parsing color for: {} : {}", configurable.getName(), setting.getName());
               }
               break;
            case "Pos":
               try {
                  String text3 = element.getAsString();
                  String[] names2 = text3.split(",");
                  if (names2.length == 2) {
                     float value = Float.parseFloat(names2[0]);
                     float value2 = Float.parseFloat(names2[1]);
                     setting.setValue(new Vector2f(value, value2));
                  }
               } catch (Exception caught) {
                  constantValue.error("Error parsing position for: {} : {}", configurable.getName(), setting.getName());
               }
               break;
            case "Enum":
               try {
                  Class type = ((Enum)setting.getValue()).getDeclaringClass();
                  EnumJsonConverter enumJsonConverter = new EnumJsonConverter(type);
                  Enum value3 = enumJsonConverter.deserializeEnum(element);
                  setting.setValue(value3);
               } catch (Exception caught2) {
                  constantValue.error("Error parsing enum for {}.{}: {}", new Object[]{configurable.getName(), setting.getName(), caught2});
               }
               break;
            default:
               constantValue.error("Unknown Setting type for: {} : {}", configurable.getName(), setting.getName());
         }
      }
   }

   private static String friendFileName(Path path) {
      return path.getFileName().toString().replace(".json", "");
   }

   private static boolean isFriendJsonFile(Path path) {
      return Files.isRegularFile(path) && path.getFileName().toString().endsWith(".json");
   }

   private static String configFileName(Path path) {
      return path.getFileName().toString().replaceFirst("\\.json$", "");
   }

   private static boolean isConfigJsonFile(Path path) {
      return Files.isRegularFile(path) && path.getFileName().toString().endsWith(".json");
   }
}
