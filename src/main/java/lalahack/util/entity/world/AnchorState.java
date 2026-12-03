package lalahack.util.entity.world;

public enum AnchorState {
   CHARGING, PASSING;
   private static final AnchorState[] anchorStateArray = buildValuesArray();

   private static AnchorState[] buildValuesArray() {
      return new AnchorState[]{CHARGING, PASSING};
   }
}
