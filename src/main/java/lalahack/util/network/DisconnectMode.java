package lalahack.util.network;

public enum DisconnectMode {
   SMART, INVALID, TROLL_HACK, TO_VOID, CUI_CAN, TO_VOID_2, NORMAL, ROTATION, FLY, GLIDE;
   private static final DisconnectMode[] disconnectModeArray = getAllValues();

   private static DisconnectMode[] getAllValues() {
      return new DisconnectMode[]{SMART, INVALID, TROLL_HACK, TO_VOID, CUI_CAN, TO_VOID_2, NORMAL, ROTATION, FLY, GLIDE};
   }
}
