package lalahack.mod.settings.enums.combat.rotation.swing;

public enum SwingMode3 {
   AUTO, MAIN, OFF, PACKET, NONE;
   private static final SwingMode3[] swingMode3Array = getValues();

   private static SwingMode3[] getValues() {
      return new SwingMode3[]{AUTO, MAIN, OFF, PACKET, NONE};
   }
}
