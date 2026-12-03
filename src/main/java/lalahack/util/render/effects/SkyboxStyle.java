package lalahack.util.render.effects;

public enum SkyboxStyle {
   Cine, Aurora, BlackHole, Dusk, Local, Nebula;
   private static final SkyboxStyle[] skyboxStyleArray = getAllValues();

   private static SkyboxStyle[] getAllValues() {
      return new SkyboxStyle[]{Cine, Aurora, BlackHole, Dusk, Local, Nebula};
   }
}
