package lalahack.api.events.world;

import net.minecraft.util.math.Vec3d;
import lalahack.api.events.base.Event;
public class PlayerMoveEvent extends Event {
   private Vec3d vec;
   private boolean flagValue;

   public PlayerMoveEvent(Vec3d vec2) {
      this(vec2, false);
   }

   public PlayerMoveEvent(Vec3d vec2, boolean flag) {
      this.vec = vec2;
      this.flagValue = flag;
   }

   public Vec3d getVec() {
      return this.vec;
   }

   public void setVec(Vec3d vec2) {
      this.vec = vec2;
   }

   public double getX() {
      return this.vec.x;
   }

   public double getY() {
      return this.vec.y;
   }

   public double getZ() {
      return this.vec.z;
   }

   public void setX(double value) {
      this.vec = new Vec3d(value, this.vec.y, this.vec.z);
   }

   public void setY(double value) {
      this.vec = new Vec3d(this.vec.x, value, this.vec.z);
   }

   public void setZ(double value) {
      this.vec = new Vec3d(this.vec.x, this.vec.y, value);
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public void setFlagValue(boolean flag) {
      this.flagValue = flag;
   }
}
