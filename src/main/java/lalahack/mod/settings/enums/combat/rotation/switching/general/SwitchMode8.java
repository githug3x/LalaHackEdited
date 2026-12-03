package lalahack.mod.settings.enums.combat.rotation.switching.general;

import lalahack.util.types.enums.SwitchMode;

public enum SwitchMode8 {
   DEFAULT, NONE, NORMAL, SILENT, INVENTORY;
   private static final SwitchMode8[] switchMode8Array = getValues();

   public SwitchMode toSwitchMode() { return switch (this) { case DEFAULT, NONE -> SwitchMode.NONE; case NORMAL -> SwitchMode.NORMAL; case SILENT -> SwitchMode.SILENT; case INVENTORY -> SwitchMode.INVENTORY; }; }

   private static SwitchMode8[] getValues() {
      return new SwitchMode8[]{DEFAULT, NONE, NORMAL, SILENT, INVENTORY};
   }
}
