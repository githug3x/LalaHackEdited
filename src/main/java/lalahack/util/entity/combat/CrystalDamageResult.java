package lalahack.util.entity.combat;

import net.minecraft.entity.LivingEntity;
public class CrystalDamageResult {
   private final boolean flagValue;
   private final LivingEntity livingEntity;
   private final float amount;
   private final float selfDamage;
   private final boolean lethal;
   public static final CrystalDamageResult constantValue = new CrystalDamageResult(false, null, 0.0F, 0.0F, false);

   public CrystalDamageResult(
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1111,
      LivingEntity IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIII,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllll,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllll1,
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll111I
   ) {
      this.flagValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1111;
      this.livingEntity = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIIII;
      this.amount = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllll;
      this.selfDamage = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllll1;
      this.lethal = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll111I;
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public LivingEntity getLivingEntity() {
      return this.livingEntity;
   }

   public float getAmount() {
      return this.amount;
   }

   public float getAmount2() {
      return this.selfDamage;
   }

   public boolean isFlagValue2() {
      return this.lethal;
   }
}
