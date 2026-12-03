package lalahack.mod.settings.enums.combat.rotation.switching.general;

import lalahack.util.types.enums.SwitchMode;

public enum SwitchMode5 {
   DEFAULT, NONE, NORMAL, SILENT, INVENTORY;
   private static final SwitchMode5[] switchMode5Array = getAllModes();

   public SwitchMode toSwitchMode() { return switch (this) { case DEFAULT, NONE -> SwitchMode.NONE; case NORMAL -> SwitchMode.NORMAL; case SILENT -> SwitchMode.SILENT; case INVENTORY -> SwitchMode.INVENTORY; }; }

   private static SwitchMode5[] getAllModes() {
      return new SwitchMode5[]{DEFAULT, NONE, NORMAL, SILENT, INVENTORY};
   }
}
