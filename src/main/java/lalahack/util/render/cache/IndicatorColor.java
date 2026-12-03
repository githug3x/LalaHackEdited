package lalahack.util.render.cache;

public enum IndicatorColor {
   RED("!"), GREEN(">");
   private final String label;
   private static final IndicatorColor[] indicatorColorArray = getAllValues();

   private IndicatorColor(String text) {
      this.label = text;
   }

   public String getLabel() {
      return this.label;
   }

   private static IndicatorColor[] getAllValues() {
      return new IndicatorColor[]{RED, GREEN};
   }
}
