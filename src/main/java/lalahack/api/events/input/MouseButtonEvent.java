package lalahack.api.events.input;

import lalahack.api.events.base.Event;

public class MouseButtonEvent extends Event {
   private final int countValue;
   private final int button;

   public MouseButtonEvent(int index, int index2) {
      this.countValue = index;
      this.button = index2;
   }

   public int getCountValue() {
      return this.countValue;
   }

   public int getCountValue2() {
      return this.button;
   }
}
