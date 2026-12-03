package lalahack.mod.settings.enums.combat.rotation.switching.general;

public enum SwitchMode4 {
   DEFAULT, NONE, NORMAL, SILENT, INVENTORY;
   private static final SwitchMode4[] switchMode4Array = getSwitchModes();

   private static SwitchMode4[] getSwitchModes() {
      return new SwitchMode4[]{DEFAULT, NONE, NORMAL, SILENT, INVENTORY};
   }
}
