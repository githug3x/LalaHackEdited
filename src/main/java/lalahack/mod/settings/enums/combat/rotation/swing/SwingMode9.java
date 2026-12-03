package lalahack.mod.settings.enums.combat.rotation.swing;

public enum SwingMode9 {
   AUTO, MAIN, OFF, PACKET, NONE;
   private static final SwingMode9[] swingMode9Array = getValues();

   private static SwingMode9[] getValues() {
      return new SwingMode9[]{AUTO, MAIN, OFF, PACKET, NONE};
   }
}
