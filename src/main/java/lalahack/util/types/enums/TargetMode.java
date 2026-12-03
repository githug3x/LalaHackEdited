package lalahack.util.types.enums;

public enum TargetMode {
   SINGLE, MULTI;
   private static final TargetMode[] targetModeArray = getAllValues();

   private static TargetMode[] getAllValues() {
      return new TargetMode[]{SINGLE, MULTI};
   }
}
