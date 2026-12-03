package lalahack.mod.modules.combat;

import bichi.event.system.Subscribe;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.thrown.ExperienceBottleEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.EntityPose;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.mod.modules.player.SpeedMineModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.placement.PlaceStatus2;
import lalahack.mod.settings.enums.combat.rotation.rotation_mode.RotateMode3_0625;
import lalahack.mod.settings.enums.combat.rotation.rotation_mode.RotateMode6;
import lalahack.mod.settings.enums.combat.rotation.swing.SwingMode9;
import lalahack.mod.settings.enums.combat.rotation.switching.general.SwitchMode6;
import lalahack.mod.settings.enums.combat.rotation.switching.rotation.RotateModeSwitchMap4;
import lalahack.mod.settings.enums.general.PendingBlockPlacement;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.domain.world.BlockUtil;
import lalahack.util.entity.combat.HitboxPredictionUtil;
import lalahack.util.entity.world.BlockMaterial;
import lalahack.util.misc.game.BlockMaterial2;
import lalahack.util.misc.game.MotionPrediction;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.enums.SwitchResult;
import lalahack.util.types.enums.TargetMode;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public final class AutoTrapModule extends Module {
   public static AutoTrapModule autoTrapModule;
   public final Setting<Long> delaySetting = this.addNumber("Delay", 100L, 0L, 500L, 1L);
   public final Setting<TargetMode> targetModeSetting = this.addEnum("TargetMode", TargetMode.SINGLE);
   public final Setting<BlockMaterial> blockForHeadSetting = this.addEnum("BlockForHead", BlockMaterial.OBSIDIAN);
   public final Setting<Double> placeRangeSetting = this.addNumber("PlaceRange", 6.0, 1.0, 6.0, 0.1);
   public final Setting<Integer> blocksPerSetting = this.addNumber("BlocksPer", 8, 1, 8);
   public final Setting<Integer> predictTicksSetting = this.addNumber("PredictTicks", 4, 0, 50);
   public final Setting<Boolean> rotateSetting = this.addBoolean("Rotate", false);
   public final Setting<RotateMode6> rotateModeSetting = this.addEnum("RotateMode", RotateMode6.SMOOTH);
   public final Setting<Boolean> yawStepSetting = this.addBoolean("YawStep", false);
   public final Setting<Boolean> fallFlyingSetting = this.addBoolean("FallFlying", true);
   public final Setting<Double> stepsSetting = this.addNumber("Steps", 0.05, 0.0, 1.0, 0.01);
   public final Setting<Boolean> onlyLookingSetting = this.addBoolean("OnlyLooking", true);
   public final Setting<Double> fovSetting = this.addNumber("Fov", 20.0, 0.0, 360.0, 0.1);
   public final Setting<Integer> prioritySetting = this.addNumber("Priority", 10, 0, 100);
   public final Setting<Boolean> autoDisableSetting = this.addBoolean("AutoDisable", false);
   public final Setting<Double> rangeSetting = this.addNumber("Range", 5.3, 1.0, 8.0, 0.1);
   public final Setting<Boolean> detectMiningSetting = this.addBoolean("DetectMining", true);
   public final Setting<Boolean> helperSetting = this.addBoolean("Helper", true);
   public final Setting<SwitchMode6> switchModeSetting = this.addEnum("SwitchMode", SwitchMode6.INVENTORY);
   public final Setting<SwingMode9> swingSetting = this.addEnum("Swing", SwingMode9.PACKET);
   public final Setting<Boolean> onlyCrawlingSetting = this.addBoolean("OnlyCrawling", false);
   public final Setting<Boolean> checkElytraSetting = this.addBoolean("CheckElytra", false);
   public final Setting<Boolean> extendSetting = this.addBoolean("Extend", true);
   public final Setting<Boolean> antiStepSetting = this.addBoolean("AntiStep", true);
   public final Setting<Boolean> onlyBreakSetting = this.addBoolean("OnlyBreak", false);
   public final Setting<Boolean> antiVClipSetting = this.addBoolean("AntiVClip", true);
   public final Setting<Integer> vClipHeightSetting = this.addNumber("VClipHeight", 4, 3, 10);
   public final Setting<Boolean> headSetting = this.addBoolean("Head", true);
   public final Setting<Boolean> headExtendSetting = this.addBoolean("HeadExtend", true);
   public final Setting<Boolean> chestUpSetting = this.addBoolean("ChestUp", true);
   public final Setting<Boolean> onlyBreakingSetting = this.addBoolean("OnlyBreaking", false);
   public final Setting<Boolean> chestSetting = this.addBoolean("Chest", true);
   public final Setting<Boolean> onlyGroundSetting = this.addBoolean("OnlyGround", false);
   public final Setting<Boolean> ignoreCrawlingSetting = this.addBoolean("IgnoreCrawling", false);
   public final Setting<Boolean> legsSetting = this.addBoolean("Legs", true);
   public final Setting<Boolean> legAnchorSetting = this.addBoolean("LegAnchor", true);
   public final Setting<Boolean> downSetting = this.addBoolean("Down", false);
   public final Setting<Boolean> onlyHoleSetting = this.addBoolean("OnlyHole", false);
   public final Setting<Boolean> skipBedrockHoleSetting = this.addBoolean("SkipBedrockHole", true);
   public final Setting<Boolean> breakSetting = this.addBoolean("Break", true);
   public final Setting<Boolean> usingPauseSetting = this.addBoolean("UsingPause", true);
   public final Setting<Boolean> selfGroundSetting = this.addBoolean("SelfGround", false);
   private final StopwatchTimer stopwatch = new StopwatchTimer();
   private final Set setValue = new HashSet();
   private final Set plannedPositions = new LinkedHashSet();
   private PlayerEntity targetPlayer;
   private PendingBlockPlacement pendingBlockPlacement;
   private int countValue;

   public AutoTrapModule() {
      super("AutoTrap", "Traps nearby enemies with configurable block layers.", Category.COMBAT);
      autoTrapModule = this;
      this.initSettingsVisibility();
   }

   @Override
   public int getEventPriority(Class type) {
      return type == ClientTickEvent.class ? 750 : 0;
   }

   private void initSettingsVisibility() {
      this.rotateModeSetting.setVisibility(this::rotateModeVisibility);
      this.yawStepSetting.setVisibility(this::yawStepVisibility);
      this.yawStepSetting.setParent(this.rotateSetting);
      this.fallFlyingSetting.setVisibility(this::fallFlyingVisibility);
      this.fallFlyingSetting.setParent(this.yawStepSetting);
      this.stepsSetting.setVisibility(this::stepsVisibility);
      this.stepsSetting.setParent(this.yawStepSetting);
      this.onlyLookingSetting.setVisibility(this::onlyLookingVisibility);
      this.onlyLookingSetting.setParent(this.yawStepSetting);
      this.fovSetting.setVisibility(this::fovVisibility);
      this.fovSetting.setParent(this.onlyLookingSetting);
      this.prioritySetting.setVisibility(this::priorityVisibility);
      this.prioritySetting.setParent(this.yawStepSetting);
      this.checkElytraSetting.setParent(this.onlyCrawlingSetting);
      this.onlyBreakSetting.setParent(this.antiStepSetting);
      this.vClipHeightSetting.setParent(this.antiVClipSetting);
      this.onlyBreakingSetting.setParent(this.chestUpSetting);
      this.onlyGroundSetting.setParent(this.chestSetting);
      this.ignoreCrawlingSetting.setParent(this.chestSetting);
      this.legAnchorSetting.setParent(this.legsSetting);
   }

   @Override
   public void onEnable() {
      this.targetPlayer = null;
      this.pendingBlockPlacement = null;
      this.countValue = 0;
      this.setValue.clear();
      this.plannedPositions.clear();
      this.stopwatch.setElapsedMillis((Long)this.delaySetting.getValue());
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }
   }

   @Override
   public void onDisable() {
      this.targetPlayer = null;
      this.pendingBlockPlacement = null;
      this.countValue = 0;
      this.setValue.clear();
      this.plannedPositions.clear();
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.revertOwned(this);
      }
   }

   @Override
   public String getDisplayInfo() {
      return this.targetPlayer == null ? null : this.targetPlayer.getDisplayName().getString();
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (!isNotInGame() && mc.interactionManager != null) {
         if (this.pendingBlockPlacement != null) {
            if (this.isPendingPlacementValid(this.pendingBlockPlacement)) {
               return;
            }

            this.pendingBlockPlacement = null;
            if (lalahack.LaLaHack.rotationManager != null) {
               lalahack.LaLaHack.rotationManager.cancel(this);
            }
         }

         if (!(Boolean)this.selfGroundSetting.getValue() || mc.player.isOnGround()) {
            if (!(Boolean)this.usingPauseSetting.getValue() || !mc.player.isUsingItem()) {
               if (this.stopwatch.hasElapsed((Long)this.delaySetting.getValue())) {
                  this.setValue.clear();
                  this.plannedPositions.clear();
                  this.countValue = 0;
                  this.targetPlayer = null;
                  if (this.targetModeSetting.getValue() == TargetMode.SINGLE) {
                     PlayerEntity player = this.getNearestPlayer();
                     if (player == null) {
                        if ((Boolean)this.autoDisableSetting.getValue()) {
                           this.syncState();
                        }
                     } else {
                        this.targetPlayer = player;
                        this.tryTrapTarget(player);
                     }
                  } else {
                     List<PlayerEntity> list = this.getNearbyPlayers();
                     if (list.isEmpty()) {
                        if ((Boolean)this.autoDisableSetting.getValue()) {
                           this.syncState();
                        }
                     } else {
                        for (PlayerEntity player3 : list) {
                           if (this.pendingBlockPlacement != null || this.countValue >= (Integer)this.blocksPerSetting.getValue()) {
                              return;
                           }

                           this.targetPlayer = player3;
                           this.tryTrapTarget(player3);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void tryTrapTarget(PlayerEntity player) {
      BlockPos pos = player.getBlockPos();
      if (!(Boolean)this.onlyHoleSetting.getValue() || this.isSurroundedHole(pos)) {
         if (!(Boolean)this.skipBedrockHoleSetting.getValue() || !this.isOnBedrock(player)) {
            if (!(Boolean)this.onlyCrawlingSetting.getValue() || this.isCrawling(player) || this.isElytraTarget(player)) {
               Vec3d vec = this.getPredictedPos(player);
               this.tryQueuePlacement(player, BlockPos.ofFloored(vec.x, vec.y, vec.z));
            }
         }
      }
   }

   private void tryQueuePlacement(PlayerEntity player, BlockPos pos) {
      if (pos != null && this.pendingBlockPlacement == null && this.countValue < (Integer)this.blocksPerSetting.getValue()) {
         if (this.setValue.add(pos.toImmutable())) {
            boolean flag = this.isCrawling(player);
            int index = flag ? 1 : 2;
            int index2 = flag ? 0 : 1;
            if ((Boolean)this.legsSetting.getValue()) {
               for (Direction dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                  BlockPos pos2 = pos.offset(dir);
                  if (this.isPlacePending(this.tryPlaceMaterial(pos2, this.legAnchorSetting.getValue() ? BlockMaterial2.ANCHOR : BlockMaterial2.OBSIDIAN))) {
                     return;
                  }

                  if (this.canPlaceTrap(pos2) && this.isPlacePending(this.placeObsidian(this.findHelperPos(pos2, null)))) {
                     return;
                  }
               }
            }

            if ((Boolean)this.headExtendSetting.getValue()) {
               for (int index3 : new int[]{1, 0, -1}) {
                  for (int index4 : new int[]{1, 0, -1}) {
                     BlockPos pos3 = pos.add(index4, 0, index3);
                     if (this.isTargetOverlappingBlock(player, pos3) && this.isPlacePending(this.tryPlaceMaterial(pos3.up(index), this.getHeadBlockMaterial()))) {
                        return;
                     }
                  }
               }
            }

            if ((Boolean)this.headSetting.getValue()) {
               BlockPos pos4 = pos.up(index);
               if (this.isInPlaceRange(pos4) && BlockUtil.findDirection(pos4, (Double)this.placeRangeSetting.getValue()) == null) {
                  BlockPos pos5 = this.findHelperPos(pos4, null);
                  if (pos5 != null && this.isPlacePending(this.placeObsidian(pos5))) {
                     return;
                  }

                  if (pos5 == null && this.isPlacePending(this.placeObsidianRing(pos, index2))) {
                     return;
                  }
               }

               if (this.isPlacePending(this.tryPlaceMaterial(pos4, this.getHeadBlockMaterial()))) {
                  return;
               }
            }

            if ((Boolean)this.antiStepSetting.getValue() && (!(Boolean)this.onlyBreakSetting.getValue() || this.isSpeedMineTarget(pos.up(index)))) {
               BlockPos pos6 = pos.up(3);
               if (this.canPlaceTrap(pos6) && this.isPlacePending(this.placeObsidian(this.findHelperPos(pos6, Direction.DOWN)))) {
                  return;
               }

               if (this.isPlacePending(this.placeObsidian(pos6))) {
                  return;
               }
            }

            if ((Boolean)this.antiVClipSetting.getValue()) {
               for (int i = index + 1; i <= this.vClipHeightSetting.getValue(); i++) {
                  BlockPos pos7 = pos.up(i);
                  if (!this.isInPlaceRange(pos7)) {
                     break;
                  }

                  if (this.canPlaceTrap(pos7) && this.isPlacePending(this.placeObsidian(this.findHelperPos(pos7, Direction.DOWN)))) {
                     return;
                  }

                  if (this.isPlacePending(this.placeObsidian(pos7))) {
                     return;
                  }
               }
            }

            if ((Boolean)this.downSetting.getValue()) {
               BlockPos pos8 = pos.down();
               if (this.isPlacePending(this.placeObsidian(pos8))) {
                  return;
               }

               if (this.canPlaceTrap(pos8) && this.isPlacePending(this.placeObsidian(this.findHelperPos(pos8, null)))) {
                  return;
               }
            }

            if ((Boolean)this.chestUpSetting.getValue()) {
               for (Direction dir2 : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                  if (!(Boolean)this.onlyBreakingSetting.getValue() || this.isSpeedMineTarget(pos.up(index))) {
                     BlockPos pos9 = pos.offset(dir2).up(index);
                     if (this.isPlacePending(this.placeObsidian(pos9))) {
                        return;
                     }

                     if (this.canPlaceTrap(pos9) && this.isPlacePending(this.placeObsidian(this.findHelperPos(pos9, null)))) {
                        return;
                     }

                     if (this.canPlaceTrap(pos9.down()) && this.isPlacePending(this.placeObsidian(this.findHelperPos(pos9.down(), null)))) {
                        return;
                     }
                  }
               }
            }

            if ((Boolean)this.chestSetting.getValue()
               && (!(Boolean)this.onlyGroundSetting.getValue() || player.isOnGround())
               && (!(Boolean)this.ignoreCrawlingSetting.getValue() || !flag)) {
               for (Direction dir3 : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                  BlockPos pos10 = pos.offset(dir3).up(index2);
                  if (this.isPlacePending(this.placeObsidian(pos10))) {
                     return;
                  }

                  if (this.canPlaceTrap(pos10) && this.isPlacePending(this.placeObsidian(this.findHelperPos(pos10, null)))) {
                     return;
                  }

                  if (this.canPlaceTrap(pos10.down()) && this.isPlacePending(this.placeObsidian(this.findHelperPos(pos10.down(), null)))) {
                     return;
                  }
               }
            }

            if ((Boolean)this.extendSetting.getValue()) {
               for (int index5 : new int[]{1, 0, -1}) {
                  for (int index6 : new int[]{1, 0, -1}) {
                     BlockPos pos11 = pos.add(index5, 0, index6);
                     if (this.isTargetOverlappingBlock(player, pos11)) {
                        this.tryQueuePlacement(player, pos11);
                     }

                     if (this.pendingBlockPlacement != null || this.countValue >= (Integer)this.blocksPerSetting.getValue()) {
                        return;
                     }
                  }
               }
            }
         }
      }
   }

   private PlaceStatus2 placeObsidianRing(BlockPos pos, int index) {

      for (Direction dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
         BlockPos pos2 = pos.offset(dir).up(index);
         if (this.needsPlacement(pos2)) {
            return this.placeObsidian(pos2);
         }
      }

      for (Direction dir2 : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
         BlockPos pos3 = pos.offset(dir2).up(index).down();
         if (this.needsPlacement(pos3)) {
            return this.placeObsidian(pos3);
         }
      }

      return PlaceStatus2.SKIPPED;
   }

   private PlaceStatus2 placeObsidian(BlockPos pos) {
      return this.tryPlaceMaterial(pos, BlockMaterial2.OBSIDIAN);
   }

   private PlaceStatus2 tryPlaceMaterial(BlockPos pos, BlockMaterial2 blockMaterial2) {
      if (pos != null && this.pendingBlockPlacement == null && this.countValue < (Integer)this.blocksPerSetting.getValue()) {
         BlockPos pos2 = pos.toImmutable();
         if (!this.plannedPositions.contains(pos2) && (!(Boolean)this.detectMiningSetting.getValue() || !this.isSpeedMineTarget(pos2)) && this.needsPlacement(pos2)) {
            BlockMaterial2 blockMaterial22 = this.resolveFallbackMaterial(blockMaterial2);
            if (blockMaterial22 == null) {
               return PlaceStatus2.SKIPPED;
            } else {
               Direction dir = BlockUtil.findDirection(pos2, (Double)this.placeRangeSetting.getValue());
               if (dir == null) {
                  return PlaceStatus2.SKIPPED;
               } else {
                  Vec3d vec = BlockUtil.getPlacementVec(pos2, dir);
                  this.plannedPositions.add(pos2);
                  if (this.isWithinFov(vec)) {
                     return PlaceStatus2.PENDING;
                  } else {
                     RotateMode3_0625 rotateMode3_0625 = this.getRotationMode();
                     PendingBlockPlacement pendingBlockPlacement2 = new PendingBlockPlacement(pos2, dir, blockMaterial22);
                     if (rotateMode3_0625 == RotateMode3_0625.NONE) {
                        return this.validatePendingPlacement(pendingBlockPlacement2) ? PlaceStatus2.PLACED : PlaceStatus2.SKIPPED;
                     } else if (rotateMode3_0625 == RotateMode3_0625.C06) {
                        boolean[] value = new boolean[]{false};
                        lalahack.LaLaHack.rotationManager.rotateOnTick(AimRotation.fromVec(vec), this.getRotationPriority(), () -> this.validateAfterRotateOnTick(value, pendingBlockPlacement2));
                        return value[0] ? PlaceStatus2.PLACED : PlaceStatus2.SKIPPED;
                     } else {
                        this.pendingBlockPlacement = pendingBlockPlacement2;
                        lalahack.LaLaHack.rotationManager
                           .rotate(
                              AimRotation.fromVec(vec), this.getRotationPriority(), () -> this.validateAndClearPending(pendingBlockPlacement2), rotateMode3_0625.toRotateMode(), this, () -> this.checkPendingPlacementValid(pendingBlockPlacement2)
                           );
                        return PlaceStatus2.PENDING;
                     }
                  }
               }
            }
         } else {
            return PlaceStatus2.SKIPPED;
         }
      } else {
         return PlaceStatus2.SKIPPED;
      }
   }

   private boolean validatePendingPlacement(PendingBlockPlacement pendingBlockPlacement2) {
      if (this.isEnabled() && !isNotInGame() && this.needsPlacement(pendingBlockPlacement2.getBlockPos())) {
         if ((Boolean)this.breakSetting.getValue()) {
            this.breakCrystalsAround(pendingBlockPlacement2.getBlockPos());
         }

         SwitchMode switchMode = this.resolveSwitchMode();
         if (lalahack.LaLaHack.itemSwitchManager == null) {
            return false;
         } else {
            SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(stack -> this.matchesPendingMaterial(pendingBlockPlacement2, stack), switchMode, this);
            if (!switchResult.isSuccess()) {
               return false;
            } else {
               boolean flag;
               try {
                  if (this.isStackForMaterial(mc.player.getMainHandStack(), pendingBlockPlacement2.getBlockMaterial2())) {
                     flag = BlockUtil.tryPlaceBlock(pendingBlockPlacement2.getBlockPos(), false, Hand.MAIN_HAND, true, pendingBlockPlacement2.getDirection());
                     if (flag) {
                        this.swingHand(Hand.MAIN_HAND);
                        this.countValue++;
                        this.stopwatch.reset();
                     }

                     return flag;
                  }

                  flag = false;
               } finally {
                  lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
               }

               return flag;
            }
         }
      } else {
         return false;
      }
   }

   private boolean isPendingPlacementValid(PendingBlockPlacement pendingBlockPlacement2) {
      return this.isEnabled()
         && pendingBlockPlacement2 != null
         && this.pendingBlockPlacement == pendingBlockPlacement2
         && this.needsPlacement(pendingBlockPlacement2.getBlockPos())
         && this.resolveFallbackMaterial(pendingBlockPlacement2.getBlockMaterial2()) != null
         && BlockUtil.findDirection(pendingBlockPlacement2.getBlockPos(), (Double)this.placeRangeSetting.getValue()) != null;
   }

   private boolean isWithinFov(Vec3d vec) {
      if (this.shouldSmoothRotate() && (Boolean)this.onlyLookingSetting.getValue() && lalahack.LaLaHack.rotationManager != null) {
         AimRotation aimRotation = AimRotation.fromVec(vec);
         if (lalahack.LaLaHack.rotationManager.isRotationWithinThreshold(aimRotation, ((Double)this.fovSetting.getValue()).floatValue())) {
            return false;
         } else {
            float value = ((Double)this.stepsSetting.getValue()).floatValue();
            float value2 = lalahack.LaLaHack.rotationManager.getRotationSpeed();
            float value3 = lalahack.LaLaHack.rotationManager.getRotationStep();
            AimRotation aimRotation2 = new AimRotation(value2 + MathHelper.wrapDegrees(aimRotation.getAmount() - value2) * value, value3 + (aimRotation.getAmount2() - value3) * value);
            lalahack.LaLaHack.rotationManager.rotate(aimRotation2, this.getRotationPriority(), AutoTrapModule::noopRotationStep, RotateMode.SMOOTH, this, this::isEnabled);
            return true;
         }
      } else {
         return false;
      }
   }

   private boolean isPlacePending(PlaceStatus2 placeStatus2) {
      return placeStatus2 == PlaceStatus2.PENDING || this.pendingBlockPlacement != null || this.countValue >= (Integer)this.blocksPerSetting.getValue();
   }

   private BlockPos findHelperPos(BlockPos pos, Direction dir) {
      if ((Boolean)this.helperSetting.getValue() && pos != null) {
         for (Direction dir2 : Direction.values()) {
            if (dir2 != dir) {
               BlockPos pos2 = pos.offset(dir2);
               if ((!(Boolean)this.detectMiningSetting.getValue() || !this.isSpeedMineTarget(pos2)) && this.needsPlacement(pos2)) {
                  return pos2;
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private boolean canPlaceTrap(BlockPos pos) {
      return pos != null && this.isInPlaceRange(pos) && BlockUtil.findDirection(pos, (Double)this.placeRangeSetting.getValue()) == null;
   }

   private boolean needsPlacement(BlockPos pos) {
      return pos != null && this.isInPlaceRange(pos) && !this.isBlockOccupied(pos) && BlockUtil.findDirection(pos, (Double)this.placeRangeSetting.getValue()) != null;
   }

   private boolean isInPlaceRange(BlockPos pos) {
      return pos != null && mc.world.getBlockState(pos).isReplaceable()
         ? mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos))
            <= (Double)this.placeRangeSetting.getValue() * (Double)this.placeRangeSetting.getValue()
         : false;
   }

   private boolean isBlockOccupied(BlockPos pos) {

      for (Entity entity : mc.world.getEntitiesByClass(Entity.class, new Box(pos), Entity::isAlive)) {
         if (!(entity instanceof ItemEntity)
            && !(entity instanceof ExperienceOrbEntity)
            && !(entity instanceof ExperienceBottleEntity)
            && !(entity instanceof PersistentProjectileEntity)
            && (!(entity instanceof EndCrystalEntity) || !(Boolean)this.breakSetting.getValue())) {
            return true;
         }
      }

      return false;
   }

   private void breakCrystalsAround(BlockPos pos) {
      if (!(Boolean)this.usingPauseSetting.getValue() || !mc.player.isUsingItem()) {
         for (EndCrystalEntity crystal : mc.world.getEntitiesByClass(EndCrystalEntity.class, new Box(pos), Entity::isAlive)) {
            if (!(mc.player.squaredDistanceTo(crystal) > 36.0)) {
               mc.interactionManager.attackEntity(mc.player, crystal);
               this.swingHand(Hand.MAIN_HAND);
            }
         }
      }
   }

   private BlockMaterial2 getHeadBlockMaterial() {
      return switch (this.blockForHeadSetting.getValue().ordinal()) {
         case 0 -> BlockMaterial2.OBSIDIAN; case 1 -> BlockMaterial2.ANCHOR;
         case 2 -> BlockMaterial2.WEB; case 3 -> BlockMaterial2.CONCRETE;
         default -> throw new MatchException(null, null);
      };
   }

   private BlockMaterial2 resolveFallbackMaterial(BlockMaterial2 blockMaterial2) {
      if (blockMaterial2 != BlockMaterial2.OBSIDIAN && this.hasMaterialAvailable(blockMaterial2)) {
         return blockMaterial2;
      } else {
         return this.hasMaterialAvailable(BlockMaterial2.OBSIDIAN) ? BlockMaterial2.OBSIDIAN : null;
      }
   }

   private boolean hasMaterialAvailable(BlockMaterial2 blockMaterial2) {
      if (this.isStackForMaterial(mc.player.getMainHandStack(), blockMaterial2)) {
         return true;
      } else {
         SwitchMode switchMode = this.resolveSwitchMode();
         if (switchMode == SwitchMode.NONE) {
            return false;
         } else {
            int index = switchMode == SwitchMode.INVENTORY ? 36 : 9;

            for (int i = 0; i < index; i++) {
               if (this.isStackForMaterial(mc.player.getInventory().getStack(i), blockMaterial2)) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   private boolean isStackForMaterial(ItemStack param1, BlockMaterial2 param2) {
      if (param1 == null || param1.isEmpty()) return false;
      return switch (param2) {
         case OBSIDIAN -> param1.isOf(Items.OBSIDIAN);
         case ANCHOR -> param1.isOf(Items.RESPAWN_ANCHOR);
         case WEB -> param1.isOf(Items.COBWEB);
         case CONCRETE -> param1.getItem() instanceof net.minecraft.item.BlockItem block && block.getBlock() instanceof net.minecraft.block.ConcretePowderBlock;
      };
   }

   private PlayerEntity getNearestPlayer() {
      PlayerEntity player = null;
      double value = 1.7976931348623157E308;

      for (PlayerEntity player3 : this.getNearbyPlayers()) {
         double value2 = mc.player.squaredDistanceTo(player3);
         if (value2 < value) {
            value = value2;
            player = player3;
         }
      }

      return player;
   }

   private List<PlayerEntity> getNearbyPlayers() {
      double value = (Double)this.rangeSetting.getValue();
      double value2 = value * value;
      ArrayList<PlayerEntity> list = new ArrayList<>();

      for (PlayerEntity player : mc.world.getEntitiesByClass(PlayerEntity.class, mc.player.getBoundingBox().expand(value), Entity::isAlive)) {
         if (player != mc.player
            && !player.isSpectator()
            && !player.isCreative()
            && (lalahack.LaLaHack.friendManager == null || !lalahack.LaLaHack.friendManager.isFriend(player))
            && mc.player.squaredDistanceTo(player) <= value2) {
            list.add(player);
         }
      }

      return list;
   }

   private Vec3d getPredictedPos(PlayerEntity player) {
      int index = (Integer)this.predictTicksSetting.getValue();
      if (index <= 0) {
         return player.getEntityPos();
      } else {
         Box box = HitboxPredictionUtil.predictHitbox(mc.world, player, index, new MotionPrediction(false, 1.0, 1.0, 1.0));
         return new Vec3d((box.minX + box.maxX) * 0.5, box.minY, (box.minZ + box.maxZ) * 0.5);
      }
   }

   private boolean isElytraTarget(PlayerEntity player) {
      return (Boolean)this.checkElytraSetting.getValue()
         && player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)
         && (mc.player.getY() >= player.getY() + 1.0 || player.isGliding());
   }

   private boolean isTargetOverlappingBlock(PlayerEntity player, BlockPos pos) {
      return pos != null && !mc.player.getBoundingBox().intersects(new Box(pos)) && player.getBoundingBox().intersects(new Box(pos));
   }

   private boolean isCrawling(PlayerEntity player) {
      return player.getPose() == EntityPose.SWIMMING && !player.isTouchingWater();
   }

   private boolean isSpeedMineTarget(BlockPos pos) {
      return pos != null && (pos.equals(SpeedMineModule.getTargetBlockPos()) || pos.equals(SpeedMineModule.blockPos));
   }

   private boolean isSurroundedHole(BlockPos pos) {
      int count = 0;

      for (Direction dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
         if (this.isHardBlock(pos.offset(dir))) {
            count++;
         }
      }

      return count > 3 && !mc.world.getBlockState(pos.down()).getCollisionShape(mc.world, pos.down()).isEmpty();
   }

   private boolean isOnBedrock(PlayerEntity player) {
      BlockPos pos = player.getBlockPos();
      if (!mc.world.getBlockState(pos.down()).isOf(Blocks.BEDROCK)) {
         return false;
      } else {
         for (Direction dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
            if (!mc.world.getBlockState(pos.offset(dir)).isOf(Blocks.BEDROCK)) {
               return false;
            }
         }

         return true;
      }
   }

   private boolean isHardBlock(BlockPos pos) {
      Block block = mc.world.getBlockState(pos).getBlock();
      return block == Blocks.BEDROCK
         || block == Blocks.OBSIDIAN
         || block == Blocks.ENDER_CHEST
         || block == Blocks.NETHERITE_BLOCK
         || block == Blocks.CRYING_OBSIDIAN
         || block == Blocks.RESPAWN_ANCHOR
         || block == Blocks.ANCIENT_DEBRIS
         || block == Blocks.ANVIL;
   }

   private boolean shouldSmoothRotate() {
      return (Boolean)this.rotateSetting.getValue()
         && (Boolean)this.yawStepSetting.getValue()
         && ((Boolean)this.fallFlyingSetting.getValue() || !mc.player.isGliding());
   }

   private int getRotationPriority() {
      return 750 + (Integer)this.prioritySetting.getValue();
   }

   private RotateMode3_0625 getRotationMode() {
      if (!this.rotateSetting.getValue() || lalahack.LaLaHack.rotationManager == null) return RotateMode3_0625.NONE;
      if (this.shouldSmoothRotate()) return RotateMode3_0625.SMOOTH;
      return switch (this.resolveRotateMode()) {
         case SMOOTH -> RotateMode3_0625.SMOOTH; case ONTICK -> RotateMode3_0625.ONTICK;
         case C06 -> RotateMode3_0625.C06; default -> RotateMode3_0625.NONE;
      };
   }

   private RotateMode6 resolveRotateMode() {
      RotateMode6 rotateMode6 = (RotateMode6)this.rotateModeSetting.getValue();
      if (rotateMode6 != RotateMode6.DEFAULT) {
         return rotateMode6;
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         if (antiCheatModule == null) {
            return RotateMode6.NONE;
         } else {
            return switch (RotateModeSwitchMap4.intArray[((RotateMode)antiCheatModule.rotateModeSetting.getValue()).ordinal()]) {
               case 1 -> RotateMode6.NONE;
               case 2 -> RotateMode6.SMOOTH;
               case 3 -> RotateMode6.ONTICK;
               case 4 -> RotateMode6.C06;
               default -> throw new MatchException(null, null);
            };
         }
      }
   }

   private SwitchMode resolveSwitchMode() {
      SwitchMode6 switchMode6 = (SwitchMode6)this.switchModeSetting.getValue();
      if (switchMode6 != SwitchMode6.DEFAULT) {
         return switchMode6.toSwitchMode();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         return antiCheatModule == null ? SwitchMode.NONE : (SwitchMode)antiCheatModule.switchModeSetting.getValue();
      }
   }

   private void swingHand(Hand param1) {
      if (mc.player == null) return;
      switch (this.swingSetting.getValue().ordinal()) {
         case 0 -> mc.player.swingHand(param1);
         case 1 -> mc.player.swingHand(Hand.MAIN_HAND);
         case 2 -> mc.player.swingHand(Hand.OFF_HAND);
         case 3 -> { if (mc.player.networkHandler != null) mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.HandSwingC2SPacket(param1)); }
         default -> {}
      }
   }

   private static void noopRotationStep() {
   }

   private boolean matchesPendingMaterial(PendingBlockPlacement pendingBlockPlacement2, ItemStack stack) {
      return this.isStackForMaterial(stack, pendingBlockPlacement2.getBlockMaterial2());
   }

   private boolean checkPendingPlacementValid(PendingBlockPlacement pendingBlockPlacement2) {
      return this.isPendingPlacementValid(pendingBlockPlacement2);
   }

   private void validateAndClearPending(PendingBlockPlacement pendingBlockPlacement2) {

      try {
         this.validatePendingPlacement(pendingBlockPlacement2);
      } finally {
         if (this.pendingBlockPlacement == pendingBlockPlacement2) {
            this.pendingBlockPlacement = null;
         }
      }
   }

   private void validateAfterRotateOnTick(boolean[] value, PendingBlockPlacement pendingBlockPlacement2) {
      value[0] = this.validatePendingPlacement(pendingBlockPlacement2);
   }

   private boolean priorityVisibility(Integer integer) {
      return (Boolean)this.rotateSetting.getValue() && (Boolean)this.yawStepSetting.getValue();
   }

   private boolean fovVisibility(Double value) {
      return (Boolean)this.rotateSetting.getValue() && (Boolean)this.yawStepSetting.getValue() && (Boolean)this.onlyLookingSetting.getValue();
   }

   private boolean onlyLookingVisibility(Boolean value) {
      return (Boolean)this.rotateSetting.getValue() && (Boolean)this.yawStepSetting.getValue();
   }

   private boolean stepsVisibility(Double value) {
      return (Boolean)this.rotateSetting.getValue() && (Boolean)this.yawStepSetting.getValue();
   }

   private boolean fallFlyingVisibility(Boolean value) {
      return (Boolean)this.rotateSetting.getValue() && (Boolean)this.yawStepSetting.getValue();
   }

   private boolean yawStepVisibility(Boolean value) {
      return (Boolean)this.rotateSetting.getValue();
   }

   private boolean rotateModeVisibility(RotateMode6 rotateMode6) {
      return (Boolean)this.rotateSetting.getValue();
   }
}
