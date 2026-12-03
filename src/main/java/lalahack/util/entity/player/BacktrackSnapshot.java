package lalahack.util.entity.player;

import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
public class BacktrackSnapshot {
   private final Box box;
   private final Vec3d vec;
   private final boolean flagValue;
   private final long timeValue;

   public BacktrackSnapshot(
      Box IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1ll,
      Vec3d IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1Il,
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11l,
      long IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1I1
   ) {
      this.box = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1ll;
      this.vec = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1Il;
      this.flagValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11l;
      this.timeValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1I1;
   }

   public Vec3d createVec3d() {
      return new Vec3d(
         (this.box.minX + this.box.maxX) * 0.5,
         this.box.minY,
         (this.box.minZ + this.box.maxZ) * 0.5
      );
   }

   public Box getBox() {
      return this.box;
   }

   public Vec3d getVec() {
      return this.vec;
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public long getTimeValue() {
      return this.timeValue;
   }
}
