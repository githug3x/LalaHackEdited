package lalahack.mod.settings.enums.general;

import java.awt.Color;
import org.joml.Vector2f;
import lalahack.mod.settings.enums.ui.Keybind;
import lalahack.util.types.settings.Setting;
public interface SettingContainer {
   <T> Setting<T> addSetting(Setting<T> setting);

   default Setting<Boolean> addBoolean(String text, boolean flag) {
      return this.addSetting(new Setting<>(text, flag));
   }

   default Setting<Boolean> addBoolean(String text, boolean flag, String text2) {
      return this.addSetting(new Setting<>(text, flag, text2));
   }

   default <N extends Number> Setting<N> addNumber(String text, N n, N n2, N n3) {
      return this.addSetting(new Setting<>(text, n, n2, n3));
   }

   default <N extends Number> Setting<N> addNumber(String text, N n, N n2, N n3, String text2) {
      return this.addSetting(new Setting<>(text, n, n2, n3, text2));
   }

   default <N extends Number> Setting<N> addNumber(String text, N n, N n2, N n3, N n4) {
      return this.addSetting(new Setting<>(text, n, n2, n3, n4));
   }

   default Setting<String> addString(String text, String text2) {
      return this.addSetting(new Setting<>(text, text2));
   }

   default Setting<String> addString(String text, String text2, String text3) {
      return this.addSetting(new Setting<>(text, text2, text3));
   }

   default <E extends Enum<E>> Setting<E> addEnum(String text, E e) {
      return this.addSetting(new Setting<>(text, e));
   }

   default <E extends Enum<E>> Setting<E> addEnum(String text, E e, String text2) {
      return this.addSetting(new Setting<>(text, e, text2));
   }

   default Setting<Keybind> addKeybind(String text, Keybind keybind) {
      return this.addSetting(new Setting<>(text, keybind));
   }

   default Setting<Keybind> addKeybind(String text, Keybind keybind, String text2) {
      return this.addSetting(new Setting<>(text, keybind, text2));
   }

   default Setting<Color> addColor(String text, Color color) {
      return this.addSetting(new Setting<>(text, color));
   }

   default Setting<Color> addColor(String text, Color color, String text2) {
      return this.addSetting(new Setting<>(text, color, text2));
   }

   default Setting<Color> addColor(String text, int index, int index2, int index3, int index4) {
      return this.addSetting(new Setting<>(text, new Color(index, index2, index3, index4)));
   }

   default Setting<Color> addColor(String text, int index, int index2, int index3, int index4, String text2) {
      return this.addSetting(new Setting<>(text, new Color(index, index2, index3, index4), text2));
   }

   default Setting<Vector2f> addVec2(String text, Vector2f vec2) {
      return this.addSetting(new Setting<>(text, vec2));
   }

   default Setting<Vector2f> addVector2fSetting(String text, Vector2f vec2, String text2) {
      return this.addSetting(new Setting<>(text, vec2, text2));
   }

   default Setting<Vector2f> addVector2f(String text, float value, float value2) {
      return this.addSetting(new Setting<>(text, new Vector2f(value, value2)));
   }

   default Setting<Vector2f> addVector2fWithDescription(String text, float value, float value2, String text2) {
      return this.addSetting(new Setting<>(text, new Vector2f(value, value2), text2));
   }
}
