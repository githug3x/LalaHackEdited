package lalahack.mod.settings.enums.combat.rotation.switching.general;

import lalahack.util.types.enums.SwitchMode;

public enum SwitchMode3 {
   DEFAULT, NONE, NORMAL, SILENT, INVENTORY;
   private static final SwitchMode3[] switchMode3Array = getSwitchModes();

   public SwitchMode toSwitchMode() { return switch (this) { case DEFAULT, NONE -> SwitchMode.NONE; case NORMAL -> SwitchMode.NORMAL; case SILENT -> SwitchMode.SILENT; case INVENTORY -> SwitchMode.INVENTORY; }; }

   private static SwitchMode3[] getSwitchModes() {
      return new SwitchMode3[]{DEFAULT, NONE, NORMAL, SILENT, INVENTORY};
   }
}
