package lalahack.mod.render.particles;

import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import lalahack.api.runtime.Globals;
import lalahack.mod.modules.render.AmbienceModule;
import lalahack.mod.settings.enums.player.ItemAction;
public class AmbienceParticle {
   float amount;
   float amount2;
   float amount3;
   public float currentX;
   float amount5;
   public float currentZ;
   float amount7;
   float amount8;
   float amount9;
   public int countValue;
   public final int initialLifetime;
   final AmbienceModule ambienceModule;

   public AmbienceParticle(AmbienceModule ambienceModule2, float value, float value2, float value3, float value4, float value5, float value6) {
      this.ambienceModule = ambienceModule2;
      this.countValue = AmbienceModule.randomRange(120, 280);
      this.initialLifetime = this.countValue;
      this.currentX = this.amount = value;
      this.amount5 = this.amount2 = value2;
      this.currentZ = this.amount3 = value3;
      this.amount7 = value4;
      this.amount8 = value5;
      this.amount9 = value6;
   }

   public boolean tickParticle() {
      if (Globals.mc.player.squaredDistanceTo((double)this.currentX, (double)this.amount5, (double)this.currentZ) > 4096.0) {
         this.countValue -= 8;
      }

      if (--this.countValue <= 0) {
         return true;
      } else {
         this.amount = this.currentX;
         this.amount2 = this.amount5;
         this.amount3 = this.currentZ;
         this.currentX = this.currentX + this.amount7;
         this.amount5 = this.amount5 + this.amount8;
         this.currentZ = this.currentZ + this.amount9;
         this.amount7 *= 0.88F;
         this.amount9 *= 0.88F;
         if (this.ambienceModule.physics.getValue() == ItemAction.FLY) {
            this.amount8 *= 0.88F;
         }

         this.amount8 -= 0.002F;
         return false;
      }
   }

   public boolean isWithinRenderDistance(Vec3d vec, float value) {
      return !(Boolean)this.ambienceModule.performance.getValue()
         || vec.squaredDistanceTo((double)this.currentX, (double)this.amount5, (double)this.currentZ) <= (double)(value * value);
   }

   public Vec3d createVec3d(float value) {
      return new Vec3d(
         (double)MathHelper.lerp(value, this.amount, this.currentX),
         (double)MathHelper.lerp(value, this.amount2, this.amount5),
         (double)MathHelper.lerp(value, this.amount3, this.currentZ)
      );
   }
}
