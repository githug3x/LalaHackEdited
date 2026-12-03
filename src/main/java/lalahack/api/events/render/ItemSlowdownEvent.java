package lalahack.api.events.render;

import lalahack.api.events.base.Event;

public class ItemSlowdownEvent extends Event {
   private float amount;

   public ItemSlowdownEvent(float value) {
      this.amount = value;
   }

   public float getAmount() {
      return this.amount;
   }

   public void setAmount(float value) {
      this.amount = value;
   }
}
