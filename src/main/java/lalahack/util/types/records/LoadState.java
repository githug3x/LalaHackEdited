package lalahack.util.types.records;

public enum LoadState {
   IDLE, LOADING, SUCCESS, FAILED;
   private static final LoadState[] loadStateArray = getValues();

   private static LoadState[] getValues() {
      return new LoadState[]{IDLE, LOADING, SUCCESS, FAILED};
   }
}
