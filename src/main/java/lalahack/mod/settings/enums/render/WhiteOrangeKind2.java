package lalahack.mod.settings.enums.render;

import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import lalahack.mod.modules.client.MapDrawerModule;
public enum WhiteOrangeKind2 {
   WHITE(Blocks.WHITE_WOOL, 233, 233, 233), ORANGE(Blocks.ORANGE_WOOL, 240, 118, 19), MAGENTA(Blocks.MAGENTA_WOOL, 189, 68, 179), LIGHT_BLUE(Blocks.LIGHT_BLUE_WOOL, 58, 175, 217), YELLOW(Blocks.YELLOW_WOOL, 248, 197, 39), LIME(Blocks.LIME_WOOL, 112, 185, 25), PINK(Blocks.PINK_WOOL, 237, 141, 172), GRAY(Blocks.GRAY_WOOL, 62, 68, 71), LIGHT_GRAY(Blocks.LIGHT_GRAY_WOOL, 142, 142, 134), CYAN(Blocks.CYAN_WOOL, 21, 137, 145), PURPLE(Blocks.PURPLE_WOOL, 121, 42, 172), BLUE(Blocks.BLUE_WOOL, 53, 57, 157), BROWN(Blocks.BROWN_WOOL, 114, 71, 40), GREEN(Blocks.GREEN_WOOL, 84, 109, 27), RED(Blocks.RED_WOOL, 161, 39, 34), BLACK(Blocks.BLACK_WOOL, 20, 21, 25);
   public final Block woolBlock;
   public final int countValue;
   public final int green;
   public final int blue;
   public final double ratio;
   public final double linearGreen;
   public final double linearBlue;
   private static final WhiteOrangeKind2[] whiteOrangeKind2Array = getAllValues();

   private WhiteOrangeKind2(Block block, int index, int index2, int index3) {
      this.woolBlock = block;
      this.countValue = index;
      this.green = index2;
      this.blue = index3;
      double[] values = MapDrawerModule.srgbToLinear(index, index2, index3);
      this.ratio = values[0];
      this.linearGreen = values[1];
      this.linearBlue = values[2];
   }

   private static WhiteOrangeKind2[] getAllValues() {
      return new WhiteOrangeKind2[]{WHITE, ORANGE, MAGENTA, LIGHT_BLUE, YELLOW, LIME, PINK, GRAY, LIGHT_GRAY, CYAN, PURPLE, BLUE, BROWN, GREEN, RED, BLACK};
   }
}
