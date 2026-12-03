package lalahack.mod.settings.enums.player;

public enum GodModeBypass {
   SEND_OFFSET_PACKET, NCP_ALIGN;
   private static final GodModeBypass[] godModeBypassArray = getAllModes();

   private static GodModeBypass[] getAllModes() {
      return new GodModeBypass[]{SEND_OFFSET_PACKET, NCP_ALIGN};
   }
}
