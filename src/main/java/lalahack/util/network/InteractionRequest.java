package lalahack.util.network;

import lalahack.util.types.enums.SwitchMode;

public class InteractionRequest {
   public final int countValue;
   public final int targetScreenSlot;
   public final boolean flagValue;
   final SwitchMode switchMode;
   public final Object objectValue;

   public InteractionRequest(int index, int index2, boolean flag, SwitchMode switchMode2, Object object) {
      this.countValue = index;
      this.targetScreenSlot = index2;
      this.flagValue = flag;
      this.switchMode = switchMode2;
      this.objectValue = object;
   }
}
