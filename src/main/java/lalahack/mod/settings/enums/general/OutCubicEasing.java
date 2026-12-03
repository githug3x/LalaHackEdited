package lalahack.mod.settings.enums.general;

public class OutCubicEasing {
   protected float applyEase(float value) {
      float value2 = 1.0F - value;
      return 1.0F - value2 * value2 * value2;
   }
}
