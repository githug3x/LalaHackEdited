package lalahack.util.entity.world;

public enum RegearState {
   IDLE, PLACING_SHULKER, OPENING_SHULKER, INSIDE_SHULKER, PLACING_ECHEST, OPENING_ECHEST, INSIDE_ECHEST, DONE;
   private static final RegearState[] regearStateArray = getAllValues();

   private static RegearState[] getAllValues() {
      return new RegearState[]{IDLE, PLACING_SHULKER, OPENING_SHULKER, INSIDE_SHULKER, PLACING_ECHEST, OPENING_ECHEST, INSIDE_ECHEST, DONE};
   }
}
