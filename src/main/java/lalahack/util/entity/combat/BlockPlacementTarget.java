package lalahack.util.entity.combat;

import net.minecraft.util.Hand;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
public class BlockPlacementTarget {
   private final BlockPos blockPos;
   private final Block supportBlock;
   private final Direction direction;
   private final Hand hand;

   public BlockPlacementTarget(BlockPos pos, Block block, Direction dir, Hand hand2) {
      this.blockPos = pos;
      this.supportBlock = block;
      this.direction = dir;
      this.hand = hand2;
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public BlockPos getPlacementPos() {
      return this.blockPos.offset(this.direction.getOpposite());
   }

   public Vec3d getPlacementCenter() {
      return Vec3d.ofCenter(this.getPlacementPos())
         .add((double)this.direction.getOffsetX() * 0.5, (double)this.direction.getOffsetY() * 0.5, (double)this.direction.getOffsetZ() * 0.5);
   }

   @Override
   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else {
         return !(object instanceof BlockPlacementTarget blockPlacementTarget) ? false : this.blockPos.equals(blockPlacementTarget.blockPos);
      }
   }

   @Override
   public int hashCode() {
      return this.blockPos.hashCode();
   }
}
