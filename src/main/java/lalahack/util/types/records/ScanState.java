package lalahack.util.types.records;

public enum ScanState {
   NONE, WAITING_SCAN, SCANNED, SUCCESS, EXPIRED, FAILED;
   private static final ScanState[] scanStateArray = getScanStates();

   private static ScanState[] getScanStates() {
      return new ScanState[]{NONE, WAITING_SCAN, SCANNED, SUCCESS, EXPIRED, FAILED};
   }
}
