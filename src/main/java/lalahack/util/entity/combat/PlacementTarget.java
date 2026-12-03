package lalahack.util.entity.combat;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
public class PlacementTarget {
   private final BlockPos blockPos;
   private final Direction direction;

   public PlacementTarget(
      BlockPos IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1II1I, Direction IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllllIl
   ) {
      this.blockPos = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1II1I;
      this.direction = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllllIl;
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public Direction getDirection() {
      return this.direction;
   }
}
