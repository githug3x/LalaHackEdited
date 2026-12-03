package lalahack.mod.modules.misc;

import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;

public class NoSoundModule extends Module {
   public static NoSoundModule INSTANCE;
   public final Setting<Boolean> swingSetting = this.addBoolean("Swing", true);
   public final Setting<Boolean> explodeSetting = this.addBoolean("Explode", false);
   public final Setting<Boolean> armorSetting = this.addBoolean("Armor", false);

   public NoSoundModule() {
      super("NoSound", "Mutes specific annoying game sounds.", Category.MISC);
      INSTANCE = this;
   }

   public static boolean shouldSuppressSound(String text) {
      if (INSTANCE != null && INSTANCE.isEnabled() && text != null) {
         if (!(Boolean)INSTANCE.swingSetting.getValue() || !text.contains("attack") && !text.contains("player.attack")) {
            return !INSTANCE.explodeSetting.getValue() || !text.contains("explode") && !text.contains("explosion")
               ? (Boolean)INSTANCE.armorSetting.getValue() && (text.contains("armor.equip") || text.contains("item.armor.equip"))
               : true;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }
}
