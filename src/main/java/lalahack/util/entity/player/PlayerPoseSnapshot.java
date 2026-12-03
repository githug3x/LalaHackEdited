package lalahack.util.entity.player;

import net.minecraft.entity.player.PlayerEntity;
import lalahack.util.misc.game.FakePlayerEntity;
public class PlayerPoseSnapshot {
   private final double ratio;
   private final double y;
   private final double z;
   private final float amount;
   private final float pitch;
   private final float headYaw;
   private final float torsoYawDegrees;

   private PlayerPoseSnapshot(
      double IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIll,
      double IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIlI,
      double IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIl1,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlII,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIl1l,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlI1,
      float IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIl1I
   ) {
      this.ratio = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIll;
      this.y = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIlI;
      this.z = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlllIl1;
      this.amount = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlII;
      this.pitch = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIl1l;
      this.headYaw = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlI1;
      this.torsoYawDegrees = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIl1I;
   }

   public static PlayerPoseSnapshot createPlayerPoseSnapshot(PlayerEntity player) {
      return new PlayerPoseSnapshot(
         player.getX(), player.getY(), player.getZ(), player.getYaw(), player.getPitch(), player.getHeadYaw(), player.bodyYaw
      );
   }

   public void applyTo(FakePlayerEntity fakePlayerEntity) {
      fakePlayerEntity.setPosition(this.ratio, this.y, this.z);
      fakePlayerEntity.setYaw(this.amount);
      fakePlayerEntity.setPitch(this.pitch);
      fakePlayerEntity.setHeadYaw(this.headYaw);
      fakePlayerEntity.setBodyYaw(this.torsoYawDegrees);
   }

   public double getRatio() {
      return this.ratio;
   }

   public double getRatio2() {
      return this.y;
   }

   public double getRatio3() {
      return this.z;
   }

   public float getAmount() {
      return this.amount;
   }

   public float getAmount2() {
      return this.pitch;
   }

   public float getAmount3() {
      return this.headYaw;
   }

   public float getAmount4() {
      return this.torsoYawDegrees;
   }
}
