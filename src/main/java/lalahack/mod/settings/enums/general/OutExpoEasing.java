package lalahack.mod.settings.enums.general;

public class OutExpoEasing {
   protected float applyEase(float value) {
      return value >= 1.0F ? 1.0F : 1.0F - (float)Math.pow(2.0, (double)(-10.0F * value));
   }
}
