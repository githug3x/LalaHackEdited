package lalahack.util.render.effects;

public enum ParticleStyle {
   OFF, SNOWFLAKE, STARS, HEARTS, DOLLARS, BLOOM;
   private static final ParticleStyle[] particleStyleArray = getAllValues();

   private static ParticleStyle[] getAllValues() {
      return new ParticleStyle[]{OFF, SNOWFLAKE, STARS, HEARTS, DOLLARS, BLOOM};
   }
}
