package lalahack.mod.settings.enums.render;

public enum EspMode2 {
   KILL, VISIBILITY, BOTH;
   private static final EspMode2[] espMode2Array = getEspModes();

   private static EspMode2[] getEspModes() {
      return new EspMode2[]{KILL, VISIBILITY, BOTH};
   }
}
