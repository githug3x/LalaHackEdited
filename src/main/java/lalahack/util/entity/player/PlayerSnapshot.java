package lalahack.util.entity.player;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
public class PlayerSnapshot {
   private final String label;
   private final Vec3d vec;
   private final Box box;
   private final float amount;
   private final float absorptionAmount;
   private final int countValue;

   private PlayerSnapshot(
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI111I,
      Vec3d IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIIII,
      Box IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllllll,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1IIII,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1IIIl,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIllll
   ) {
      this.label = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI111I;
      this.vec = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIIII;
      this.box = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllllll;
      this.amount = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1IIII;
      this.absorptionAmount = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1IIIl;
      this.countValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIllll;
   }

   public static PlayerSnapshot capturePlayer(PlayerEntity player) {
      int index = lalahack.LaLaHack.combatStats == null ? 0 : lalahack.LaLaHack.combatStats.getKillCount(player);
      return new PlayerSnapshot(player.getGameProfile().name(), player.getEntityPos(), player.getBoundingBox(), player.getHealth(), player.getAbsorptionAmount(), index);
   }

   public String getLabel() {
      return this.label;
   }

   public Vec3d getVec() {
      return this.vec;
   }

   public Box getBox() {
      return this.box;
   }

   public float getAmount() {
      return this.amount;
   }

   public float getAmount2() {
      return this.absorptionAmount;
   }

   public int getCountValue() {
      return this.countValue;
   }
}
