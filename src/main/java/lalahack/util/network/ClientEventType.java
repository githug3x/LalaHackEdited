package lalahack.util.network;

public enum ClientEventType {
   TOGGLE_MODULE, SETTING_UPDATE;
   private static final ClientEventType[] clientEventTypeArray = getValues();

   private static ClientEventType[] getValues() {
      return new ClientEventType[]{TOGGLE_MODULE, SETTING_UPDATE};
   }
}
