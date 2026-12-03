package lalahack.util.domain.movement;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import lalahack.api.runtime.Globals;
public class AimRotation {
   private final float amount;
   private final float pitch;

   public AimRotation(float[] values) {
      this(values[0], values[1]);
   }

   public AimRotation(float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll11I1, float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll111l) {
      this.amount = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll11I1;
      this.pitch = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll111l;
   }

   public static AimRotation fromVec(Vec3d vec) {
      return new AimRotation(RotationUtil.calcRotationToVec(Globals.mc.player.getEyePos(), vec));
   }

   public static AimRotation fromVec(Entity entity) {
      return fromVec(RotationUtil.createVec3d(Globals.mc.player.getEyePos(), entity.getBoundingBox()));
   }

   public float getAmount() {
      return this.amount;
   }

   public float getAmount2() {
      return this.pitch;
   }
}
