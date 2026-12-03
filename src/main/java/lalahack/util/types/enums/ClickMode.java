package lalahack.util.types.enums;

public enum ClickMode {
   SINGLE, DOUBLE, SMART;
   private static final ClickMode[] clickModeArray = getAllValues();

   private static ClickMode[] getAllValues() {
      return new ClickMode[]{SINGLE, DOUBLE, SMART};
   }
}
