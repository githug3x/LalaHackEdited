package lalahack.mod.modules.combat;

import bichi.event.system.Subscribe;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.BlockState;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.mod.modules.player.SpeedMineModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;
public class AutoCityModule extends Module {
   public static final List<Block> listValue = List.of(
      Blocks.OBSIDIAN,
      Blocks.ENDER_CHEST,
      Blocks.NETHERITE_BLOCK,
      Blocks.CRYING_OBSIDIAN,
      Blocks.RESPAWN_ANCHOR,
      Blocks.ANCIENT_DEBRIS,
      Blocks.ANVIL,
      Blocks.CHIPPED_ANVIL,
      Blocks.DAMAGED_ANVIL
   );
   public static AutoCityModule INSTANCE;
   public final Setting<Double> targetRangeSetting = this.addNumber("TargetRange", 6.0, 0.0, 8.0, 0.1);
   public final Setting<Double> rangeSetting = this.addNumber("Range", 6.0, 0.0, 8.0, 0.1);
   public final Setting<Boolean> burrowSetting = this.addBoolean("Burrow", true);
   public final Setting<Boolean> headSetting = this.addBoolean("Head", false);
   public final Setting<Boolean> faceSetting = this.addBoolean("Face", true);
   public final Setting<Boolean> downSetting = this.addBoolean("Down", false);
   public final Setting<Boolean> webSetting = this.addBoolean("Web", true);
   public final Setting<Boolean> surroundSetting = this.addBoolean("Surround", true);
   public final Setting<Boolean> priorityOwnSetting = this.addBoolean("PriorityOwn", true);
   public final Setting<Boolean> forceDoubleSetting = this.addBoolean("ForceDouble", true);

   public AutoCityModule() {
      super("AutoCity", "Break Enemy's burrow or surround.", Category.COMBAT);
      INSTANCE = this;
   }

   @Subscribe
   public void onClientTickEvent(ClientTickEvent event) {
      if (!isNotInGame() && SpeedMineModule.INSTANCE != null && SpeedMineModule.INSTANCE.isEnabled()) {
         if (AutoCevModule.INSTANCE == null || !AutoCevModule.INSTANCE.isEnabled()) {
            if (!(Boolean)this.priorityOwnSetting.getValue() || !SpeedMineModule.INSTANCE.isDoubleBreakActive()) {
               PlayerEntity player = this.findTargetPlayer();
               if (player != null) {
                  this.processCityTarget(player);
               }
            }
         }
      }
   }

   private void processCityTarget(PlayerEntity player) {
      BlockPos pos = SpeedMineModule.getTargetBlockPos();
      BlockPos pos2 = SpeedMineModule.blockPos;
      boolean flag = pos != null && !mc.world.getBlockState(pos).isAir();
      boolean flag2 = pos2 != null && !mc.world.getBlockState(pos2).isAir() && !pos2.equals(pos);
      if (!flag || !flag2) {
         boolean flag3 = false;
         if (flag) {
            double[] values = new double[]{-0.8, 0.3, 1.1};
            double[] values2 = new double[]{0.3, -0.3};

            for (PlayerEntity player2 : this.collectNearbyPlayers()) {
               for (double value : values) {
                  boolean flag4 = value != -0.8 && value != 0.3;

                  for (double value2 : values2) {
                     for (double value3 : values2) {
                        BlockPos pos3 = BlockPos.ofFloored(player2.getX() + value2, player2.getY() + value, player2.getZ() + value3);
                        if (pos3.equals(pos) && this.isWithinCityRange(pos3, flag4)) {
                           flag3 = true;
                           break;
                        }
                     }
                  }
               }
            }
         }

         if ((Boolean)this.forceDoubleSetting.getValue() || !flag3) {
            double[] values3 = new double[]{0.3, -0.3};
            ArrayList<Float> list = new ArrayList<>();
            if ((Boolean)this.downSetting.getValue()) {
               list.add(-0.8F);
            }

            if ((Boolean)this.headSetting.getValue()) {
               list.add(2.3F);
            }

            if ((Boolean)this.burrowSetting.getValue()) {
               list.add(0.3F);
            }

            if ((Boolean)this.faceSetting.getValue()) {
               list.add(1.1F);
            }

            for (float value4 : list) {
               boolean flag5 = value4 != -0.8F && value4 != 0.3F;

               for (double value5 : values3) {
                  BlockPos pos4 = BlockPos.ofFloored(player.getX() + value5, player.getY() + (double)value4, player.getZ() + value5);
                  if (this.isTrapdoorBlock(pos4, flag5)) {
                     SpeedMineModule.INSTANCE.damageBlock(pos4);
                     return;
                  }
               }
            }

            for (float value6 : list) {
               boolean flag6 = value6 != -0.8F && value6 != 0.3F;

               for (double value7 : values3) {
                  for (double value8 : values3) {
                     BlockPos pos5 = BlockPos.ofFloored(player.getX() + value8, player.getY() + (double)value6, player.getZ() + value7);
                     if (this.isTrapdoorBlock(pos5, flag6)) {
                        SpeedMineModule.INSTANCE.damageBlock(pos5);
                        return;
                     }
                  }
               }
            }

            if ((Boolean)this.surroundSetting.getValue()) {
               BlockPos pos6 = player.getBlockPos();

               for (Direction dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                  BlockPos pos7 = pos6.offset(dir);
                  if (mc.player.getEyePos().distanceTo(Vec3d.ofCenter(pos7)) <= (Double)this.rangeSetting.getValue()
                     && (mc.world.getBlockState(pos7).isAir() || pos7.equals(pos))
                     && this.hasHardSupport(pos7, false)
                     && !pos7.equals(pos2)) {
                     return;
                  }
               }

               ArrayList<BlockPos> list2 = new ArrayList<>();

               for (Direction dir2 : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                  BlockPos pos8 = pos6.offset(dir2);
                  if (mc.player.getEyePos().distanceTo(Vec3d.ofCenter(pos8)) <= (Double)this.rangeSetting.getValue()
                     && this.isTrapdoorBlock(pos8, true)
                     && this.hasHardSupport(pos8, true)
                     && !this.isScaffoldRequired(pos8)) {
                     list2.add(pos8);
                  }
               }

               if (!list2.isEmpty()) {
                  BlockPos pos9 = list2.stream().min(Comparator.comparingDouble(AutoCityModule::distanceSqToEye)).orElse(null);
                  if (pos9 != null) {
                     SpeedMineModule.INSTANCE.damageBlock(pos9);
                     return;
                  }
               } else {
                  for (Direction dir3 : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                     BlockPos pos10 = pos6.offset(dir3);
                     if (mc.player.getEyePos().distanceTo(Vec3d.ofCenter(pos10)) <= (Double)this.rangeSetting.getValue()
                        && this.isTrapdoorBlock(pos10, true)
                        && this.hasHardSupport(pos10, false)) {
                        list2.add(pos10);
                     }
                  }

                  if (!list2.isEmpty()) {
                     BlockPos pos11 = list2.stream().min(Comparator.comparingDouble(AutoCityModule::distanceSqToEyeFallback)).orElse(null);
                     if (pos11 != null) {
                        SpeedMineModule.INSTANCE.damageBlock(pos11);
                     }
                  }
               }
            }
         }
      }
   }

   private boolean isTrapdoorBlock(BlockPos pos, boolean flag) {
      if (pos == null) {
         return false;
      } else {
         BlockState state = mc.world.getBlockState(pos);
         if (state.getBlock() instanceof TrapdoorBlock && pos.equals(SpeedMineModule.getTargetBlockPos())) {
            return false;
         } else if (pos.equals(SpeedMineModule.getTargetBlockPos())) {
            return false;
         } else {
            return pos.equals(SpeedMineModule.blockPos) ? false : this.isWithinCityRange(pos, flag) && SpeedMineModule.INSTANCE.resolveDirection(pos) != null;
         }
      }
   }

   private boolean isWithinCityRange(BlockPos pos, boolean flag) {
      if (mc.player.getEyePos().distanceTo(Vec3d.ofCenter(pos)) > (Double)SpeedMineModule.INSTANCE.range.getValue()) {
         return false;
      } else if (SpeedMineModule.INSTANCE.resolveDirection(pos) == null) {
         return false;
      } else {
         Block block = mc.world.getBlockState(pos).getBlock();
         return listValue.contains(block) ? true : flag && (Boolean)this.webSetting.getValue() && block == Blocks.COBWEB;
      }
   }

   public boolean hasHardSupport(BlockPos pos, boolean flag) {
      BlockPos pos2 = pos.down();
      Block block = mc.world.getBlockState(pos2).getBlock();
      if (flag && block != Blocks.BEDROCK && block != Blocks.OBSIDIAN) {
         return false;
      } else {
         return !mc.world.getBlockState(pos.up()).isAir()
            ? this.isAirSpaceClear(pos)
            : this.isAirSpaceClear(pos) && this.isAirSpaceClear(pos.up());
      }
   }

   private boolean isAirSpaceClear(BlockPos pos) {

      for (Entity entity : mc.world.getEntitiesByClass(Entity.class, new Box(pos), Entity::isAlive)) {
         if (!(entity instanceof ItemEntity) && !(entity instanceof ExperienceOrbEntity) && !(entity instanceof EndCrystalEntity) && !(entity instanceof ArmorStandEntity)) {
            return false;
         }
      }

      return true;
   }

   private boolean isScaffoldRequired(BlockPos pos) {
      BlockPos pos2 = BlockPos.ofFloored(
         mc.player.getX(), mc.player.getY() + 0.5, mc.player.getZ()
      );

      for (Direction dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
         if (pos2.offset(dir).equals(pos)) {
            return true;
         }
      }

      return false;
   }

   private PlayerEntity findTargetPlayer() {
      PlayerEntity player = null;
      double value = (Double)this.targetRangeSetting.getValue();

      for (PlayerEntity player2 : this.collectNearbyPlayers()) {
         double value2 = (double)mc.player.distanceTo(player2);
         if (value2 < value) {
            player = player2;
            value = value2;
         }
      }

      return player;
   }

   private List<PlayerEntity> collectNearbyPlayers() {
      ArrayList<PlayerEntity> list = new ArrayList<>();
      double value = (Double)this.targetRangeSetting.getValue() * (Double)this.targetRangeSetting.getValue();

      for (PlayerEntity player : mc.world.getPlayers()) {
         if (player != mc.player
            && player.isAlive()
            && !player.isSpectator()
            && !player.isCreative()
            && (lalahack.LaLaHack.friendManager == null || !lalahack.LaLaHack.friendManager.isFriend(player))
            && mc.player.squaredDistanceTo(player) <= value) {
            list.add(player);
         }
      }

      return list;
   }

   private static double distanceSqToEyeFallback(BlockPos pos) {
      return pos.getSquaredDistance(mc.player.getEyePos());
   }

   private static double distanceSqToEye(BlockPos pos) {
      return pos.getSquaredDistance(mc.player.getEyePos());
   }
}
