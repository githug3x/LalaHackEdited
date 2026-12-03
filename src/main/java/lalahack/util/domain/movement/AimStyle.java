package lalahack.util.domain.movement;

public enum AimStyle {
   Legit, Rage, Directional;
   private static final AimStyle[] aimStyleArray = getAllValues();

   private static AimStyle[] getAllValues() {
      return new AimStyle[]{Legit, Rage, Directional};
   }
}
