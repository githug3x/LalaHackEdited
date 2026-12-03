package lalahack.mod.settings.enums.combat.rotation.swing;

public enum SwingMode8 {
   AUTO, MAIN, OFF, PACKET, NONE;
   private static final SwingMode8[] swingMode8Array = buildValuesArray();

   private static SwingMode8[] buildValuesArray() {
      return new SwingMode8[]{AUTO, MAIN, OFF, PACKET, NONE};
   }
}
