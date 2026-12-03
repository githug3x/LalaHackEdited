package lalahack.util.render.effects;

public enum HaloStyle {
   GALAXY, NEBULA, ECLIPSE, BLACKHOLE, BLACKHOLE2;
   private static final HaloStyle[] haloStyleArray = getValues();

   private static HaloStyle[] getValues() {
      return new HaloStyle[]{GALAXY, NEBULA, ECLIPSE, BLACKHOLE, BLACKHOLE2};
   }
}
