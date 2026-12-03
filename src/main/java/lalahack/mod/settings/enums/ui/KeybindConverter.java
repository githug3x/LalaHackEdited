package lalahack.mod.settings.enums.ui;

import com.google.common.base.Converter;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import net.minecraft.client.util.InputUtil;
public class KeybindConverter extends Converter {
   public JsonElement createJsonPrimitive(Keybind keybind) {
      return new JsonPrimitive(keybind.toString());
   }

   public Keybind deserializeKeybind(JsonElement element) {
      String text = element.getAsString();
      if (text.equalsIgnoreCase("None")) {
         return Keybind.createKeybind();
      } else {
         if (text.toLowerCase().startsWith("mouse ")) {
            try {
               return new Keybind(-Integer.parseInt(text.substring(6)) - 1);
            } catch (Exception cause) {
            }
         }

         int count = -1;

         try {
            count = InputUtil.fromTranslationKey("key.keyboard" + text).getCode();
         } catch (Exception caught) {
         }

         return count == 0 ? Keybind.createKeybind() : new Keybind(count);
      }
   }

   public Object doBackward(Object object) {
      return this.deserializeKeybind((JsonElement)object);
   }

   public Object doForward(Object object) {
      return this.createJsonPrimitive((Keybind)object);
   }
}
