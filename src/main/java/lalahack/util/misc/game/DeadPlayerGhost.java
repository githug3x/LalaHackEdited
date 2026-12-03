package lalahack.util.misc.game;

import com.mojang.authlib.GameProfile;
import net.minecraft.util.Hand;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.EntityPose;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.OtherClientPlayerEntity;
import lalahack.api.runtime.Globals;
import lalahack.util.entity.player.PlayerRenderSnapshot;
public class DeadPlayerGhost {
   public final OtherClientPlayerEntity otherClientPlayerEntity;
   private final long timeValue;
   private final long expiresAt;
   private final long lifetimeMillis;
   private final boolean flagValue;

   private DeadPlayerGhost(OtherClientPlayerEntity otherClientPlayerEntity2, long time, long time2, long time3, boolean flag) {
      this.otherClientPlayerEntity = otherClientPlayerEntity2;
      this.timeValue = time;
      this.expiresAt = time2;
      this.lifetimeMillis = time3;
      this.flagValue = flag;
   }

   public static DeadPlayerGhost createSleepingGhost(PlayerRenderSnapshot now, double now2, double now3) {
      long now4 = System.currentTimeMillis();
      OtherClientPlayerEntity otherClientPlayerEntity2 = buildClientPlayer(now);
      otherClientPlayerEntity2.setPose(EntityPose.SLEEPING);
      otherClientPlayerEntity2.setPosition(now.ratio, now.posY + now3, now.posZ);
      long time = (long)Math.max(1.0, now2 * 1000.0);
      return new DeadPlayerGhost(otherClientPlayerEntity2, now4, now4 + time, 0L, false);
   }

   public static DeadPlayerGhost createGhostWithLifetime(PlayerRenderSnapshot now, double now2) {
      long now3 = System.currentTimeMillis();
      OtherClientPlayerEntity otherClientPlayerEntity2 = buildClientPlayer(now);
      long time = (long)Math.max(1.0, now2 * 1000.0);
      return new DeadPlayerGhost(otherClientPlayerEntity2, now3, now3 + time, time, true);
   }

   private static OtherClientPlayerEntity buildClientPlayer(PlayerRenderSnapshot playerRenderSnapshot) {
      ClientWorld world = Globals.mc.world;
      GameProfile gameProfile = playerRenderSnapshot.gameProfile;
      GameProfile gameProfile2 = new GameProfile(gameProfile.id(), "", gameProfile.properties());
      OtherClientPlayerEntity otherClientPlayerEntity2 = new OtherClientPlayerEntity(world, gameProfile2);
      otherClientPlayerEntity2.setPosition(playerRenderSnapshot.ratio, playerRenderSnapshot.posY, playerRenderSnapshot.posZ);
      otherClientPlayerEntity2.lastRenderX = otherClientPlayerEntity2.getX();
      otherClientPlayerEntity2.lastRenderY = otherClientPlayerEntity2.getY();
      otherClientPlayerEntity2.lastRenderZ = otherClientPlayerEntity2.getZ();
      otherClientPlayerEntity2.setYaw(playerRenderSnapshot.amount);
      otherClientPlayerEntity2.setPitch(playerRenderSnapshot.pitch);
      otherClientPlayerEntity2.setHeadYaw(playerRenderSnapshot.headYaw);
      otherClientPlayerEntity2.setBodyYaw(playerRenderSnapshot.bodyYawDegrees);
      otherClientPlayerEntity2.lastYaw = otherClientPlayerEntity2.getYaw();
      otherClientPlayerEntity2.lastPitch = otherClientPlayerEntity2.getPitch();
      otherClientPlayerEntity2.lastHeadYaw = otherClientPlayerEntity2.getHeadYaw();
      otherClientPlayerEntity2.lastBodyYaw = otherClientPlayerEntity2.bodyYaw;
      otherClientPlayerEntity2.setPose(playerRenderSnapshot.entityPose);
      otherClientPlayerEntity2.setSneaking(playerRenderSnapshot.flagValue);
      otherClientPlayerEntity2.setSprinting(playerRenderSnapshot.sprinting);
      otherClientPlayerEntity2.setOnGround(playerRenderSnapshot.onGround);
      otherClientPlayerEntity2.setStackInHand(Hand.MAIN_HAND, playerRenderSnapshot.stack);
      otherClientPlayerEntity2.setStackInHand(Hand.OFF_HAND, playerRenderSnapshot.offHandStack);
      otherClientPlayerEntity2.setCustomNameVisible(false);
      otherClientPlayerEntity2.equipStack(EquipmentSlot.HEAD, ItemStack.EMPTY);
      otherClientPlayerEntity2.equipStack(EquipmentSlot.CHEST, ItemStack.EMPTY);
      otherClientPlayerEntity2.equipStack(EquipmentSlot.LEGS, ItemStack.EMPTY);
      otherClientPlayerEntity2.equipStack(EquipmentSlot.FEET, ItemStack.EMPTY);
      return otherClientPlayerEntity2;
   }

   public boolean isExpired() {
      return System.currentTimeMillis() >= this.expiresAt;
   }

   public int getAlpha() {
      if (!this.flagValue) {
         return 255;
      } else {
         long now = System.currentTimeMillis() - this.timeValue;
         if (now < 0L) {
            return 255;
         } else if (now >= this.lifetimeMillis) {
            return 0;
         } else {
            double value = (double)now / (double)this.lifetimeMillis;
            double value2;
            if (value < 0.3333333333333333) {
               value2 = lerpClamped(191.0, 64.0, value * 3.0);
            } else if (value < 0.6666666666666666) {
               value2 = lerpClamped(64.0, 191.0, (value - 0.3333333333333333) * 3.0);
            } else {
               value2 = lerpClamped(191.0, 0.0, (value - 0.6666666666666666) * 3.0);
            }

            return Math.max(0, Math.min(255, (int)Math.round(value2)));
         }
      }
   }

   private static double lerpClamped(double value, double value2, double value3) {
      return value + (value2 - value) * Math.max(0.0, Math.min(1.0, value3));
   }
}
