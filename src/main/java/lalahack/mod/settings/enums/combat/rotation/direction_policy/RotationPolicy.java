package lalahack.mod.settings.enums.combat.rotation.direction_policy;

public enum RotationPolicy {
   VANILLA, STRICT, CUSTOM, IGNORE;
   private static final RotationPolicy[] rotationPolicyArray = getPolicies();

   private static RotationPolicy[] getPolicies() {
      return new RotationPolicy[]{VANILLA, STRICT, CUSTOM, IGNORE};
   }
}
