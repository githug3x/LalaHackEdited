package lalahack.mod.settings.enums.render;

public enum ColorMode2 {
   CUSTOM, RAINBOW, ASTOLFO;
   private static final ColorMode2[] colorMode2Array = buildValuesArray();

   private static ColorMode2[] buildValuesArray() {
      return new ColorMode2[]{CUSTOM, RAINBOW, ASTOLFO};
   }
}
