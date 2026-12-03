package lalahack.mod.settings.enums.combat.rotation.swing;

public enum SwingMode15 {
   AUTO, MAIN, OFF, PACKET, NONE;
   private static final SwingMode15[] swingMode15Array = getAllValues();

   private static SwingMode15[] getAllValues() {
      return new SwingMode15[]{AUTO, MAIN, OFF, PACKET, NONE};
   }
}
