package lalahack.util.misc.support;

public enum SwingMode {
   AUTO, MAIN, OFF, PACKET, NONE;
   private static final SwingMode[] swingModeArray = getAllModes();

   private static SwingMode[] getAllModes() {
      return new SwingMode[]{AUTO, MAIN, OFF, PACKET, NONE};
   }
}
