package lalahack.util.misc.game;

import net.minecraft.util.math.BlockPos;
public class WitherStructurePositions {
   public final BlockPos blockPos;
   public final BlockPos centerSoulSand;
   public final BlockPos sideASoulSand;
   public final BlockPos sideBSoulSand;
   public final BlockPos centerSkull;
   public final BlockPos sideASkull;
   public final BlockPos sideBSkull;

   public WitherStructurePositions(BlockPos pos, BlockPos pos2, BlockPos pos3, BlockPos pos4, BlockPos pos5, BlockPos pos6, BlockPos pos7) {
      this.blockPos = pos;
      this.centerSoulSand = pos2;
      this.sideASoulSand = pos3;
      this.sideBSoulSand = pos4;
      this.centerSkull = pos5;
      this.sideASkull = pos6;
      this.sideBSkull = pos7;
   }
}
