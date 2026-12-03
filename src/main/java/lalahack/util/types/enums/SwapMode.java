package lalahack.util.types.enums;

public enum SwapMode {
   CLICK_SLOT, OFFHAND_SWAP, PICK;
   private static final SwapMode[] swapModeArray = getSwapModes();

   private static SwapMode[] getSwapModes() {
      return new SwapMode[]{CLICK_SLOT, OFFHAND_SWAP, PICK};
   }
}
