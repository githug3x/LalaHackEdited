package lalahack.util.types.enums;

public enum GroundMode {
   Default, Height;
   private static final GroundMode[] groundModeArray = getValues();

   private static GroundMode[] getValues() {
      return new GroundMode[]{Default, Height};
   }
}
