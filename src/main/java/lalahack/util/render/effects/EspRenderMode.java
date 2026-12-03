package lalahack.util.render.effects;

public enum EspRenderMode {
   TWO_D, WORLD;
   private static final EspRenderMode[] espRenderModeArray = getAllModes();

   private static EspRenderMode[] getAllModes() {
      return new EspRenderMode[]{TWO_D, WORLD};
   }
}
