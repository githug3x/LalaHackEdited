package lalahack.mod.settings.enums.combat.rotation.switching.general;

import lalahack.util.types.enums.SwitchMode;

public enum SwitchMode13 {
   DEFAULT, NONE, NORMAL, SILENT, INVENTORY;
   private static final SwitchMode13[] switchMode13Array = getSwitchModes();

   public SwitchMode toSwitchMode() { return switch (this) { case DEFAULT, NONE -> SwitchMode.NONE; case NORMAL -> SwitchMode.NORMAL; case SILENT -> SwitchMode.SILENT; case INVENTORY -> SwitchMode.INVENTORY; }; }

   private static SwitchMode13[] getSwitchModes() {
      return new SwitchMode13[]{DEFAULT, NONE, NORMAL, SILENT, INVENTORY};
   }
}
