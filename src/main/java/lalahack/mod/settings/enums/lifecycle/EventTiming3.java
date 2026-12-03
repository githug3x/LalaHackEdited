package lalahack.mod.settings.enums.lifecycle;

public enum EventTiming3 {
   ALL, PRE, POST;
   private static final EventTiming3[] eventTiming3Array = getValues();

   private static EventTiming3[] getValues() {
      return new EventTiming3[]{ALL, PRE, POST};
   }
}
