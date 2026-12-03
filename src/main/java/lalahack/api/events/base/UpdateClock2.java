package lalahack.api.events.base;

public enum UpdateClock2 {
   TICK, FRAME;
   private static final UpdateClock2[] updateClock2Array = getAllClocks();

   private static UpdateClock2[] getAllClocks() {
      return new UpdateClock2[]{TICK, FRAME};
   }
}
