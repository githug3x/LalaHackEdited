package lalahack.mod.settings.enums.combat.rotation.swing;

public enum SwingType2 {
   NORMAL, PACKET;
   private static final SwingType2[] swingType2Array = getAllValues();

   private static SwingType2[] getAllValues() {
      return new SwingType2[]{NORMAL, PACKET};
   }
}
