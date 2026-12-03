package lalahack.api.events.world;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import lalahack.api.events.base.Event;
public class LookVectorEvent extends Event {
   public final LivingEntity livingEntity;
   public float amount;
   public float pitch;

   public LookVectorEvent(LivingEntity entity, float value, float value2) {
      super();
      this.livingEntity = entity;
      this.amount = value;
      this.pitch = value2;
   }

   public Vec3d computeLookVector() {
      float value = this.pitch * 0.017453292F;
      float value2 = -this.amount * 0.017453292F;
      float value3 = MathHelper.cos((double)value2);
      float value4 = MathHelper.sin((double)value2);
      float value5 = MathHelper.cos((double)value);
      float value6 = MathHelper.sin((double)value);
      return new Vec3d((double)(value4 * value5), (double)(-value6), (double)(value3 * value5));
   }
}
