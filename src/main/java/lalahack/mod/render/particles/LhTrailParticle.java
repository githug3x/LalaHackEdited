package lalahack.mod.render.particles;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
public class LhTrailParticle {
   private Object objectValue;
   private Vec3d vec;
   private LivingEntity livingEntity;
   private double ratio;
   private double selfDamage;
   private final long timeValue;
   private boolean flagValue;

   public LhTrailParticle(Object now, Vec3d now2, LivingEntity now3, double now4, double now5) {
      super();
      this.timeValue = System.currentTimeMillis();
      this.flagValue = true;
      this.objectValue = now;
      this.vec = now2;
      this.livingEntity = now3;
      this.ratio = now4;
      this.selfDamage = now5;
   }

   public Object getObjectValue() {
      return this.objectValue;
   }

   public Vec3d getVec() {
      return this.vec;
   }

   public LivingEntity getLivingEntity() {
      return this.livingEntity;
   }

   public double getRatio() {
      return this.ratio;
   }

   public double getRatio2() {
      return this.selfDamage;
   }

   public long getTimeValue() {
      return this.timeValue;
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public void setFlagValue() {
      this.flagValue = false;
   }

   public void setRatio(double value) {
      this.ratio = value;
   }

   public void setRatio2(double value) {
      this.selfDamage = value;
   }
}
