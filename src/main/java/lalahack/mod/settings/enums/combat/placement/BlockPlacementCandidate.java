package lalahack.mod.settings.enums.combat.placement;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
public class BlockPlacementCandidate {
   public final Direction direction;
   public final Direction secondaryDirection;
   public final BlockPos blockPos;
   public final BlockPos secondaryBlockPos;
   public final boolean flagValue;
   public double ratio;

   public BlockPlacementCandidate(Direction dir, Direction dir2, BlockPos pos, BlockPos pos2, boolean flag) {
      this.direction = dir;
      this.secondaryDirection = dir2;
      this.blockPos = pos;
      this.secondaryBlockPos = pos2;
      this.flagValue = flag;
   }
}
