package lalahack.mod.settings.enums.combat.rotation.switching.general;

import lalahack.util.types.enums.SwitchMode;

public enum SwitchMode2 {
   DEFAULT, NONE, NORMAL, SILENT, INVENTORY;
   private static final SwitchMode2[] switchMode2Array = getAllValues();

   public SwitchMode toSwitchMode() { return switch (this) { case DEFAULT, NONE -> SwitchMode.NONE; case NORMAL -> SwitchMode.NORMAL; case SILENT -> SwitchMode.SILENT; case INVENTORY -> SwitchMode.INVENTORY; }; }

   private static SwitchMode2[] getAllValues() {
      return new SwitchMode2[]{DEFAULT, NONE, NORMAL, SILENT, INVENTORY};
   }
}
