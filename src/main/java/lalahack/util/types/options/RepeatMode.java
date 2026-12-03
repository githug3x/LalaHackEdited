package lalahack.util.types.options;

public enum RepeatMode {
   QUEUE, LOOP_ONE;
   private static final RepeatMode[] repeatModeArray = getAllValues();

   private static RepeatMode[] getAllValues() {
      return new RepeatMode[]{QUEUE, LOOP_ONE};
   }
}
