package lalahack.util.types.helpers;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.Locale;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.InputUtil.Key;
import net.minecraft.client.util.InputUtil.Type;
import lalahack.mod.settings.enums.ui.Keybind;
public class KeybindUtil {
   public static String getKeyName(int index, boolean flag) {
      return getKeybindName(flag ? Keybind.createMouseKeybind(index) : Keybind.createKeybind(index));
   }

   public static String getKeybindName(Keybind keybind) {
      if (keybind.isUnbound()) {
         return "NONE";
      } else {
         return keybind.isMouseButton() ? "MOUSE" + (-keybind.getCountValue() - 1) : getKeyTranslationName(InputUtil.fromKeyCode(new KeyInput(keybind.getCountValue(), 0, 0)));
      }
   }

   public static String getKeyTranslationName(net.minecraft.client.util.InputUtil.Key key) {
      return key.getTranslationKey().replace("key.mouse.", "").replace("key.keyboard.", "").replace(".", "_").toUpperCase(Locale.ROOT);
   }

   public static Keybind parseKeybind(String text) {
      String text2 = text.toLowerCase(Locale.ROOT).replace("_", ".");
      if (text.startsWith("mouse")) {
         try {
            return new Keybind(-Integer.parseInt(text.substring(5)) - 1);
         } catch (Exception cause) {
            return null;
         }
      } else {
         try {
            net.minecraft.client.util.InputUtil.Key key = InputUtil.fromTranslationKey("key.keyboard." + text2);
            return new Keybind(key.getCode());
         } catch (IllegalArgumentException illegalArgumentException) {
            return null;
         }
      }
   }

   public static Iterable getAllKeys() {
      ArrayList list = new ArrayList();
      ObjectIterator objectIterator = net.minecraft.client.util.InputUtil.Type.KEYSYM.map.values().iterator();

      while (objectIterator.hasNext()) {
         net.minecraft.client.util.InputUtil.Key key = (net.minecraft.client.util.InputUtil.Key)objectIterator.next();
         list.add(getKeyTranslationName(key));
      }

      for (int i = 1; i <= 9; i++) {
         list.add("MOUSE" + i);
      }

      return list;
   }
}
