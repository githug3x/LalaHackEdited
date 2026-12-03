package lalahack.mod.settings.enums.combat.rotation.switching.general;

import lalahack.util.types.enums.SwitchMode;

public enum SwitchMode17 {
   DEFAULT, NONE, NORMAL, SILENT, INVENTORY;
   private static final SwitchMode17[] switchMode17Array = getValues();

   public SwitchMode toSwitchMode() { return switch (this) { case DEFAULT, NONE -> SwitchMode.NONE; case NORMAL -> SwitchMode.NORMAL; case SILENT -> SwitchMode.SILENT; case INVENTORY -> SwitchMode.INVENTORY; }; }

   private static SwitchMode17[] getValues() {
      return new SwitchMode17[]{DEFAULT, NONE, NORMAL, SILENT, INVENTORY};
   }
}
