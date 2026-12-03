package lalahack.util.network;

public enum ProtocolStyle {
   LEGACY, MODERN;
   private static final ProtocolStyle[] protocolStyleArray = buildValuesArray();

   private static ProtocolStyle[] buildValuesArray() {
      return new ProtocolStyle[]{LEGACY, MODERN};
   }
}
