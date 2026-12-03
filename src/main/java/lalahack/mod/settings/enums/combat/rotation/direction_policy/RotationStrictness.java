package lalahack.mod.settings.enums.combat.rotation.direction_policy;

public enum RotationStrictness {
   STRICT, STRONG;
   private static final RotationStrictness[] rotationStrictnessArray = getAllValues();

   private static RotationStrictness[] getAllValues() {
      return new RotationStrictness[]{STRICT, STRONG};
   }
}
