package lalahack.api.events.input;

import lalahack.api.events.base.Event;

public class KeyPressEvent extends Event {
   private final int countValue;
   private final int action;

   public KeyPressEvent(int index) {
      this(index, 1);
   }

   public KeyPressEvent(int index, int index2) {
      super();
      this.countValue = index;
      this.action = index2;
   }

   public int getCountValue() {
      return this.countValue;
   }

   public int getCountValue2() {
      return this.action;
   }
}
