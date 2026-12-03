package lalahack.mod.settings.enums.combat.rotation.direction_policy;

public enum RotationSource {
   MouseFollow, Fixed;
   private static final RotationSource[] rotationSourceArray = getAllSources();

   private static RotationSource[] getAllSources() {
      return new RotationSource[]{MouseFollow, Fixed};
   }
}
