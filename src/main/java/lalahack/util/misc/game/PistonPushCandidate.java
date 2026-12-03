package lalahack.util.misc.game;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.block.entity.PistonBlockEntity;
public class PistonPushCandidate {
   public final BlockPos blockPos;
   public final Direction direction;
   final PistonBlockEntity pistonBlockEntity;

   public PistonPushCandidate(BlockPos pos, Direction dir, PistonBlockEntity pistonBlockEntity2) {
      this.blockPos = pos;
      this.direction = dir;
      this.pistonBlockEntity = pistonBlockEntity2;
   }
}
