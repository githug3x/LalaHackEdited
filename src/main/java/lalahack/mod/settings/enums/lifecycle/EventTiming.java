package lalahack.mod.settings.enums.lifecycle;

public enum EventTiming {
   ALL, PRE, POST;
   private static final EventTiming[] eventTimingArray = getAllValues();

   private static EventTiming[] getAllValues() {
      return new EventTiming[]{ALL, PRE, POST};
   }
}
