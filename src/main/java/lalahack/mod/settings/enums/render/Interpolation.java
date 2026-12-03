package lalahack.mod.settings.enums.render;

public enum Interpolation {
   NONE, CUBIC, EXPO;
   private static final Interpolation[] interpolationArray = buildValuesArray();

   private static Interpolation[] buildValuesArray() {
      return new Interpolation[]{NONE, CUBIC, EXPO};
   }
}
