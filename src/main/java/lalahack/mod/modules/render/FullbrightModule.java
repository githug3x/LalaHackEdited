package lalahack.mod.modules.render;

import java.awt.Color;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;
public class FullbrightModule extends Module {
   public static FullbrightModule INSTANCE;
   public final Setting<Boolean> modifySetting = this.addBoolean("Modify", true);
   public final Setting<Color> colorSetting = this.addColor("Color", Color.WHITE);

   public FullbrightModule() {
      super("Fullbright", "Removes shadows and optionally changes world light color.", Category.RENDER);
      INSTANCE = this;
      this.colorSetting.setVisibility(this::colorVisible);
   }

   public static boolean isFullbrightActive() {
      return INSTANCE != null && INSTANCE.isEnabled() && !(Boolean)INSTANCE.modifySetting.getValue();
   }

   public static boolean isFullbrightColorActive() {
      return INSTANCE != null && INSTANCE.isEnabled() && (Boolean)INSTANCE.modifySetting.getValue();
   }

   public static Color getFullbrightColor() {
      return INSTANCE == null ? Color.WHITE : (Color)INSTANCE.colorSetting.getValue();
   }

   private boolean colorVisible(Color color) {
      return (Boolean)this.modifySetting.getValue();
   }
}
