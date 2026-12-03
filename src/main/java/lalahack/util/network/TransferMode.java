package lalahack.util.network;

public enum TransferMode {
   QuickMove, ClickSlot;
   private static final TransferMode[] transferModeArray = getAllValues();

   private static TransferMode[] getAllValues() {
      return new TransferMode[]{QuickMove, ClickSlot};
   }
}
