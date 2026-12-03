package lalahack.mod.settings.enums.combat.combat;

public enum ExplosionKind {
   PISTON, REDSTONE;
   private static final ExplosionKind[] explosionKindArray = buildValuesArray();

   private static ExplosionKind[] buildValuesArray() {
      return new ExplosionKind[]{PISTON, REDSTONE};
   }
}
