package lalahack.mod.settings.enums.general;

public class CubicInOutEasing {
   double ease(double value) {
      return value < 0.5 ? 4.0 * value * value * value : 1.0 - Math.pow(-2.0 * value + 2.0, 3.0) / 2.0;
   }
}
