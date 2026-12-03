package lalahack.util.render.cache;

public enum ColorMode {
   NORMAL, RAINBOW, ASTOLFO, FADE, DOUBLE;
   private static final ColorMode[] colorModeArray = getAllModes();

   private static ColorMode[] getAllModes() {
      return new ColorMode[]{NORMAL, RAINBOW, ASTOLFO, FADE, DOUBLE};
   }
}
