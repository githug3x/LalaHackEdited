package lalahack.util.render.effects;

public enum HaloAnimation {
   CENTER, GROW, UP, DOWN, OSCILLATION, NONE;
   private static final HaloAnimation[] haloAnimationArray = buildValuesArray();

   private static HaloAnimation[] buildValuesArray() {
      return new HaloAnimation[]{CENTER, GROW, UP, DOWN, OSCILLATION, NONE};
   }
}
