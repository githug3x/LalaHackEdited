package lalahack.util.misc.game;

import com.mojang.authlib.GameProfile;
import net.minecraft.util.Hand;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.OtherClientPlayerEntity;
import lalahack.mod.modules.misc.FakePlayerModule;

public final class FakePlayerEntity extends OtherClientPlayerEntity {
   public FakePlayerEntity(PlayerEntity player, String text) {
      super((ClientWorld)player.getEntityWorld(), new GameProfile(FakePlayerModule.constantValue, text));
      this.copyPositionAndRotation(player);
      this.setYaw(player.getYaw());
      this.setPitch(player.getPitch());
      this.setHeadYaw(player.getHeadYaw());
      this.setBodyYaw(player.bodyYaw);
      this.setOnGround(player.isOnGround());
      this.setSneaking(player.isSneaking());
      this.setSprinting(player.isSprinting());
      this.setPose(player.getPose());
      this.setFlag(7, player.isGliding());
      this.getInventory().clone(player.getInventory());
      this.setStackInHand(Hand.MAIN_HAND, player.getMainHandStack().copy());
      this.setStackInHand(Hand.OFF_HAND, player.getOffHandStack().copy());

      for (EquipmentSlot slotType : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         this.equipStack(slotType, player.getEquippedStack(slotType).copy());
      }

      this.setAbsorptionAmount(player.getAbsorptionAmount());
      this.setHealth(player.getHealth());
   }

   public boolean isSpectator() {
      return false;
   }

   public boolean isCreative() {
      return false;
   }
}
