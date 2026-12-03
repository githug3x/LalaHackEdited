package lalahack.util.types.enums;

public enum SwitchMode {
   NONE, NORMAL, SILENT, INVENTORY, DEFAULT;
   private static final SwitchMode[] switchModeArray = getAllModes();

   private static SwitchMode[] getAllModes() {
      return new SwitchMode[]{NONE, NORMAL, SILENT, INVENTORY, DEFAULT};
   }
}
