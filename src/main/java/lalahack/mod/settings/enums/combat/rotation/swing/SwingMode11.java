package lalahack.mod.settings.enums.combat.rotation.swing;

public enum SwingMode11 {
   AUTO, MAIN, OFF, PACKET, NONE;
   private static final SwingMode11[] swingMode11Array = getValues();

   private static SwingMode11[] getValues() {
      return new SwingMode11[]{AUTO, MAIN, OFF, PACKET, NONE};
   }
}
