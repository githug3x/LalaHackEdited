package lalahack.mod.settings.enums.general;

public enum EasingFunction2 {
   OUT_CUBIC {
      @Override
      protected float applyEase(float value) {
         float remaining = 1.0F - value;
         return 1.0F - remaining * remaining * remaining;
      }
   },
   OUT_EXPO {
      @Override
      protected float applyEase(float value) {
         return value >= 1.0F ? 1.0F : 1.0F - (float)Math.pow(2.0, (double)(-10.0F * value));
      }
   };

   public float interpolate(float value, float value2, float value3) {
      return value2 + (value3 - value2) * this.easeClamped(value);
   }

   public float easeClamped(float value) {
      if (value <= 0.0F) {
         return 0.0F;
      } else {
         return value >= 1.0F ? 1.0F : this.applyEase(value);
      }
   }

   protected abstract float applyEase(float amount);

   public static float max(long time, float value) {
      return Math.max(0.0F, Math.min(1.0F, (float)(System.currentTimeMillis() - time) / value));
   }

   private static EasingFunction2[] getValues() {
      return new EasingFunction2[]{OUT_CUBIC, OUT_EXPO};
   }
}
