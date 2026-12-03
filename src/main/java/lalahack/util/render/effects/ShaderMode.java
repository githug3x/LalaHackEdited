package lalahack.util.render.effects;

public enum ShaderMode {
   COLOR, GRADIENT, TRUCHET, LINES, FLOWERS, SOUP, FLUID, CIRCLE, NEON, TEXTURE, SMOOTH;
   private static final ShaderMode[] shaderModeArray = getAllModes();

   private static ShaderMode[] getAllModes() {
      return new ShaderMode[]{COLOR, GRADIENT, TRUCHET, LINES, FLOWERS, SOUP, FLUID, CIRCLE, NEON, TEXTURE, SMOOTH};
   }
}
