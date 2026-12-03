package lalahack.util.entity.combat;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
public class ShulkerPlaceTarget {
   private final BlockPos blockPos;
   private final Direction direction;

   public ShulkerPlaceTarget(
      BlockPos IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1I11, Direction IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIII
   ) {
      this.blockPos = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1I11;
      this.direction = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIII;
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public Direction getDirection() {
      return this.direction;
   }
}
