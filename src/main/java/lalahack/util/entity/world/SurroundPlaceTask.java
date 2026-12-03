package lalahack.util.entity.world;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import lalahack.mod.modules.combat.SurroundModule;
public class SurroundPlaceTask implements Runnable {
   final BlockPos blockPos;
   final Direction direction;
   final BlockPos surroundTargetPos;
   final SurroundModule surroundModule;

   public SurroundPlaceTask(SurroundModule surroundModule2, BlockPos pos, Direction dir, BlockPos pos2) {
      this.surroundModule = surroundModule2;
      this.blockPos = pos;
      this.direction = dir;
      this.surroundTargetPos = pos2;
   }

   @Override
   public void run() {
      try {
         this.surroundModule.placeBlockAt(this.blockPos, this.direction);
      } finally {
         this.surroundModule.pendingPlacements.remove(this.surroundTargetPos);
      }
   }
}
