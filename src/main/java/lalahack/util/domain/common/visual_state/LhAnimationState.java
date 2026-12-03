package lalahack.util.domain.common.visual_state;

public enum LhAnimationState {
   IDLE, RAMPING, DECAYING;
   private static final LhAnimationState[] lhAnimationStateArray = buildValuesArray();

   private static LhAnimationState[] buildValuesArray() {
      return new LhAnimationState[]{IDLE, RAMPING, DECAYING};
   }
}
