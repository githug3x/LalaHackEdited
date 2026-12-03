package lalahack.util.misc.game;

public enum BlockMaterial2 {
   OBSIDIAN, ANCHOR, WEB, CONCRETE;
   private static final BlockMaterial2[] blockMaterial2Array = getValues();

   private static BlockMaterial2[] getValues() {
      return new BlockMaterial2[]{OBSIDIAN, ANCHOR, WEB, CONCRETE};
   }
}
