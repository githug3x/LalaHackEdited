package lalahack.mod.settings.enums.combat.rotation.switching.general;

import lalahack.util.types.enums.SwitchMode;

public enum SwitchMode15 {
   DEFAULT, NONE, NORMAL, SILENT, INVENTORY;
   private static final SwitchMode15[] switchMode15Array = getAllSwitchModes2();

   public SwitchMode toSwitchMode() { return switch (this) { case DEFAULT, NONE -> SwitchMode.NONE; case NORMAL -> SwitchMode.NORMAL; case SILENT -> SwitchMode.SILENT; case INVENTORY -> SwitchMode.INVENTORY; }; }

   private static SwitchMode15[] getAllSwitchModes2() {
      return new SwitchMode15[]{DEFAULT, NONE, NORMAL, SILENT, INVENTORY};
   }
}
