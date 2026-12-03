package lalahack.mod.modules.player;

import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;

public class MineTweakModule extends Module {
   public static MineTweakModule INSTANCE;
   public final Setting<Boolean> noMineAbortSetting = this.addBoolean("NoMineAbort", true);
   public final Setting<Boolean> noMineResetSetting = this.addBoolean("NoMineReset", true);
   public final Setting<Boolean> noMineDelaySetting = this.addBoolean("NoMineDelay", true);

   public MineTweakModule() {
      super("MineTweak", "Tweaks vanilla block-breaking behavior.", Category.PLAYER);
      INSTANCE = this;
   }

   public static boolean isMineTweakActive() {
      return INSTANCE != null && INSTANCE.isEnabled() && (Boolean)INSTANCE.noMineAbortSetting.getValue() && !mc.options.useKey.isPressed();
   }

   public static boolean isNoMineResetEnabled() {
      return INSTANCE != null && INSTANCE.isEnabled() && (Boolean)INSTANCE.noMineResetSetting.getValue();
   }

   public static boolean isNoMineDelayEnabled() {
      return INSTANCE != null && INSTANCE.isEnabled() && (Boolean)INSTANCE.noMineDelaySetting.getValue();
   }
}
