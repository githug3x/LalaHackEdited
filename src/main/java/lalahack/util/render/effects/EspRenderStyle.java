package lalahack.util.render.effects;

public enum EspRenderStyle {
   COLOR, TEXTURE, SHADER, New;
   private static final EspRenderStyle[] espRenderStyleArray = getAllValues();

   private static EspRenderStyle[] getAllValues() {
      return new EspRenderStyle[]{COLOR, TEXTURE, SHADER, New};
   }
}
