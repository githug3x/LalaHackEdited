package lalahack.mod.settings.enums.general;

public enum EasingFunction {
   LINEAR {
      @Override public double ease(double value) { return value; }
   },
   CUBIC_IN_OUT {
      @Override public double ease(double value) {
         return value < 0.5 ? 4.0 * value * value * value : 1.0 - Math.pow(-2.0 * value + 2.0, 3.0) / 2.0;
      }
   },
   CUBIC_OUT {
      @Override public double ease(double value) { return 1.0 - Math.pow(1.0 - value, 3.0); }
   },
   EXPO_OUT {
      @Override public double ease(double value) {
         return value >= 1.0 ? 1.0 : 1.0 - Math.pow(2.0, -10.0 * value);
      }
   };

   public abstract double ease(double amount);

   private static EasingFunction[] getAllValues() {
      return new EasingFunction[]{LINEAR, CUBIC_IN_OUT, CUBIC_OUT, EXPO_OUT};
   }
}
