package lalahack.mod.settings.enums.general;

public enum PoseKind {
   STANDING(1), BASE(2), SNEAKING(4), STANDING_BASE(3), STANDING_SNEAKING(5), BASE_SNEAKING(6), ALL(7);
   private final int countValue;
   private static final PoseKind[] poseKindArray = getPoseKinds();

   private PoseKind(int index) {
      this.countValue = index;
   }

   public boolean isSinglePose() {
      return this == STANDING || this == BASE || this == SNEAKING;
   }

   public boolean containsPose(PoseKind poseKind) {
      return (this.countValue & poseKind.countValue) != 0;
   }

   private static PoseKind[] getPoseKinds() {
      return new PoseKind[]{STANDING, BASE, SNEAKING, STANDING_BASE, STANDING_SNEAKING, BASE_SNEAKING, ALL};
   }
}
