package lalahack.mod.settings.enums.player;

import com.google.gson.JsonElement;
public interface Toggleable {
   JsonElement toJson();

   void fromJson(JsonElement element);

   default String getFileName() {
      return "";
   }
}
