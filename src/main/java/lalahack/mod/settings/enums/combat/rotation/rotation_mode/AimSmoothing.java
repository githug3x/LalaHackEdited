package lalahack.mod.settings.enums.combat.rotation.rotation_mode;

public enum AimSmoothing {
   SNAP, SMOOTH;
   private static final AimSmoothing[] aimSmoothingArray = buildValuesArray();

   private static AimSmoothing[] buildValuesArray() {
      return new AimSmoothing[]{SNAP, SMOOTH};
   }
}
