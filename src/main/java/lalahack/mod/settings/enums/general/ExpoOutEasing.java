package lalahack.mod.settings.enums.general;

public class ExpoOutEasing {
   double ease(double value) {
      return value >= 1.0 ? 1.0 : 1.0 - Math.pow(2.0, -10.0 * value);
   }
}
