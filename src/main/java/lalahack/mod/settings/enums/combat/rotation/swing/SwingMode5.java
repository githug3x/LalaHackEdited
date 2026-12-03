package lalahack.mod.settings.enums.combat.rotation.swing;

public enum SwingMode5 {
   AUTO, MAIN, OFF, PACKET, NONE;
   private static final SwingMode5[] swingMode5Array = getSwingModes();

   private static SwingMode5[] getSwingModes() {
      return new SwingMode5[]{AUTO, MAIN, OFF, PACKET, NONE};
   }
}
