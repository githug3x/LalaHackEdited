package lalahack.util.render.cache;

public enum SizeMode {
   SMALL(8.0F), NORMAL(9.0F), LARGE(11.0F), CUSTOM(-1.0F);
   private final float amount;
   private static final SizeMode[] sizeModeArray = getAllValues();

   private SizeMode(float value) {
      this.amount = value;
   }

   public float resolveSize(float value) {
      return this == CUSTOM ? value : this.amount;
   }

   private static SizeMode[] getAllValues() {
      return new SizeMode[]{SMALL, NORMAL, LARGE, CUSTOM};
   }
}
