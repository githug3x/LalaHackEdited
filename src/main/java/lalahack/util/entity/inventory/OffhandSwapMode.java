package lalahack.util.entity.inventory;

public enum OffhandSwapMode {
   SWAP, SWITCH;
   private static final OffhandSwapMode[] offhandSwapModeArray = getValues();

   private static OffhandSwapMode[] getValues() {
      return new OffhandSwapMode[]{SWAP, SWITCH};
   }
}
