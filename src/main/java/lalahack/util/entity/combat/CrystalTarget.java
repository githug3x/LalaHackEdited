package lalahack.util.entity.combat;

import net.minecraft.entity.LivingEntity;
public class CrystalTarget {
   private final LivingEntity livingEntity;
   private final float amount;

   public CrystalTarget(
      LivingEntity IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1lI, float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1l1
   ) {
      this.livingEntity = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1lI;
      this.amount = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1l1;
   }

   public LivingEntity getLivingEntity() {
      return this.livingEntity;
   }

   public float getAmount() {
      return this.amount;
   }
}
