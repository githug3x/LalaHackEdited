package lalahack.mod.settings.enums.player;

public enum EnchantKind2 {
   PROTECTION, BLAST_PROTECTION, NONE;
   private static final EnchantKind2[] enchantKind2Array = getAllValues();

   private static EnchantKind2[] getAllValues() {
      return new EnchantKind2[]{PROTECTION, BLAST_PROTECTION, NONE};
   }
}
