package lalahack.util.domain.common.visual_state;

import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import lalahack.mod.modules.client.MapDrawerModule;
public enum LhDyeColor {
   WHITE(Blocks.WHITE_TERRACOTTA, 209, 178, 161), ORANGE(Blocks.ORANGE_TERRACOTTA, 161, 83, 37), MAGENTA(Blocks.MAGENTA_TERRACOTTA, 149, 88, 108), LIGHT_BLUE(Blocks.LIGHT_BLUE_TERRACOTTA, 113, 108, 137), YELLOW(Blocks.YELLOW_TERRACOTTA, 186, 133, 35), LIME(Blocks.LIME_TERRACOTTA, 103, 117, 52), PINK(Blocks.PINK_TERRACOTTA, 161, 78, 78), GRAY(Blocks.GRAY_TERRACOTTA, 57, 42, 36), LIGHT_GRAY(Blocks.LIGHT_GRAY_TERRACOTTA, 135, 106, 97), CYAN(Blocks.CYAN_TERRACOTTA, 86, 91, 91), PURPLE(Blocks.PURPLE_TERRACOTTA, 122, 69, 85), BLUE(Blocks.BLUE_TERRACOTTA, 74, 59, 91), BROWN(Blocks.BROWN_TERRACOTTA, 77, 51, 35), GREEN(Blocks.GREEN_TERRACOTTA, 76, 83, 42), RED(Blocks.RED_TERRACOTTA, 142, 60, 46), BLACK(Blocks.BLACK_TERRACOTTA, 37, 22, 16);
   public final Block terracottaBlock;
   public final int countValue;
   public final int greenChannel;
   public final int blueChannel;
   public final double ratio;
   public final double labA;
   public final double labB;
   private static final LhDyeColor[] lhDyeColorArray = getValues();

   private LhDyeColor(Block block, int index, int index2, int index3) {
      this.terracottaBlock = block;
      this.countValue = index;
      this.greenChannel = index2;
      this.blueChannel = index3;
      double[] values = MapDrawerModule.srgbToLinear(index, index2, index3);
      this.ratio = values[0];
      this.labA = values[1];
      this.labB = values[2];
   }

   private static LhDyeColor[] getValues() {
      return new LhDyeColor[]{WHITE, ORANGE, MAGENTA, LIGHT_BLUE, YELLOW, LIME, PINK, GRAY, LIGHT_GRAY, CYAN, PURPLE, BLUE, BROWN, GREEN, RED, BLACK};
   }
}
