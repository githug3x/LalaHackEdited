package lalahack.mod.settings.enums.player;

public enum EnchantKind {
   BLAST, PROTECTION;
   private static final EnchantKind[] enchantKindArray = getValues();

   private static EnchantKind[] getValues() {
      return new EnchantKind[]{BLAST, PROTECTION};
   }
}
