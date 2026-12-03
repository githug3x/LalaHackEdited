package lalahack.mod.settings.enums.lifecycle;

public enum TimerPhase {
   MAIN_START, MAIN_STOP, SECOND_START, SECOND_STOP;
   private static final TimerPhase[] timerPhaseArray = getPhases();

   private static TimerPhase[] getPhases() {
      return new TimerPhase[]{MAIN_START, MAIN_STOP, SECOND_START, SECOND_STOP};
   }
}
