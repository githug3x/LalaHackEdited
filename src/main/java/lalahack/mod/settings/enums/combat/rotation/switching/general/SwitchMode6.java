package lalahack.mod.settings.enums.combat.rotation.switching.general;

import lalahack.util.types.enums.SwitchMode;

public enum SwitchMode6 {
   DEFAULT, NONE, NORMAL, SILENT, INVENTORY;
   private static final SwitchMode6[] switchMode6Array = getAllSwitchModes();

   public SwitchMode toSwitchMode() { return switch (this) { case DEFAULT, NONE -> SwitchMode.NONE; case NORMAL -> SwitchMode.NORMAL; case SILENT -> SwitchMode.SILENT; case INVENTORY -> SwitchMode.INVENTORY; }; }

   private static SwitchMode6[] getAllSwitchModes() {
      return new SwitchMode6[]{DEFAULT, NONE, NORMAL, SILENT, INVENTORY};
   }
}
