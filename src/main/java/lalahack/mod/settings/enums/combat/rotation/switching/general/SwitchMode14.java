package lalahack.mod.settings.enums.combat.rotation.switching.general;

import lalahack.util.types.enums.SwitchMode;

public enum SwitchMode14 {
   DEFAULT, NONE, NORMAL, SILENT, INVENTORY;
   private static final SwitchMode14[] switchMode14Array = getAllModes();

   public SwitchMode toSwitchMode() { return switch (this) { case DEFAULT, NONE -> SwitchMode.NONE; case NORMAL -> SwitchMode.NORMAL; case SILENT -> SwitchMode.SILENT; case INVENTORY -> SwitchMode.INVENTORY; }; }

   private static SwitchMode14[] getAllModes() {
      return new SwitchMode14[]{DEFAULT, NONE, NORMAL, SILENT, INVENTORY};
   }
}
