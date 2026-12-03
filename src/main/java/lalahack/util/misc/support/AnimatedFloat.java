package lalahack.util.misc.support;

import lalahack.mod.settings.enums.general.EasingFunction2;

public final class AnimatedFloat {
   private EasingFunction2 easingFunction;
   private final float amount;
   private float startValue;
   private float targetValue;
   private long timeValue = System.currentTimeMillis();

   public AnimatedFloat(EasingFunction2 easingFunction22, float value) {
      this.easingFunction = easingFunction22;
      this.amount = value;
   }

   public float updateTargetAndGet(float value) {
      float value2 = this.getAnimatedValue();
      if (!Float.isNaN(value) && this.targetValue != value) {
         this.startValue = value2;
         this.targetValue = value;
         this.timeValue = System.currentTimeMillis();
      }

      return value2;
   }

   public float getAnimatedValue() {
      return this.easingFunction.interpolate(EasingFunction2.max(this.timeValue, this.amount), this.startValue, this.targetValue);
   }

   public void setValueImmediate(float value) {
      this.startValue = value;
      this.targetValue = value;
      this.timeValue = System.currentTimeMillis();
   }

   public void setEasingFunction2(EasingFunction2 easingFunction22) {
      this.easingFunction = easingFunction22;
   }
}
