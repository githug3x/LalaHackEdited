package lalahack.mod.settings.enums.network;

public enum ProtocolStyle2 {
   LEGACY, MODERN;
   private static final ProtocolStyle2[] protocolStyle2Array = getAllStyles();

   private static ProtocolStyle2[] getAllStyles() {
      return new ProtocolStyle2[]{LEGACY, MODERN};
   }
}
