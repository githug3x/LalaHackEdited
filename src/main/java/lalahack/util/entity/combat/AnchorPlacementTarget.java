package lalahack.util.entity.combat;

import java.lang.runtime.ObjectMethods;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
public class AnchorPlacementTarget {
   private final PlayerEntity targetPlayer;
   private final BlockPos blockPos;
   private final double ratio;
   private final double selfDamage;

   public AnchorPlacementTarget(
      PlayerEntity IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIII,
      BlockPos IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll111,
      double IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllll,
      double IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllll1
   ) {
      this.targetPlayer = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIII;
      this.blockPos = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll111;
      this.ratio = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllll;
      this.selfDamage = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllll1;
   }

   public final String toString() {
      return "AnchorPlacementTarget[" + "player2=" + this.targetPlayer + ", " + "blockPos=" + this.blockPos + ", " + "ratio=" + this.ratio + ", " + "ratio2=" + this.selfDamage + "]";
   }

   public final int hash() {
      return java.util.Objects.hash(this.targetPlayer, this.blockPos, this.ratio, this.selfDamage);
   }

   public final boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof AnchorPlacementTarget)) {
         return false;
      } else {
         AnchorPlacementTarget o = (AnchorPlacementTarget)object;
         return java.util.Objects.equals(this.targetPlayer, o.targetPlayer)
            && java.util.Objects.equals(this.blockPos, o.blockPos)
            && Double.compare(this.ratio, o.ratio) == 0
            && Double.compare(this.selfDamage, o.selfDamage) == 0;
      }
   }

   public PlayerEntity getPlayer2() {
      return this.targetPlayer;
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public double getRatio() {
      return this.ratio;
   }

   public double getRatio2() {
      return this.selfDamage;
   }
}
