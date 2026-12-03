package lalahack.mod.render.particles;

import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
public class LhBillboardParticle {
   public double ratio;
   public double y;
   public double z;
   private double prevX;
   private double prevY;
   private double prevZ;
   private final double velX;
   private final double velY;
   private final double velZ;
   private final int countValue;
   private int remainingLife;
   public final float amount;

   public LhBillboardParticle(double value, double value2, double value3, double value4, double value5, double value6, int index, float value7) {
      this.ratio = this.prevX = value;
      this.y = this.prevY = value2;
      this.z = this.prevZ = value3;
      this.velX = value4;
      this.velY = value5;
      this.velZ = value6;
      this.countValue = index;
      this.remainingLife = index;
      this.amount = value7;
   }

   public boolean tickParticle() {
      this.prevX = this.ratio;
      this.prevY = this.y;
      this.prevZ = this.z;
      this.ratio = this.ratio + this.velX;
      this.y = this.y + this.velY;
      this.z = this.z + this.velZ;
      return --this.remainingLife <= 0;
   }

   public Vec3d createVec3d(float value) {
      return new Vec3d(
         MathHelper.lerp((double)value, this.prevX, this.ratio),
         MathHelper.lerp((double)value, this.prevY, this.y),
         MathHelper.lerp((double)value, this.prevZ, this.z)
      );
   }

   public float max(float value) {
      return Math.max(0.0F, Math.min(1.0F, ((float)this.remainingLife - value) / (float)this.countValue));
   }
}
