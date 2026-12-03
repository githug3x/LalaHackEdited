package lalahack.mod.settings.enums.player;

public enum SortMetric {
   DAMAGE, RATIO;
   private static final SortMetric[] sortMetricArray = buildValuesArray();

   private static SortMetric[] buildValuesArray() {
      return new SortMetric[]{DAMAGE, RATIO};
   }
}
