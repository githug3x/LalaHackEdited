package lalahack.mod.settings.enums.combat.rotation.swing;

public enum SwingMode12 {
   AUTO, MAIN, OFF, PACKET, NONE;
   private static final SwingMode12[] swingMode12Array = getAllValues();

   private static SwingMode12[] getAllValues() {
      return new SwingMode12[]{AUTO, MAIN, OFF, PACKET, NONE};
   }
}
