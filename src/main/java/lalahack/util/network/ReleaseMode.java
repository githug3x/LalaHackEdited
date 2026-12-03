package lalahack.util.network;

public enum ReleaseMode {
   MANUAL, PULSE, SLOW_RELEASE;
   private static final ReleaseMode[] releaseModeArray = getValues();

   private static ReleaseMode[] getValues() {
      return new ReleaseMode[]{MANUAL, PULSE, SLOW_RELEASE};
   }
}
