package lalahack.util.entity.world;

public enum BlockMaterial {
   OBSIDIAN, ANCHOR, WEB, CONCRETE;
   private static final BlockMaterial[] blockMaterialArray = getAllValues();

   private static BlockMaterial[] getAllValues() {
      return new BlockMaterial[]{OBSIDIAN, ANCHOR, WEB, CONCRETE};
   }
}
