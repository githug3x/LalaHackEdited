package lalahack.mod.settings.enums.combat.rotation.swing;

public enum SwingMode13 {
   AUTO, MAIN, OFF, PACKET, NONE;
   private static final SwingMode13[] swingMode13Array = getSwingModes();

   private static SwingMode13[] getSwingModes() {
      return new SwingMode13[]{AUTO, MAIN, OFF, PACKET, NONE};
   }
}
