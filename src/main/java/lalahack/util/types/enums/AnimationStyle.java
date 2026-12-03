package lalahack.util.types.enums;

public enum AnimationStyle {
   Vanilla, Smooth, Custom;
   private static final AnimationStyle[] animationStyleArray = getAllValues();

   private static AnimationStyle[] getAllValues() {
      return new AnimationStyle[]{Vanilla, Smooth, Custom};
   }
}
