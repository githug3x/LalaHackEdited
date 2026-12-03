package lalahack.mod.settings.enums.combat.rotation.switching.general;

import lalahack.util.types.enums.SwitchMode;

public enum SwitchMode10 {
   DEFAULT, NONE, NORMAL, SILENT, INVENTORY;
   private static final SwitchMode10[] switchMode10Array = buildValuesArray();

   public SwitchMode toSwitchMode() { return switch (this) { case DEFAULT, NONE -> SwitchMode.NONE; case NORMAL -> SwitchMode.NORMAL; case SILENT -> SwitchMode.SILENT; case INVENTORY -> SwitchMode.INVENTORY; }; }

   private static SwitchMode10[] buildValuesArray() {
      return new SwitchMode10[]{DEFAULT, NONE, NORMAL, SILENT, INVENTORY};
   }
}
