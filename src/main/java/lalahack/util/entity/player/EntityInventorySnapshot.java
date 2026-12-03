package lalahack.util.entity.player;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Set;
import net.minecraft.world.Difficulty;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.entry.RegistryEntry;
public final class EntityInventorySnapshot {
   private EntityInventorySnapshot() {
   }

   public static BlockPos findVisiblePlacement(World world2, Vec3d vec, Vec3d vec2, BlockPos pos2) {
      if (world2 != null && vec != null && vec2 != null) {
         BlockHitResult hit = (BlockHitResult)BlockView.raycast(
            vec, vec2, world2, (world, pos) -> firstCollision(pos2, vec, vec2, world, pos), EntityInventorySnapshot::emptyCollisionResult
         );
         return hit != null && hit.getType() != net.minecraft.util.hit.HitResult.Type.MISS ? hit.getBlockPos().toImmutable() : null;
      } else {
         return null;
      }
   }

   public static float calcExplosionDamageAt(World world, LivingEntity entity, Box box, Vec3d vec, BlockPos pos, boolean flag) {
      return calcExplosionDamageAt(world, entity, box, vec, pos, flag, false, null, false, pos == null ? Set.of() : Set.of(pos), true);
   }

   public static float calcExplosionDamage(World world, LivingEntity entity, Box box, Vec3d vec, BlockPos pos, boolean flag) {
      return calcExplosionDamageExcluding(world, entity, box, vec, pos, flag, true, pos == null ? Set.of() : Set.of(pos));
   }

   public static float calcExplosionDamageIgnoringTerrain(World world, LivingEntity entity, Box box, Vec3d vec, BlockPos pos, boolean flag, boolean flag2) {
      return calcExplosionDamageFull(world, entity, box, vec, pos, flag, flag2, null, false, pos == null ? Set.of() : Set.of(pos));
   }

   public static float calcExplosionDamageExcluding(World world, LivingEntity entity, Box box, Vec3d vec, BlockPos pos, boolean flag, boolean flag2, Set set) {
      return calcExplosionDamageFull(world, entity, box, vec, pos, flag, flag2, set, false, pos == null ? Set.of() : Set.of(pos));
   }

   public static float calcExplosionDamageVisibleOnly(
      World world, LivingEntity entity, Box box, Vec3d vec, BlockPos pos, boolean flag, boolean flag2, Set set, boolean flag3
   ) {
      return calcExplosionDamageFull(world, entity, box, vec, pos, flag, flag2, set, flag3, pos == null ? Set.of() : Set.of(pos));
   }

   public static float calcExplosionDamageFull(
      World world, LivingEntity entity, Box box, Vec3d vec, BlockPos pos, boolean flag, boolean flag2, Set set, boolean flag3, Set set2
   ) {
      return calcExplosionDamageAt(world, entity, box, vec, pos, flag, flag2, set, flag3, set2, false);
   }

   private static float calcExplosionDamageAt(
      World world,
      LivingEntity entity,
      Box box,
      Vec3d vec,
      BlockPos pos,
      boolean flag,
      boolean flag2,
      Set set,
      boolean flag3,
      Set set2,
      boolean flag4
   ) {
      if (world != null && entity != null && box != null && vec != null) {
         if (entity instanceof PlayerEntity player && (player.isCreative() || player.isSpectator())) {
            return 0.0F;
         }

         Vec3d vec2 = new Vec3d((box.minX + box.maxX) * 0.5, box.minY, (box.minZ + box.maxZ) * 0.5);
         double value = vec.squaredDistanceTo(vec2);
         if (value > 144.0) {
            return 0.0F;
         } else {
            double value2 = Math.sqrt(value);
            float value3 = calcRaySampleDamage(world, vec, box, pos, flag, set, flag3, set2);
            if (value3 <= 0.0F) {
               return 0.0F;
            } else {
               double value4 = (1.0 - value2 / 12.0) * (double)value3;
               double value5 = (value4 * value4 + value4) * 0.5 * 7.0 * 12.0 + 1.0;
               float value6 = flag2 ? (float)((int)value5) : (float)value5;
               return scaleDamageByDifficulty(world.getDifficulty(), value6, entity, flag4);
            }
         }
      } else {
         return 0.0F;
      }
   }

   public static float calcExplosionDamageFor(World world, Entity entity, Vec3d vec, Set set, boolean flag) {
      if (world != null && entity != null && vec != null) {
         if (world.getDifficulty() == Difficulty.PEACEFUL) {
            return 0.0F;
         } else {
            Vec3d vec2 = entity.getEntityPos();
            double value = vec.squaredDistanceTo(vec2);
            if (value > 144.0) {
               return 0.0F;
            } else {
               double value2 = Math.sqrt(value);
               float value3 = calcRaySampleDamage(world, vec, entity.getBoundingBox(), null, false, set, flag, Set.of());
               if (value3 <= 0.0F) {
                  return 0.0F;
               } else {
                  double value4 = (1.0 - value2 / 12.0) * (double)value3;
                  double value5 = (value4 * value4 + value4) * 0.5 * 7.0 * 12.0 + 1.0;
                  return Math.max(0.0F, (float)((int)value5));
               }
            }
         }
      } else {
         return 0.0F;
      }
   }

   private static float calcRaySampleDamage(World world, Vec3d vec, Box box, BlockPos pos, boolean flag, Set set, boolean flag2, Set set2) {
      double value = 1.0 / ((box.maxX - box.minX) * 2.0 + 1.0);
      double value2 = 1.0 / ((box.maxY - box.minY) * 2.0 + 1.0);
      double value3 = 1.0 / ((box.maxZ - box.minZ) * 2.0 + 1.0);
      double value4 = (1.0 - Math.floor(1.0 / value) * value) / 2.0;
      double value5 = (1.0 - Math.floor(1.0 / value3) * value3) / 2.0;
      if (!(value < 0.0) && !(value2 < 0.0) && !(value3 < 0.0)) {
         int count = 0;
         int count2 = 0;

         for (double value6 = 0.0; value6 <= 1.0; value6 += value) {
            for (double value7 = 0.0; value7 <= 1.0; value7 += value2) {
               for (double value8 = 0.0; value8 <= 1.0; value8 += value3) {
                  double value9 = MathHelper.lerp(value6, box.minX, box.maxX) + value4;
                  double value10 = MathHelper.lerp(value7, box.minY + 0.01, box.maxY);
                  double value11 = MathHelper.lerp(value8, box.minZ, box.maxZ) + value5;
                  Vec3d vec2 = new Vec3d(value9, value10, value11);
                  if (isRaycastVisible(world, vec2, vec, pos, flag, set, flag2, set2)) {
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

   private static boolean isRaycastVisible(World world2, Vec3d vec, Vec3d vec2, BlockPos pos2, boolean flag, Set set, boolean flag2, Set set2) {
      BlockHitResult hit = (BlockHitResult)BlockView.raycast(
         vec, vec2, world2, (world, pos) -> visibleCollision(set2, pos2, vec, vec2, world, pos), EntityInventorySnapshot::emptyRaycastResult
      );
      if (hit != null && hit.getType() != net.minecraft.util.hit.HitResult.Type.MISS) {
         BlockPos pos3 = hit.getBlockPos();
         if (set != null && set.contains(pos3)) {
            return true;
         } else {
            BlockState state = world2.getBlockState(pos3);
            return flag2 && state.getBlock().getBlastResistance() < 35.0F ? true : flag && state.getBlock().getBlastResistance() < 600.0F;
         }
      } else {
         return true;
      }
   }

   private static float scaleDamageByDifficulty(Difficulty difficulty, float value, LivingEntity entity, boolean flag) {
      if (difficulty == Difficulty.PEACEFUL) {
         return 0.0F;
      } else {
         if (entity instanceof PlayerEntity) {
            if (difficulty == Difficulty.EASY) {
               value = Math.min(value * 0.5F + 1.0F, value);
            } else if (difficulty == Difficulty.HARD) {
               value *= 1.5F;
            }
         }

         float value2 = (float)entity.getArmor();
         float value3 = (float)entity.getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS);
         float value4 = 2.0F + value3 / 4.0F;
         float value5 = MathHelper.clamp(value2 - value / value4, value2 * 0.2F, 20.0F);
         value *= 1.0F - value5 / 25.0F;
         if (!flag) {
            StatusEffectInstance statusEffectInstance = entity.getStatusEffect(StatusEffects.RESISTANCE);
            if (statusEffectInstance != null) {
               int index = (statusEffectInstance.getAmplifier() + 1) * 5;
               value = Math.max(value * (float)(25 - index) / 25.0F, 0.0F);
               if (value <= 0.0F) {
                  return 0.0F;
               }
            }
         }

         int count = 0;

         for (EquipmentSlot slotType : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = entity.getEquippedStack(slotType);
            if (!stack.isEmpty()) {
               for (Object2IntMap.Entry entry : stack.getEnchantments().getEnchantmentEntries()) {
                  if (((RegistryEntry)entry.getKey()).matchesKey(Enchantments.BLAST_PROTECTION)) {
                     count += entry.getIntValue() * 2;
                  } else if (((RegistryEntry)entry.getKey()).matchesKey(Enchantments.PROTECTION)) {
                     count += entry.getIntValue();
                  }
               }
            }
         }

         float value6 = MathHelper.clamp((float)count, 0.0F, 20.0F);
         value *= 1.0F - value6 / 25.0F;
         return Math.max(value, 0.0F);
      }
   }

   private static BlockHitResult emptyRaycastResult(World world) {
      return null;
   }

   private static BlockHitResult visibleCollision(Set set, BlockPos pos, Vec3d vec, Vec3d vec2, World world, BlockPos pos2) {
      BlockPos pos3 = pos2.toImmutable();
      BlockState state = (set == null || !set.contains(pos3)) && (pos == null || !pos.equals(pos3))
         ? world.getBlockState(pos3)
         : Blocks.OBSIDIAN.getDefaultState();
      VoxelShape voxelShape = state.getCollisionShape(world, pos3);
      return voxelShape.isEmpty() ? null : voxelShape.raycast(vec, vec2, pos3);
   }

   private static BlockHitResult emptyCollisionResult(World world) {
      return null;
   }

   private static BlockHitResult firstCollision(BlockPos pos, Vec3d vec, Vec3d vec2, World world, BlockPos pos2) {
      BlockPos pos3 = pos2.toImmutable();
      BlockState state = pos != null && pos.equals(pos3) ? Blocks.OBSIDIAN.getDefaultState() : world.getBlockState(pos3);
      VoxelShape voxelShape = state.getCollisionShape(world, pos3);
      return voxelShape.isEmpty() ? null : voxelShape.raycast(vec, vec2, pos3);
   }
}
