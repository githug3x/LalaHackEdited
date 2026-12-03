package lalahack.mod.settings.enums.combat.placement;

public enum HoleKind {
   SAFE, UNSAFE, LONG_SAFE, LONG_UNSAFE, WIDE_SAFE, WIDE_UNSAFE;
   private static final HoleKind[] holeKindArray = getValues();

   private static HoleKind[] getValues() {
      return new HoleKind[]{SAFE, UNSAFE, LONG_SAFE, LONG_UNSAFE, WIDE_SAFE, WIDE_UNSAFE};
   }
}
