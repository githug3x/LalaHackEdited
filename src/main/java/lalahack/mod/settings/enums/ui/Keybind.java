package lalahack.mod.settings.enums.ui;

import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import lalahack.api.runtime.Globals;
public class Keybind implements Globals {
   private int countValue;

   public Keybind(int index) {
      this.countValue = index;
   }

   public static Keybind createKeybind(int index) {
      return new Keybind(index);
   }

   public static Keybind createMouseKeybind(int index) {
      return new Keybind(-index - 2);
   }

   public static Keybind createKeybind() {
      return new Keybind(-1);
   }

   public int getCountValue() {
      return this.countValue;
   }

   public void setCountValue(int index) {
      this.countValue = index;
   }

   public boolean isUnbound() {
      return this.countValue == -1;
   }

   public boolean isMouseButton() {
      return this.countValue < -1;
   }

   @Override
   public String toString() {
      if (this.isUnbound()) {
         return "None";
      } else {
         return this.countValue < -1
            ? "Mouse " + (-this.countValue - 1)
            : this.capitalizeKeyName(InputUtil.fromKeyCode(new KeyInput(this.countValue, 0, 0)).getTranslationKey().replace("key.keyboard.", ""));
      }
   }

   public boolean isPressed() {
      if (this.isUnbound()) {
         return false;
      } else {
         return this.countValue < -1
            ? GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), -this.countValue - 2) == 1
            : GLFW.glfwGetKey(mc.getWindow().getHandle(), this.getCountValue()) == 1;
      }
   }

   private String capitalizeKeyName(String text) {
      return text.isEmpty() ? "" : Character.toUpperCase(text.charAt(0)) + (text.length() != 1 ? text.substring(1).toLowerCase() : "");
   }
}
