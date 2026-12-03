package lalahack.util.entity.world;

public enum HoleRenderStyle {
   Glow, Flat, BlockHole, BlockFloor;
   private static final HoleRenderStyle[] holeRenderStyleArray = getRenderStyles();

   private static HoleRenderStyle[] getRenderStyles() {
      return new HoleRenderStyle[]{Glow, Flat, BlockHole, BlockFloor};
   }
}
