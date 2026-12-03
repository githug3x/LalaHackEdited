package lalahack.util.misc.game;

public enum BlockPalette {
   WOOL, TERRACOTTA;
   private static final BlockPalette[] blockPaletteArray = getAllValues();

   private static BlockPalette[] getAllValues() {
      return new BlockPalette[]{WOOL, TERRACOTTA};
   }
}
