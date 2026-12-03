package lalahack.util.types.enums;

public final class SwitchResult {
   public static final SwitchResult constantValue = new SwitchResult(null, false);
   public static final SwitchResult notSwitched = new SwitchResult(null, false);
   public final Object objectValue;
   public final boolean flagValue;

   public SwitchResult(Object object, boolean flag) {
      this.objectValue = object;
      this.flagValue = flag;
   }

   public boolean isSuccess() {
      return this != constantValue;
   }
}
