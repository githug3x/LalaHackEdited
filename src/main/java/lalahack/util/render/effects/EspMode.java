package lalahack.util.render.effects;

public enum EspMode {
   KILL, VISIBILITY, FULL;
   private static final EspMode[] espModeArray = getEspModes();

   private static EspMode[] getEspModes() {
      return new EspMode[]{KILL, VISIBILITY, FULL};
   }
}
