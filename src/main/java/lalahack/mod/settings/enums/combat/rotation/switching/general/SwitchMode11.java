package lalahack.mod.settings.enums.combat.rotation.switching.general;

import lalahack.util.types.enums.SwitchMode;

public enum SwitchMode11 {
   DEFAULT, NONE, NORMAL, SILENT, INVENTORY;
   private static final SwitchMode11[] switchMode11Array = getValues();

   public SwitchMode toSwitchMode() { return switch (this) { case DEFAULT, NONE -> SwitchMode.NONE; case NORMAL -> SwitchMode.NORMAL; case SILENT -> SwitchMode.SILENT; case INVENTORY -> SwitchMode.INVENTORY; }; }

   private static SwitchMode11[] getValues() {
      return new SwitchMode11[]{DEFAULT, NONE, NORMAL, SILENT, INVENTORY};
   }
}
