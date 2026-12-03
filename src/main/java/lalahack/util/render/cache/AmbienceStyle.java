package lalahack.util.render.cache;

public enum AmbienceStyle {
   Sleep, Alpha, Lightning;
   private static final AmbienceStyle[] ambienceStyleArray = getAmbienceStyles();

   private static AmbienceStyle[] getAmbienceStyles() {
      return new AmbienceStyle[]{Sleep, Alpha, Lightning};
   }
}
