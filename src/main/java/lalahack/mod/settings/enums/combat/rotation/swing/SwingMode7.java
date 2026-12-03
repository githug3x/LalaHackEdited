package lalahack.mod.settings.enums.combat.rotation.swing;

public enum SwingMode7 {
   AUTO, MAIN, OFF, PACKET, NONE;
   private static final SwingMode7[] swingMode7Array = getAllValues();

   private static SwingMode7[] getAllValues() {
      return new SwingMode7[]{AUTO, MAIN, OFF, PACKET, NONE};
   }
}
