package lalahack.util.misc.support;

public enum SilentMode {
   SILENT, NONE;
   private static final SilentMode[] silentModeArray = getAllValues();

   private static SilentMode[] getAllValues() {
      return new SilentMode[]{SILENT, NONE};
   }
}
