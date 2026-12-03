package lalahack.mod.settings.enums.ui;

import java.util.ArrayList;
import java.util.List;
import lalahack.api.runtime.Globals;
import lalahack.mod.settings.enums.general.SettingContainer;
import lalahack.util.types.settings.Setting;
public class Configurable implements Globals, SettingContainer {
   public List<Setting<?>> listValue = new ArrayList<>();
   private String label;

   public Configurable() {
   }

   public Configurable(String text) {
      this.label = text;
   }

   public static boolean isNotInGame() {
      return mc.player == null || mc.world == null;
   }

   public String getName() {
      return this.label;
   }

   public List<Setting<?>> getSettings() {
      return this.listValue;
   }

   public boolean hasSettings() {
      return !this.listValue.isEmpty();
   }

   public boolean isEnabled() {
      return false;
   }

   public boolean isDisabled() {
      return !this.isEnabled();
   }

   @Override
   public <T> Setting<T> addSetting(Setting<T> setting) {
      setting.setOwner(this);
      this.listValue.add(setting);
      return setting;
   }

   public Setting<?> findSetting(String text) {
      for (Setting<?> setting : this.listValue) {
         if (setting.getName().equalsIgnoreCase(text)) {
            return setting;
         }
      }

      return null;
   }

   public void resetAllSettings() {

      for (Setting<?> setting : this.listValue) {
         setting.reset();
      }
   }
}
