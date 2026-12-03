package lalahack.util.misc.support;

public class SmoothedFloat {
   private float amount;
   private float currentValue;

   public SmoothedFloat() {
   }

   public void setAmount2(float value) {
      this.currentValue = value;
   }

   public void setAmount(float value) {
      this.amount = value;
   }

   public float getAmount2() {
      return this.currentValue;
   }

   public void update(float value, float value2) {
      if (!(value2 <= 0.0F)) {
         float value3 = 1.0F - (float)Math.exp((double)(-value * value2));
         float value4 = this.currentValue + (this.amount - this.currentValue) * value3;
         if (Math.abs(this.amount - value4) < 1.0E-4F) {
            value4 = this.amount;
         }

         this.currentValue = value4;
      }
   }
}
