package lalahack.mod.settings.enums.combat.rotation.switching.general;

import lalahack.util.types.enums.SwitchMode;

public enum SwitchMode7 {
   DEFAULT, NONE, NORMAL, SILENT, INVENTORY;
   private static final SwitchMode7[] switchMode7Array = buildValuesArray();

   public SwitchMode toSwitchMode() { return switch (this) { case DEFAULT, NONE -> SwitchMode.NONE; case NORMAL -> SwitchMode.NORMAL; case SILENT -> SwitchMode.SILENT; case INVENTORY -> SwitchMode.INVENTORY; }; }

   private static SwitchMode7[] buildValuesArray() {
      return new SwitchMode7[]{DEFAULT, NONE, NORMAL, SILENT, INVENTORY};
   }
}
