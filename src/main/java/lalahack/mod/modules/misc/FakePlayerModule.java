package lalahack.mod.modules.misc;

import bichi.event.system.Subscribe;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.world.Difficulty;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.world.BlockView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.entry.RegistryEntry;
import lalahack.api.events.lifecycle.TotemPopEvent;
import lalahack.api.events.world.PacketInboundEvent;
import lalahack.api.events.world.PacketSendEvent;
import lalahack.api.runtime.Globals;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.entity.player.PlayerPoseSnapshot;
import lalahack.util.misc.game.FakePlayerEntity;
import lalahack.util.types.settings.Setting;
public final class FakePlayerModule extends Module {
   public static final UUID constantValue = UUID.fromString("66666666-6666-6666-6666-666666666666");
   public static FakePlayerModule fakePlayerModule;
   private static FakePlayerEntity fakePlayerEntity;
   public final Setting<String> nameSetting = this.addString("Name", "FakePlayer");
   public final Setting<Boolean> damageSetting = this.addBoolean("Damage", true);
   public final Setting<Boolean> autoTotemSetting = this.addBoolean("AutoTotem", true);
   public final Setting<Boolean> recordSetting = this.addBoolean("Record", false);
   public final Setting<Boolean> playSetting = this.addBoolean("Play", false);
   private final List listValue = new ArrayList();
   private int countValue;
   private int damageTicks;
   private boolean flagValue;

   public FakePlayerModule() {
      super("FakePlayer", "Spawns a local player copy with damage simulation and movement playback.", Category.MISC);
      fakePlayerModule = this;
   }

   @Override
   public String getDisplayInfo() {
      return (String)this.nameSetting.getValue();
   }

   @Override
   public String getPingText() {
      return (String)this.nameSetting.getValue();
   }

   @Override
   public void onEnable() {
      if (isNotInGame()) {
         this.syncState();
      } else {
         removeFakePlayer();
         fakePlayerEntity = new FakePlayerEntity(mc.player, (String)this.nameSetting.getValue());
         mc.world.addEntity(fakePlayerEntity);
         this.countValue = 0;
         this.damageTicks = 0;
      }
   }

   @Override
   public void onTick() {
      FakePlayerEntity fakePlayerEntity2 = fakePlayerEntity;
      if (!isNotInGame() && fakePlayerEntity2 != null && mc.world.getEntityById(fakePlayerEntity2.getId()) == fakePlayerEntity2) {
         if (this.damageTicks > 0) {
            this.damageTicks--;
         }

         if ((Boolean)this.autoTotemSetting.getValue()) {
            this.equipTotemHands(fakePlayerEntity2);
         }

         if ((Boolean)this.recordSetting.getValue() && !this.flagValue) {
            this.listValue.clear();
            this.countValue = 0;
         }

         this.flagValue = (Boolean)this.recordSetting.getValue();
         if ((Boolean)this.recordSetting.getValue()) {
            this.listValue.add(PlayerPoseSnapshot.createPlayerPoseSnapshot(mc.player));
         }

         if ((Boolean)this.playSetting.getValue() && !this.listValue.isEmpty()) {
            PlayerPoseSnapshot playerPoseSnapshot = (PlayerPoseSnapshot)this.listValue.get(this.countValue);
            playerPoseSnapshot.applyTo(fakePlayerEntity2);
            this.countValue = (this.countValue + 1) % this.listValue.size();
         } else if (!(Boolean)this.playSetting.getValue()) {
            this.countValue = 0;
         }
      } else {
         if (this.isEnabled()) {
            this.syncState();
         }
      }
   }

   @Override
   public void onDisable() {
      removeFakePlayer();
      this.countValue = 0;
      this.damageTicks = 0;
   }

   @Subscribe
   private void onInteractEntityPacketSend(PacketSendEvent event) {
      FakePlayerEntity fakePlayerEntity2 = fakePlayerEntity;
      if (!isNotInGame()
         && fakePlayerEntity2 != null
         && this.damageTicks <= 0
         && event.getPacket() instanceof PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket
         && playerInteractEntityC2SPacket.type.getType() == net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType.ATTACK
         && playerInteractEntityC2SPacket.entityId == fakePlayerEntity2.getId()) {
         boolean flag = this.canPerformCriticalHit();
         mc.world.playSoundFromEntityClient(fakePlayerEntity2, SoundEvents.ENTITY_PLAYER_HURT, SoundCategory.PLAYERS, 1.0F, 1.0F);
         if (flag) {
            mc.world.playSoundFromEntityClient(fakePlayerEntity2, SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 1.0F, 1.0F);
            mc.player.addCritParticles(fakePlayerEntity2);
         }

         this.applyDamageToFakePlayer(this.calcAttackDamage(flag));
      }
   }

   @Subscribe
   private void onExplosionPacketReceive(PacketInboundEvent event) {
      FakePlayerEntity fakePlayerEntity2 = fakePlayerEntity;
      if (!isNotInGame() && (Boolean)this.damageSetting.getValue() && fakePlayerEntity2 != null && this.damageTicks <= 0 && event.getPacket() instanceof ExplosionS2CPacket explosionS2CPacket) {
         Vec3d vec = explosionS2CPacket.center();
         if (!(vec.squaredDistanceTo(fakePlayerEntity2.getEntityPos()) > 100.0)) {
            this.applyDamageToFakePlayer(this.calcExplosionDamage(vec, fakePlayerEntity2));
         }
      }
   }

   public static boolean isFakePlayerProfile(Entity entity) {
      if (entity instanceof PlayerEntity player && constantValue.equals(player.getGameProfile().id())) {
         return true;
      }

      return false;
   }

   public static FakePlayerEntity getFakePlayerEntity() {
      return fakePlayerEntity;
   }

   private void equipTotemHands(FakePlayerEntity fakePlayerEntity) {
      if (!fakePlayerEntity.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
         fakePlayerEntity.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
      }

      if (!fakePlayerEntity.getMainHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
         fakePlayerEntity.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
      }
   }

   private float calcAttackDamage(boolean flag) {
      float value = mc.player.getAttackCooldownProgress(0.5F);
      float value2 = (float)mc.player.getAttributeValue(EntityAttributes.ATTACK_DAMAGE);
      StatusEffectInstance statusEffectInstance = mc.player.getStatusEffect(StatusEffects.STRENGTH);
      if (statusEffectInstance != null) {
         value2 += 3.0F * (float)(statusEffectInstance.getAmplifier() + 1);
      }

      float value3 = value2 * (0.2F + value * value * 0.8F);
      int index = getEnchantmentLevel(mc.player.getMainHandStack(), Enchantments.SHARPNESS);
      if (index > 0) {
         value3 += (1.0F + 0.5F * (float)(index - 1)) * value;
      }

      if (flag) {
         value3 *= 1.5F;
      }

      return this.calcReducedDamage(value3, fakePlayerEntity, false);
   }

   private boolean canPerformCriticalHit() {
      return mc.player.getAttackCooldownProgress(0.5F) > 0.9F
         && mc.player.fallDistance > 0.0
         && !mc.player.isOnGround()
         && !mc.player.isTouchingWater()
         && !mc.player.isInLava()
         && !mc.player.hasStatusEffect(StatusEffects.BLINDNESS)
         && !mc.player.hasVehicle();
   }

   private float calcExplosionDamage(Vec3d vec, LivingEntity entity) {
      if (entity instanceof PlayerEntity player2 && player2.isCreative()) {
         return 0.0F;
      }

      float amount = 6.0F;
      Vec3d vec2 = new Vec3d(
         MathHelper.lerp(0.5, entity.getBoundingBox().minX, entity.getBoundingBox().maxX),
         entity.getBoundingBox().minY,
         MathHelper.lerp(0.5, entity.getBoundingBox().minZ, entity.getBoundingBox().maxZ)
      );
      double value = vec2.distanceTo(vec);
      if (value > 6.0) {
         return 0.0F;
      } else {
         float value2 = this.calcExposureFactor(vec, entity.getBoundingBox());
         double value3 = (1.0 - value / 6.0) * (double)value2;
         float value4 = (float)((int)((value3 * value3 + value3) * 0.5 * 7.0 * 6.0 + 1.0));
         return this.calcReducedDamage(value4, entity, true);
      }
   }

   private float calcExposureFactor(Vec3d vec, Box box) {
      double value = 1.0 / ((box.maxX - box.minX) * 2.0 + 1.0);
      double value2 = 1.0 / ((box.maxY - box.minY) * 2.0 + 1.0);
      double value3 = 1.0 / ((box.maxZ - box.minZ) * 2.0 + 1.0);
      if (!(value <= 0.0) && !(value2 <= 0.0) && !(value3 <= 0.0)) {
         double value4 = (1.0 - Math.floor(1.0 / value) * value) * 0.5;
         double value5 = (1.0 - Math.floor(1.0 / value3) * value3) * 0.5;
         int count = 0;
         int count2 = 0;

         for (double value6 = 0.0; value6 <= 1.0; value6 += value) {
            for (double value7 = 0.0; value7 <= 1.0; value7 += value2) {
               for (double value8 = 0.0; value8 <= 1.0; value8 += value3) {
                  Vec3d vec2 = new Vec3d(
                     MathHelper.lerp(value6, box.minX, box.maxX) + value4,
                     MathHelper.lerp(value7, box.minY, box.maxY),
                     MathHelper.lerp(value8, box.minZ, box.maxZ) + value5
                  );
                  if (this.raycastHitType(vec2, vec) == net.minecraft.util.hit.HitResult.Type.MISS) {
                     count++;
                  }

                  count2++;
               }
            }
         }

         return count2 == 0 ? 0.0F : (float)count / (float)count2;
      } else {
         return 0.0F;
      }
   }

   private net.minecraft.util.hit.HitResult.Type raycastHitType(Vec3d vec, Vec3d vec2) {
      BlockHitResult hit = (BlockHitResult)BlockView.raycast(
         vec, vec2, mc.world, (world, pos) -> FakePlayerModule.raycastBlastResistant(vec, vec2, world, pos), FakePlayerModule::nullRaycast
      );
      return hit == null ? net.minecraft.util.hit.HitResult.Type.MISS : hit.getType();
   }

   private float calcReducedDamage(float value, LivingEntity entity, boolean flag) {
      if (flag) {
         Difficulty difficulty = mc.world.getDifficulty();
         if (difficulty == Difficulty.EASY) {
            value = Math.min(value * 0.5F + 1.0F, value);
         } else if (difficulty == Difficulty.HARD) {
            value *= 1.5F;
         }
      }

      float value2 = (float)entity.getArmor();
      float value3 = (float)entity.getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS);
      float value4 = MathHelper.clamp(value2 - value / (2.0F + value3 / 4.0F), value2 * 0.2F, 20.0F);
      value *= 1.0F - value4 / 25.0F;
      StatusEffectInstance statusEffectInstance = entity.getStatusEffect(StatusEffects.RESISTANCE);
      if (statusEffectInstance != null) {
         value *= 1.0F - (float)(statusEffectInstance.getAmplifier() + 1) * 0.2F;
      }

      int count = 0;

      for (EquipmentSlot slotType : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         ItemStack stack = entity.getEquippedStack(slotType);
         if (!stack.isEmpty()) {
            count += getEnchantmentLevel(stack, Enchantments.PROTECTION);
            if (flag) {
               count += getEnchantmentLevel(stack, Enchantments.BLAST_PROTECTION) * 2;
            }
         }
      }

      value *= 1.0F - MathHelper.clamp((float)count * 0.04F, 0.0F, 0.8F);
      return Math.max(value, 0.0F);
   }

   private static int getEnchantmentLevel(ItemStack stack, RegistryKey registryKey) {
      if (stack.isEmpty()) {
         return 0;
      } else {
         for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry entry : stack.getEnchantments().getEnchantmentEntries()) {
            if (((RegistryEntry)entry.getKey()).matchesKey(registryKey)) {
               return entry.getIntValue();
            }
         }

         return 0;
      }
   }

   private void applyDamageToFakePlayer(float value) {
      FakePlayerEntity fakePlayerEntity2 = fakePlayerEntity;
      if (fakePlayerEntity2 != null && !(value <= 0.0F)) {
         fakePlayerEntity2.animateDamage(0.0F);
         float value2 = fakePlayerEntity2.getAbsorptionAmount();
         if (value2 >= value) {
            fakePlayerEntity2.setAbsorptionAmount(value2 - value);
         } else {
            fakePlayerEntity2.setAbsorptionAmount(0.0F);
            fakePlayerEntity2.setHealth(fakePlayerEntity2.getHealth() - (value - value2));
         }

         this.damageTicks = 10;
         if (fakePlayerEntity2.getHealth() <= 0.0F && this.tryConsumeTotem(fakePlayerEntity2)) {
            fakePlayerEntity2.setHealth(10.0F);
            fakePlayerEntity2.setAbsorptionAmount(0.0F);
            fakePlayerEntity2.handleStatus((byte)35);
            Globals.eventBus.post(new TotemPopEvent(fakePlayerEntity2));
         }
      }
   }

   private boolean tryConsumeTotem(FakePlayerEntity fakePlayerEntity) {
      if (fakePlayerEntity.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
         fakePlayerEntity.setStackInHand(Hand.OFF_HAND, ItemStack.EMPTY);
         return true;
      } else if (fakePlayerEntity.getMainHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
         fakePlayerEntity.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
         return true;
      } else {
         for (int i = 0; i < fakePlayerEntity.getInventory().size(); i++) {
            if (fakePlayerEntity.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
               fakePlayerEntity.getInventory().removeStack(i, 1);
               return true;
            }
         }

         return false;
      }
   }

   private static void removeFakePlayer() {
      FakePlayerEntity fakePlayerEntity2 = fakePlayerEntity;
      fakePlayerEntity = null;
      if (fakePlayerEntity2 != null) {
         if (mc.world != null && mc.world.getEntityById(fakePlayerEntity2.getId()) == fakePlayerEntity2) {
            mc.world.removeEntity(fakePlayerEntity2.getId(), net.minecraft.entity.Entity.RemovalReason.KILLED);
         } else {
            fakePlayerEntity2.discard();
         }
      }
   }

   private static BlockHitResult nullRaycast(ClientWorld world) {
      return null;
   }

   private static BlockHitResult raycastBlastResistant(Vec3d vec, Vec3d vec2, ClientWorld world, BlockPos pos) {
      BlockState state = world.getBlockState(pos);
      if (state.getBlock().getBlastResistance() < 600.0F) {
         return null;
      } else {
         VoxelShape voxelShape = state.getCollisionShape(world, pos);
         return voxelShape.raycast(vec, vec2, pos);
      }
   }
}
