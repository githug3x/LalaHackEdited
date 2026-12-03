package lalahack.mod.render.particles;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
public class NamedTrailParticle extends LhTrailParticle {
   private final String label;

   public NamedTrailParticle(String text, Object object, Vec3d vec, LivingEntity entity, float value, float value2) {
      super(object, vec, entity, (double)value, (double)value2);
      this.label = text;
   }

   public String getLabel() {
      return this.label;
   }
}
