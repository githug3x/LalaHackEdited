package lalahack.mod.settings.enums.render;

public enum ColorMode4 {
   Custom, Rainbow;
   private static final ColorMode4[] colorMode4Array = getAllValues();

   private static ColorMode4[] getAllValues() {
      return new ColorMode4[]{Custom, Rainbow};
   }
}
