package lalahack.mod.settings.enums.render;

public enum ColorMode3 {
   NORMAL, RAINBOW, FADE, DOUBLE;
   private static final ColorMode3[] colorMode3Array = getValues();

   private static ColorMode3[] getValues() {
      return new ColorMode3[]{NORMAL, RAINBOW, FADE, DOUBLE};
   }
}
