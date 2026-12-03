package lalahack.mod.settings.enums.general;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
public class OuterPlacementCandidate {
   public final Direction direction;
   public final Direction oppositeDirection;
   public final BlockPos blockPos;
   public final BlockPos outerPos;

   public OuterPlacementCandidate(Direction dir, Direction dir2, BlockPos pos, BlockPos pos2) {
      this.direction = dir;
      this.oppositeDirection = dir2;
      this.blockPos = pos;
      this.outerPos = pos2;
   }
}
