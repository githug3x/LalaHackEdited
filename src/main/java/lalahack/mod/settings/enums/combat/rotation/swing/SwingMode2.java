package lalahack.mod.settings.enums.combat.rotation.swing;

public enum SwingMode2 {
   AUTO, MAIN, OFF, PACKET, NONE;
   private static final SwingMode2[] swingMode2Array = buildValuesArray();

   private static SwingMode2[] buildValuesArray() {
      return new SwingMode2[]{AUTO, MAIN, OFF, PACKET, NONE};
   }
}
