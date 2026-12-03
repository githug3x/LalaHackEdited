package lalahack.mod.settings.enums.combat.rotation.swing;

public enum SwingMode4 {
   AUTO, MAIN, OFF, PACKET, NONE;
   private static final SwingMode4[] swingMode4Array = getAllValues();

   private static SwingMode4[] getAllValues() {
      return new SwingMode4[]{AUTO, MAIN, OFF, PACKET, NONE};
   }
}
