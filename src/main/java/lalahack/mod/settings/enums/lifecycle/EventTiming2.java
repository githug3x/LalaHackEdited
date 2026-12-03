package lalahack.mod.settings.enums.lifecycle;

public enum EventTiming2 {
   ALL, PRE, POST;
   private static final EventTiming2[] eventTiming2Array = buildValuesArray();

   private static EventTiming2[] buildValuesArray() {
      return new EventTiming2[]{ALL, PRE, POST};
   }
}
