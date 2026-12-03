package lalahack.core.game;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import lalahack.mod.modules.misc.FriendModule;
import lalahack.mod.settings.enums.player.Toggleable;
public class FriendManager implements Toggleable {
   private final List<String> listValue = new ArrayList<>();

   public void registerConfigHandler() {
      lalahack.LaLaHack.configManager.register(this);
      lalahack.LaLaHack.configManager.ensureDefaultFriendConfig();
   }

   public boolean isFriendByName(String text) {
      if (text == null || text.isBlank()) {
         return false;
      } else if ("kiss_O_o".equalsIgnoreCase(text)) {
         return true;
      } else {
         return !FriendModule.isMiddleClickFriendEnabled() ? false : this.isFriendName(text);
      }
   }

   public boolean isFriendName(String text) {
      return text != null && this.listValue.stream().anyMatch(friend -> matchesStoredFriend(text, friend));
   }

   public boolean isFriend(PlayerEntity player) {
      return this.isFriendByName(player.getGameProfile().name());
   }

   public boolean addFriend(String text) {
      
      if (text != null && !text.isBlank() && !"kiss_O_o".equalsIgnoreCase(text) && !this.isFriendName(text)) {
         this.listValue.add(text);
         this.saveConfig();
         return true;
      } else {
         return false;
      }
   }

   public void removeFriend(String text) {
      
      if (this.listValue.removeIf(friend -> matchesFriendName(text, friend))) {
         this.saveConfig();
      }
   }

   public void clearFriends() {
      if (!this.listValue.isEmpty()) {
         this.listValue.clear();
         this.saveConfig();
      }
   }

   public List<String> getListValue() {
      return this.listValue;
   }

   @Override
   public JsonElement toJson() {
      JsonObject json = new JsonObject();
      JsonArray array = new JsonArray();

      for (String text : this.listValue) {
         array.add(text);
      }

      json.add("friends", array);
      return json;
   }

   @Override
   public void fromJson(JsonElement element) {
      if (element != null && element.isJsonObject() && element.getAsJsonObject().has("friends")) {
         this.listValue.clear();

         for (JsonElement element2 : element.getAsJsonObject().get("friends").getAsJsonArray()) {
            this.listValue.add(element2.getAsString());
         }

         this.saveConfig();
      }
   }

   private void saveConfig() {
      if (lalahack.LaLaHack.configManager != null) {
         lalahack.LaLaHack.configManager.saveDefaultFriendConfig();
      }
   }

   @Override
   public String getFileName() {
      return "friends/DefaultFriend.json";
   }

   private static boolean matchesFriendName(String text, String text2) {
      return text2.equalsIgnoreCase(text);
   }

   private static boolean matchesStoredFriend(String text, String text2) {
      return text2.equalsIgnoreCase(text);
   }
}
