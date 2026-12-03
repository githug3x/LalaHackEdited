package lalahack.util.domain.world;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
public class PendingPlacementEntry {
   public final Direction direction;
   public final BlockPos blockPos;
   public long timeValue;

   public PendingPlacementEntry(Direction dir, BlockPos pos) {
      this.direction = dir;
      this.blockPos = pos;
      this.timeValue = System.currentTimeMillis();
   }
}
