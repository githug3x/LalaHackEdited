package lalahack.mod.settings.enums.general;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import lalahack.util.misc.game.BlockMaterial2;
public class PendingBlockPlacement {
   private final BlockPos blockPos;
   private final Direction direction;
   private final BlockMaterial2 blockMaterial;

   public PendingBlockPlacement(
      BlockPos IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1l11,
      Direction IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIl,
      BlockMaterial2 IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllllI
   ) {
      this.blockPos = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1l11;
      this.direction = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIl;
      this.blockMaterial = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllllI;
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public Direction getDirection() {
      return this.direction;
   }

   public BlockMaterial2 getBlockMaterial2() {
      return this.blockMaterial;
   }
}
