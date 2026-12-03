package lalahack.mod.settings.enums.combat.rotation.swing;

public enum SwingMode10 {
   AUTO, MAIN, OFF, PACKET, NONE;
   private static final SwingMode10[] swingMode10Array = buildValuesArray();

   private static SwingMode10[] buildValuesArray() {
      return new SwingMode10[]{AUTO, MAIN, OFF, PACKET, NONE};
   }
}
