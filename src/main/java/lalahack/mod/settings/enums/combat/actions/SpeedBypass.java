package lalahack.mod.settings.enums.combat.actions;

public enum SpeedBypass {
   TIMER, MOTION, GRIM;
   private static final SpeedBypass[] speedBypassArray = getAllValues();

   private static SpeedBypass[] getAllValues() {
      return new SpeedBypass[]{TIMER, MOTION, GRIM};
   }
}
