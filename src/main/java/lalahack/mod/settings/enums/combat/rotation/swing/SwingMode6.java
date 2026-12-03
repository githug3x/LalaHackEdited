package lalahack.mod.settings.enums.combat.rotation.swing;

public enum SwingMode6 {
   AUTO, MAIN, OFF, PACKET, NONE;
   private static final SwingMode6[] swingMode6Array = getAllModes();

   private static SwingMode6[] getAllModes() {
      return new SwingMode6[]{AUTO, MAIN, OFF, PACKET, NONE};
   }
}
