package lalahack.util.misc.support;

public enum SwingType {
   NORMAL, PACKET;
   private static final SwingType[] swingTypeArray = getAllValues();

   private static SwingType[] getAllValues() {
      return new SwingType[]{NORMAL, PACKET};
   }
}
