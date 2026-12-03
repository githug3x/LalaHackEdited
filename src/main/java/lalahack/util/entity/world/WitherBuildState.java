package lalahack.util.entity.world;

public enum WitherBuildState {
   IDLE, BUILDING_BODY, BUILDING_HEADS, WAITING_FOR_WITHER;
   private static final WitherBuildState[] witherBuildStateArray = getBuildStates();

   private static WitherBuildState[] getBuildStates() {
      return new WitherBuildState[]{IDLE, BUILDING_BODY, BUILDING_HEADS, WAITING_FOR_WITHER};
   }
}
