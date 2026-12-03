package lalahack.mod.settings.enums.combat.rotation.switching.general;

import lalahack.util.types.enums.SwitchMode;

public enum SwitchMode9 {
   DEFAULT, NONE, NORMAL, SILENT, INVENTORY;
   private static final SwitchMode9[] switchMode9Array = getAllValues();

   public SwitchMode toSwitchMode() { return switch (this) { case DEFAULT, NONE -> SwitchMode.NONE; case NORMAL -> SwitchMode.NORMAL; case SILENT -> SwitchMode.SILENT; case INVENTORY -> SwitchMode.INVENTORY; }; }

   private static SwitchMode9[] getAllValues() {
      return new SwitchMode9[]{DEFAULT, NONE, NORMAL, SILENT, INVENTORY};
   }
}
