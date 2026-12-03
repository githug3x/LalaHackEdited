package lalahack.util.render.cache;

public enum LineStyle {
   Dot, Line;
   private static final LineStyle[] lineStyleArray = buildValuesArray();

   private static LineStyle[] buildValuesArray() {
      return new LineStyle[]{Dot, Line};
   }
}
