package lalahack.util.types.enums;

public enum VanillaMode {
   VANILLA, NORMAL;
   private static final VanillaMode[] vanillaModeArray = buildValuesArray();

   private static VanillaMode[] buildValuesArray() {
      return new VanillaMode[]{VANILLA, NORMAL};
   }
}
