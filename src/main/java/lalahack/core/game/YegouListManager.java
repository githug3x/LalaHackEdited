package lalahack.core.game;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lalahack.mod.settings.enums.player.Toggleable;
public class YegouListManager implements Toggleable {
   private static final Set<String> setValue = Set.of("_XiaoMiaoMiao_");
   private final List<String> listValue = new ArrayList<>();

   public void initializeList() {
      lalahack.LaLaHack.configManager.register(this);

      for (String text : setValue) {
         if (!this.isYegou(text)) {
            this.listValue.add(text);
         }
      }
   }

   public boolean isYegou(String text) {
      return this.listValue.stream().anyMatch(name -> isSameName(text, name));
   }

   public boolean containsYegouName(String text) {
      return setValue.contains(text);
   }

   public boolean addYegou(String text) {
      if (text != null && !text.isBlank() && !this.isYegou(text)) {
         this.listValue.add(text);
         this.saveDefaultList();
         return true;
      } else {
         return false;
      }
   }

   public void removeYegou(String text) {
      if (!this.containsYegouName(text)) {
         if (this.listValue.removeIf(name -> isRemovalTargetName(text, name))) {
            this.saveDefaultList();
         }
      }
   }

   public List<String> getListValue() {
      return this.listValue;
   }

   private void saveDefaultList() {
      if (lalahack.LaLaHack.configManager != null) {
         lalahack.LaLaHack.configManager.saveDefaultYegouConfig();
      }
   }

   @Override
   public JsonElement toJson() {
      JsonObject json = new JsonObject();
      JsonArray array = new JsonArray();

      for (String text : this.listValue) {
         array.add(text);
      }

      json.add("yegou", array);
      return json;
   }

   @Override
   public void fromJson(JsonElement element) {
      if (element != null && element.isJsonObject() && element.getAsJsonObject().has("yegou")) {
         this.listValue.clear();

         for (JsonElement element2 : element.getAsJsonObject().get("yegou").getAsJsonArray()) {
            this.listValue.add(element2.getAsString());
         }
      }
   }

   @Override
   public String getFileName() {
      return "yegou/DefaultYegou.json";
   }

   private static boolean isRemovalTargetName(String text, String text2) {
      return text2.equalsIgnoreCase(text);
   }

   private static boolean isSameName(String text, String text2) {
      return text2.equalsIgnoreCase(text);
   }
}
