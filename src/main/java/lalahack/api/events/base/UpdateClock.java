package lalahack.api.events.base;

public enum UpdateClock {
   TICK, FRAME;
   private static final UpdateClock[] updateClockArray = getClocks();

   private static UpdateClock[] getClocks() {
      return new UpdateClock[]{TICK, FRAME};
   }
}
