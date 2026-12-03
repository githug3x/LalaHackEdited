package lalahack.util.entity.combat;

import net.minecraft.util.math.BlockPos;
import lalahack.util.entity.world.AutoCevMode;
public class AutoCevTarget {
   private final BlockPos blockPos;
   private final AutoCevMode autoCevMode;

   public AutoCevTarget(
      BlockPos IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1I, AutoCevMode IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllII1
   ) {
      this.blockPos = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI1I;
      this.autoCevMode = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllII1;
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public AutoCevMode getAutoCevMode() {
      return this.autoCevMode;
   }
}
