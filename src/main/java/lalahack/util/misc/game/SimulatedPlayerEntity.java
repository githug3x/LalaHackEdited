package lalahack.util.misc.game;

import com.mojang.authlib.GameProfile;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.client.network.OtherClientPlayerEntity;
public class SimulatedPlayerEntity extends OtherClientPlayerEntity {
   private final PlayerEntity sourcePlayer;

   SimulatedPlayerEntity(ClientWorld clientWorld, GameProfile gameProfile, PlayerEntity player22) {
      super(clientWorld, gameProfile);
      this.sourcePlayer = player22;
   }

   public static SimulatedPlayerEntity createFromPlayer(PlayerEntity player) {
      if (player != null && player.getEntityWorld() instanceof ClientWorld world) {
         SimulatedPlayerEntity simulatedPlayerEntity = new SimulatedPlayerEntity(world, player.getGameProfile(), player);
         simulatedPlayerEntity.copyFromPlayer(player);
         return simulatedPlayerEntity;
      } else {
         return null;
      }
   }

   void copyFromPlayer(PlayerEntity player) {
      this.copyPositionAndRotation(player);
      this.setPose(player.getPose());
      this.setHeadYaw(player.getHeadYaw());
      this.setBodyYaw(player.bodyYaw);
      this.setOnGround(player.isOnGround());
      this.setSneaking(player.isSneaking());
      this.setSprinting(player.isSprinting());
      this.setSwimming(player.isSwimming());
      this.setNoGravity(player.hasNoGravity());
      this.setVelocity(player.getVelocity());
      this.getAbilities().flying = player.getAbilities().flying;
      this.getAbilities().allowFlying = player.getAbilities().allowFlying;
      this.getAbilities().creativeMode = player.getAbilities().creativeMode;
      this.getAbilities().invulnerable = player.getAbilities().invulnerable;
   }

   public void copyFromSimulated(SimulatedPlayerEntity simulatedPlayerEntity) {
      this.copyPositionAndRotation(simulatedPlayerEntity);
      this.setPose(simulatedPlayerEntity.getPose());
      this.setHeadYaw(simulatedPlayerEntity.getHeadYaw());
      this.setBodyYaw(simulatedPlayerEntity.bodyYaw);
      this.setOnGround(simulatedPlayerEntity.isOnGround());
      this.setSneaking(simulatedPlayerEntity.isSneaking());
      this.setSprinting(simulatedPlayerEntity.isSprinting());
      this.setSwimming(simulatedPlayerEntity.isSwimming());
      this.setNoGravity(simulatedPlayerEntity.hasNoGravity());
      this.setVelocity(simulatedPlayerEntity.getVelocity());
      this.getAbilities().flying = simulatedPlayerEntity.getAbilities().flying;
      this.getAbilities().allowFlying = simulatedPlayerEntity.getAbilities().allowFlying;
      this.getAbilities().creativeMode = simulatedPlayerEntity.getAbilities().creativeMode;
      this.getAbilities().invulnerable = simulatedPlayerEntity.getAbilities().invulnerable;
   }

   void superSetPosition(Vec3d vec) {
      super.setPosition(vec);
   }

   public void syncPose(PlayerEntity player) {
      if (this.getPose() != player.getPose()) {
         this.setPose(player.getPose());
         this.calculateDimensions();
      }
   }

   void superTravel(Vec3d vec) {
      super.travel(vec);
   }

   public void moveBy(Vec3d vec) {
      this.move(MovementType.SELF, vec);
      this.clearQueuedCollisionChecks();
   }

   protected boolean isControlledByMainPlayer() {
      return true;
   }

   public boolean canMoveVoluntarily() {
      return true;
   }

   protected net.minecraft.entity.Entity.MoveEffect getMoveEffect() {
      return net.minecraft.entity.Entity.MoveEffect.NONE;
   }

   public float getMovementSpeed() {
      return this.sourcePlayer == null ? super.getMovementSpeed() : (float)this.sourcePlayer.getAttributeValue(EntityAttributes.MOVEMENT_SPEED);
   }

   public double getAttributeValue(RegistryEntry registryEntry) {
      return this.sourcePlayer == null ? super.getAttributeValue(registryEntry) : this.sourcePlayer.getAttributeValue(registryEntry);
   }

   public int getArmor() {
      return this.sourcePlayer == null ? super.getArmor() : this.sourcePlayer.getArmor();
   }

   public StatusEffectInstance getStatusEffect(RegistryEntry registryEntry) {
      return this.sourcePlayer == null ? super.getStatusEffect(registryEntry) : this.sourcePlayer.getStatusEffect(registryEntry);
   }

   public ItemStack getEquippedStack(EquipmentSlot slotType) {
      return this.sourcePlayer == null ? super.getEquippedStack(slotType) : this.sourcePlayer.getEquippedStack(slotType);
   }

   public boolean isSpectator() {
      return false;
   }

   public boolean isCreative() {
      return false;
   }
}
