package lalahack.util.types.enums;

public enum AnimationMode {
   NONE, FADE, SLIDE;
   private static final AnimationMode[] animationModeArray = getValues();

   private static AnimationMode[] getValues() {
      return new AnimationMode[]{NONE, FADE, SLIDE};
   }
}
