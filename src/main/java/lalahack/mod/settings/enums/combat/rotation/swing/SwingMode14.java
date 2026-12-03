package lalahack.mod.settings.enums.combat.rotation.swing;

public enum SwingMode14 {
   AUTO, MAIN, OFF, PACKET, NONE;
   private static final SwingMode14[] swingMode14Array = getAllModes();

   private static SwingMode14[] getAllModes() {
      return new SwingMode14[]{AUTO, MAIN, OFF, PACKET, NONE};
   }
}
