package lalahack.mod.settings.enums.general;

public class CubicOutEasing {
   double ease(double value) {
      return 1.0 - Math.pow(1.0 - value, 3.0);
   }
}
