package lalahack.api.events.render;

import lalahack.api.events.base.Event;

public class JumpCooldownEvent extends Event {
   private int countValue;

   public JumpCooldownEvent(int index) {
      this.countValue = index;
   }

   public int getCountValue() {
      return this.countValue;
   }

   public void setCountValue(int index) {
      this.countValue = index;
   }
}
