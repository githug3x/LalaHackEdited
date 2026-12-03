package lalahack.mod.gui.hud;

public enum HealthDisplay {
   Health, Percent;
   private static final HealthDisplay[] healthDisplayArray = getValues();

   private static HealthDisplay[] getValues() {
      return new HealthDisplay[]{Health, Percent};
   }
}
