package lalahack.util.render.effects;

public enum RenderStyle {
   FILL, FADE;
   private static final RenderStyle[] renderStyleArray = getRenderStyles();

   private static RenderStyle[] getRenderStyles() {
      return new RenderStyle[]{FILL, FADE};
   }
}
