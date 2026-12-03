package lalahack.util.entity.combat;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
public class EntityHitboxSnapshot {
   private final LivingEntity livingEntity;
   private final Box box;

   public EntityHitboxSnapshot(
      LivingEntity IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll11I, Box IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI11l
   ) {
      this.livingEntity = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll11I;
      this.box = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI11l;
   }

   public LivingEntity getLivingEntity() {
      return this.livingEntity;
   }

   public Box getBox() {
      return this.box;
   }
}
