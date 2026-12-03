package lalahack.mod.modules.combat;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.util.Comparator;
import java.util.function.Predicate;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.PistonBlock;
import net.minecraft.block.BlockState;
import net.minecraft.state.property.Properties;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.render.Render3DEvent;
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.mod.modules.player.SpeedMineModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.rotation.rotation_mode.RotateMode15;
import lalahack.mod.settings.enums.combat.rotation.swing.SwingMode14;
import lalahack.mod.settings.enums.combat.rotation.switching.general.SwitchMode14;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.domain.world.BlockUtil;
import lalahack.util.entity.world.MineMode;
import lalahack.util.misc.support.SwingMode;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.enums.DirectionSwitchMap;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.enums.SwitchResult;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public final class PistonCrystalModule extends Module {
   public static PistonCrystalModule pistonCrystalModule;
   public final Setting<Double> targetRangeSetting = this.addNumber("TargetRange", 10.0, 2.0, 10.0, 0.5);
   public final Setting<Double> placeRangeSetting = this.addNumber("PlaceRange", 6.0, 2.0, 6.0, 0.1);
   public final Setting<Long> placeDelaySetting = this.addNumber("PlaceDelay", 50L, 0L, 300L, 5L);
   public final Setting<Long> posUpdateDelaySetting = this.addNumber("PosUpdateDelay", 250L, 50L, 1000L, 25L);
   public final Setting<Long> confirmTimeoutSetting = this.addNumber("ConfirmTimeout", 300L, 100L, 1000L, 50L);
   public final Setting<Boolean> strictSetting = this.addBoolean("Strict", false);
   public final Setting<Boolean> onlyHoleSetting = this.addBoolean("OnlyHole", false);
   public final Setting<Boolean> autoMineSetting = this.addBoolean("AutoMine", true);
   public final Setting<Long> mineDelaySetting = this.addNumber("MineDelay", 150L, 0L, 1000L, 10L);
   public final Setting<Boolean> fireSetting = this.addBoolean("Fire", true);
   public final Setting<Boolean> pauseOnUseSetting = this.addBoolean("PauseOnUse", true);
   public final Setting<Boolean> containerPauseSetting = this.addBoolean("ContainerPause", true);
   public final Setting<Boolean> rotateSetting = this.addBoolean("Rotate", true);
   public final Setting<RotateMode15> rotateModeSetting = this.addEnum("RotateMode", RotateMode15.SMOOTH);
   public final Setting<SwitchMode14> switchModeSetting = this.addEnum("SwitchMode", SwitchMode14.INVENTORY);
   public final Setting<SwingMode14> swingModeSetting = this.addEnum("SwingMode", SwingMode14.PACKET);
   public final Setting<Long> pushStuckTimeoutSetting = this.addNumber("PushStuckTimeout", 800L, 200L, 5000L, 50L);
   public final Setting<Boolean> renderSetting = this.addBoolean("Render", false);
   public final Setting<Color> pistonColorSetting = this.addColor("PistonColor", 0, 150, 255, 80);
   public final Setting<Color> crystalBaseColorSetting = this.addColor("CrystalBaseColor", 150, 0, 255, 80);
   public final Setting<Color> redstoneColorSetting = this.addColor("RedstoneColor", 255, 50, 50, 80);
   private final StopwatchTimer stopwatch = new StopwatchTimer();
   private final StopwatchTimer posUpdateTimer = new StopwatchTimer();
   private final StopwatchTimer redstonePlaceTimer = new StopwatchTimer();
   private final StopwatchTimer crystalBreakTimer = new StopwatchTimer();
   private final StopwatchTimer redstoneBlockPlaceTimer = new StopwatchTimer();
   private final StopwatchTimer mineDelayTimer = new StopwatchTimer();
   private final StopwatchTimer pushStuckTimer = new StopwatchTimer();
   private boolean flagValue = false;
   private PlayerEntity currentTarget;
   private PlayerEntity previousTarget;
   private BlockPos blockPos;
   private BlockPos crystalBasePos;
   private BlockPos firePos;
   private BlockPos redstonePos;
   private Direction direction;
   private Direction crystalPlaceDirection;
   private double ratio = 1.7976931348623157E308;
   private MineMode mineMode = MineMode.NONE;
   private BlockPos mineTargetPos;

   public PistonCrystalModule() {
      super("PistonCrystal", "Stable locked piston crystal engine.", Category.COMBAT);
      pistonCrystalModule = this;
      this.rotateModeSetting.setVisibility(this::isRotateEnabled);
      this.confirmTimeoutSetting.setVisibility(this::isStrictMode);
   }

   @Override
   public void onEnable() {
      this.clearPlayerState();
   }

   @Override
   public void onDisable() {
      this.clearPlayerState();
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.revertOwned(this);
      }
   }

   private void clearPlayerState() {
      this.currentTarget = null;
      this.previousTarget = null;
      this.blockPos = null;
      this.crystalBasePos = null;
      this.firePos = null;
      this.redstonePos = null;
      this.direction = null;
      this.crystalPlaceDirection = null;
      this.ratio = 1.7976931348623157E308;
      this.stopwatch.reset();
      this.posUpdateTimer.reset();
      this.redstonePlaceTimer.reset();
      this.crystalBreakTimer.reset();
      this.redstoneBlockPlaceTimer.reset();
      this.flagValue = false;
      this.pushStuckTimer.reset();
      this.resetMine();
   }

   private void resetPositions() {
      this.blockPos = null;
      this.crystalBasePos = null;
      this.firePos = null;
      this.redstonePos = null;
      this.direction = null;
      this.ratio = 1.7976931348623157E308;
      this.flagValue = false;
      this.pushStuckTimer.reset();
   }

   private void resetMine() {
      this.mineMode = MineMode.NONE;
      this.mineTargetPos = null;
      this.mineDelayTimer.reset();
   }

   private boolean isConfirmElapsed(StopwatchTimer stopwatchTimer) {
      return !this.strictSetting.getValue() ? true : stopwatchTimer.hasElapsed((Long)this.confirmTimeoutSetting.getValue());
   }

   private boolean isTargetInHole(PlayerEntity player) {
      BlockPos pos = player.getBlockPos();
      return this.isOnBedrock(pos) ? true : this.isHolePosition(pos);
   }

   private boolean isOnBedrock(BlockPos pos) {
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

   private boolean isHolePosition(BlockPos pos) {
      BlockPos pos2 = pos.up();
      if (!mc.world.getBlockState(pos.down()).isOf(Blocks.BEDROCK)) {
         return false;
      } else {
         for (Direction dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
            if (!mc.world.getBlockState(pos.offset(dir)).isOf(Blocks.BEDROCK)) {
               return false;
            }
         }

         for (Direction dir2 : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
            if (!mc.world.getBlockState(pos2.offset(dir2)).isOf(Blocks.BEDROCK)) {
               return false;
            }
         }

         return true;
      }
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (!isNotInGame()) {
         if (!(Boolean)this.pauseOnUseSetting.getValue() || !mc.player.isUsingItem()) {
            if (!(Boolean)this.containerPauseSetting.getValue() || !(mc.currentScreen instanceof HandledScreen)) {
               if (!(Boolean)this.autoMineSetting.getValue()) {
                  this.resetMine();
               }

               this.currentTarget = this.findTarget();
               if (this.currentTarget == null) {
                  if (this.mineMode != MineMode.NONE && (Boolean)this.autoMineSetting.getValue()) {
                     this.tickMine();
                  } else {
                     this.clearPlayerState();
                  }
               } else if ((Boolean)this.onlyHoleSetting.getValue() && !this.isTargetInHole(this.currentTarget)) {
                  if (this.mineMode != MineMode.NONE && (Boolean)this.autoMineSetting.getValue()) {
                     this.tickMine();
                  }

                  this.resetPositions();
               } else {
                  if (this.currentTarget != this.previousTarget) {
                     this.previousTarget = this.currentTarget;
                     this.crystalPlaceDirection = null;
                     this.resetPositions();
                     this.posUpdateTimer.reset();
                  }

                  BlockPos pos = this.currentTarget.getBlockPos();
                  boolean flag = this.hasCrystalAt(pos);
                  if (flag && (Boolean)this.autoMineSetting.getValue()) {
                     this.tickConfirm();
                  }

                  if (this.mineMode != MineMode.NONE && (Boolean)this.autoMineSetting.getValue()) {
                     this.tickMine();
                  } else if (!flag) {
                     if (this.hasItemMatching((Predicate<ItemStack>)(stack -> this.isPistonItem(stack)))
                        && this.hasItemMatching((Predicate<ItemStack>)(stack -> PistonCrystalModule.isRedstoneBlockItem(stack)))
                        && this.hasItemMatching((Predicate<ItemStack>)(stack -> PistonCrystalModule.isEndCrystalItem(stack)))) {
                        if (this.posUpdateTimer.hasElapsed((Long)this.posUpdateDelaySetting.getValue()) || this.blockPos == null) {
                           this.posUpdateTimer.reset();
                           this.tickForTarget(pos);
                        }

                        if (this.blockPos != null && this.stopwatch.hasElapsed((Long)this.placeDelaySetting.getValue())) {
                           this.stopwatch.reset();
                           this.tickPiston();
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void tickForTarget(BlockPos pos) {
      if (!this.isSameTarget(pos)) {
         this.resetPositions();
         if (this.crystalPlaceDirection != null) {
            this.placeCrystalAround(pos.up(), this.crystalPlaceDirection);
            if (this.blockPos == null) {
               this.placeCrystalAround(pos.up(2), this.crystalPlaceDirection);
            }
         }

         if (this.blockPos == null) {
            this.placeCrystalAround(pos.up(), null);
            if (this.blockPos == null) {
               this.placeCrystalAround(pos.up(2), null);
            }
         }

         if (this.direction != null) {
            this.crystalPlaceDirection = this.direction.getOpposite();
         }
      }
   }

   private boolean isSameTarget(BlockPos pos) {
      if (this.blockPos != null && this.crystalBasePos != null && this.firePos != null && this.redstonePos != null && this.direction != null) {
         return !this.firePos.equals(pos.up()) && !this.firePos.equals(pos.up(2))
            ? false
            : this.inPlaceRange(Vec3d.ofCenter(this.blockPos))
               && this.inPlaceRange(
                  new Vec3d(
                     (double)this.crystalBasePos.getX() + 0.5, (double)this.crystalBasePos.getY() + 1.0, (double)this.crystalBasePos.getZ() + 0.5
                  )
               )
               && this.inPlaceRange(Vec3d.ofCenter(this.redstonePos));
      } else {
         return false;
      }
   }

   private void placeCrystalAround(BlockPos pos, Direction dir) {
      if (mc.world.getBlockState(pos).isReplaceable()) {
         for (Direction dir3 : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
            if (dir == null || dir3 == dir) {
               BlockPos pos2 = pos.offset(dir3);
               BlockPos pos3 = pos2.down();
               if (this.isValidPistonPos(pos3)) {
                  Direction dir2 = dir3.getOpposite();
                  this.placePistonAt(pos2.offset(dir3), dir2, pos3, pos);
                  this.placePistonAt(pos2.offset(dir3).up(), dir2, pos3, pos);
                  int index = dir3.getOffsetZ();
                  int index2 = dir3.getOffsetX();
                  this.placePistonAt(pos2.offset(dir3).add(index, 0, index2), dir2, pos3, pos);
                  this.placePistonAt(pos2.offset(dir3).add(-index, 0, -index2), dir2, pos3, pos);
               }
            }
         }
      }
   }

   private void placePistonAt(BlockPos pos, Direction dir, BlockPos pos2, BlockPos pos3) {
      BlockPos pos4 = pos2.up();
      if (this.inPlaceRange(Vec3d.ofCenter(pos))) {
         if (this.isValidPistonPos(pos2)) {
            BlockState state = mc.world.getBlockState(pos);
            boolean flag = state.getBlock() instanceof PistonBlock && state.get(Properties.FACING) == dir;
            if (!flag || !(Boolean)state.get(Properties.EXTENDED)) {
               if (!flag) {
                  if (!this.canPlaceCrystalOn(pos)) {
                     return;
                  }

                  if (this.hasObstruction(pos)) {
                     return;
                  }
               }

               if (this.hasRoomForPiston(pos, dir, pos4)) {
                  BlockPos pos5 = this.findRedstonePos(pos, pos4, pos3, dir);
                  if (pos5 != null) {
                     double value = mc.player.squaredDistanceTo(Vec3d.ofCenter(pos));
                     if (value < this.ratio) {
                        this.ratio = value;
                        this.blockPos = pos.toImmutable();
                        this.crystalBasePos = pos2.toImmutable();
                        this.firePos = pos3.toImmutable();
                        this.redstonePos = pos5.toImmutable();
                        this.direction = dir;
                     }
                  }
               }
            }
         }
      }
   }

   private boolean isValidPistonPos(BlockPos pos) {
      BlockPos pos2 = pos.up();
      BlockPos pos3 = pos2.up();
      if (!this.isBaseBlock(mc.world.getBlockState(pos))) {
         return false;
      } else if (!mc.world.getBlockState(pos2).isReplaceable()) {
         return false;
      } else if (!mc.world.getBlockState(pos3).isReplaceable()) {
         return false;
      } else if (this.hasObstruction(pos2)) {
         return false;
      } else {
         return this.hasObstruction(pos3)
            ? false
            : this.inPlaceRange(new Vec3d((double)pos.getX() + 0.5, (double)pos.getY() + 1.0, (double)pos.getZ() + 0.5));
      }
   }

   private Box createBox(BlockPos pos) {
      return new Box(pos).expand(0.5, 0.0, 0.5).stretch(0.0, 1.0, 0.0);
   }

   private boolean hasRoomForPiston(BlockPos pos, Direction dir, BlockPos pos2) {
      BlockPos pos3 = pos.offset(dir);
      if (!mc.world.getBlockState(pos3).isReplaceable()) {
         return false;
      } else {
         Box box = new Box(pos3);
         Box box2 = this.createBox(pos2);
         return box.intersects(box2);
      }
   }

   private BlockPos findRedstonePos(BlockPos pos, BlockPos pos2, BlockPos pos3, Direction dir) {
      BlockPos pos4 = pos.offset(dir.getOpposite());
      if (this.isReservedPos(pos4, pos2, pos3)) {
         return pos4.toImmutable();
      } else {
         for (Direction dir2 : Direction.values()) {
            if (dir2 != dir && dir2 != dir.getOpposite()) {
               BlockPos pos5 = pos.offset(dir2);
               if (this.isReservedPos(pos5, pos2, pos3)) {
                  return pos5.toImmutable();
               }
            }
         }

         return null;
      }
   }

   private boolean isReservedPos(BlockPos pos, BlockPos pos2, BlockPos pos3) {
      if (pos.equals(pos2) || pos.equals(pos3) || pos.equals(pos3.up())) {
         return false;
      } else if (!this.inPlaceRange(Vec3d.ofCenter(pos))) {
         return false;
      } else {
         BlockState state = mc.world.getBlockState(pos);
         if (state.isOf(Blocks.REDSTONE_BLOCK)) {
            return false;
         } else if (!this.canPlaceCrystalOn(pos)) {
            return false;
         } else {
            return this.hasObstruction(pos) ? false : !new Box(pos).intersects(this.createBox(pos2));
         }
      }
   }

   private void tickPiston() {
      if (this.mineMode == MineMode.NONE) {
         if (this.blockPos != null && this.crystalBasePos != null && this.firePos != null && this.redstonePos != null && this.direction != null) {
            BlockPos pos = this.crystalBasePos.up();
            BlockState state = mc.world.getBlockState(this.blockPos);
            if (!this.isPistonFacing(this.blockPos, this.direction)) {
               this.flagValue = false;
               if (state.getBlock() instanceof PistonBlock) {
                  this.autoMine(this.blockPos);
               } else if (this.hasRoomForPiston(this.blockPos, this.direction, pos)) {
                  if (this.canPlaceCrystalOn(this.blockPos)) {
                     if (!this.hasObstruction(this.blockPos)) {
                        if (this.isConfirmElapsed(this.redstonePlaceTimer)) {
                           this.redstonePlaceTimer.reset();
                           this.canPlaceRedstoneAt(this.blockPos, this.direction);
                        }
                     }
                  }
               }
            } else {
               boolean flag = this.isPistonAt(this.blockPos);
               if (flag) {
                  if (!this.flagValue) {
                     this.flagValue = true;
                     this.pushStuckTimer.reset();
                  }

                  if (this.pushStuckTimer.hasElapsed((Long)this.pushStuckTimeoutSetting.getValue())) {
                     this.autoMine(this.blockPos);
                     this.flagValue = false;
                  }
               } else {
                  this.flagValue = false;
                  if (!this.canPlaceCrystalAt(this.crystalBasePos)) {
                     if (this.isValidPistonPos(this.crystalBasePos)) {
                        if (this.isConfirmElapsed(this.crystalBreakTimer)) {
                           this.crystalBreakTimer.reset();
                           this.tryBreak(this.crystalBasePos);
                        }
                     }
                  } else if (!(Boolean)this.fireSetting.getValue()
                     || !this.hasItemMatching((Predicate<ItemStack>)(stack -> PistonCrystalModule.isFireStarter(stack)))
                     || mc.world.getBlockState(this.firePos).isOf(Blocks.FIRE)
                     || !this.isFireSet(this.firePos)) {
                     BlockState state2 = mc.world.getBlockState(this.redstonePos);
                     if (!state2.isOf(Blocks.REDSTONE_BLOCK)) {
                        if (this.canPlaceCrystalOn(this.redstonePos)) {
                           if (!this.hasObstruction(this.redstonePos)) {
                              if (this.isConfirmElapsed(this.redstoneBlockPlaceTimer)) {
                                 this.redstoneBlockPlaceTimer.reset();
                                 this.canPlaceWith(this.redstonePos, (Predicate<ItemStack>)(stack -> PistonCrystalModule.isRedstoneBlock(stack)));
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private boolean isPistonFacing(BlockPos pos, Direction dir) {
      BlockState state = mc.world.getBlockState(pos);
      return state.getBlock() instanceof PistonBlock && state.get(Properties.FACING) == dir;
   }

   private boolean isPistonAt(BlockPos pos) {
      BlockState state = mc.world.getBlockState(pos);
      return state.getBlock() instanceof PistonBlock && (Boolean)state.get(Properties.EXTENDED);
   }

   private boolean canPlaceCrystalAt(BlockPos pos) {
      double value = (double)pos.getX() + 0.5;
      double value2 = (double)pos.getZ() + 0.5;
      Box box = new Box(pos.up()).expand(0.5);

      for (EndCrystalEntity crystal : mc.world.getEntitiesByClass(EndCrystalEntity.class, box, Entity::isAlive)) {
         double value3 = (crystal.getX() - value) * (crystal.getX() - value) + (crystal.getZ() - value2) * (crystal.getZ() - value2);
         if (value3 < 0.25) {
            return true;
         }
      }

      return false;
   }

   private boolean hasCrystalAt(BlockPos pos) {
      BlockPos[] value = new BlockPos[]{
         pos, pos.up(), pos.up(2), this.firePos, this.firePos != null ? this.firePos.up() : null
      };

      for (BlockPos pos2 : value) {
         if (pos2 != null) {
            EndCrystalEntity crystal = this.findCrystalAt(pos2);
            if (crystal != null) {
               this.explodeCrystal(crystal);
               return true;
            }
         }
      }

      return false;
   }

   private EndCrystalEntity findCrystalAt(BlockPos pos) {
      Box box = new Box(pos);
      double value = (double)pos.getX() + 0.5;
      double value2 = (double)pos.getZ() + 0.5;

      for (EndCrystalEntity crystal : mc.world.getEntitiesByClass(EndCrystalEntity.class, box.expand(1.2), Entity::isAlive)) {
         if (this.crystalBasePos == null) {
            if (crystal.getBoundingBox().intersects(box) || crystal.squaredDistanceTo(value, (double)pos.getY() + 0.5, value2) < 1.0) {
               return crystal;
            }
         } else {
            double value3 = (double)this.crystalBasePos.getX() + 0.5;
            double value4 = (double)this.crystalBasePos.getZ() + 0.5;
            double value5 = (crystal.getX() - value) * (crystal.getX() - value) + (crystal.getZ() - value2) * (crystal.getZ() - value2);
            double value6 = (crystal.getX() - value3) * (crystal.getX() - value3) + (crystal.getZ() - value4) * (crystal.getZ() - value4);
            boolean flag = this.blockPos != null && this.isPistonAt(this.blockPos);
            if ((flag || !(value6 <= value5)) && (value5 < value6 || crystal.getBoundingBox().intersects(box))) {
               return crystal;
            }
         }
      }

      return null;
   }

   private void explodeCrystal(EndCrystalEntity crystal) {
      if (crystal != null && crystal.isAlive()) {
         Vec3d vec = new Vec3d(crystal.getX(), crystal.getY() + (double)crystal.getHeight() * 0.5, crystal.getZ());
         this.rotateThenRun(AimRotation.fromVec(vec), () -> this.attackCrystal(crystal));
      }
   }

   private void tickConfirm() {
      if (this.mineMode == MineMode.NONE) {
         if (SpeedMineModule.INSTANCE != null && SpeedMineModule.INSTANCE.isEnabled()) {
            if (this.redstonePos != null) {
               this.mineTargetPos = this.redstonePos.toImmutable();
               this.mineDelayTimer.reset();
               this.mineMode = MineMode.WAIT_MINE_DELAY;
            }
         }
      }
   }

   private void tickMine() {
      if (this.mineTargetPos == null) {
         this.resetMine();
         return;
      }
      switch (this.mineMode) {
         case WAIT_MINE_DELAY -> {
            if (this.mineDelayTimer.hasElapsed((Long)this.mineDelaySetting.getValue())) this.mineMode = MineMode.MINE_REDSTONE;
         }
         case MINE_REDSTONE -> {
            BlockState state = mc.world.getBlockState(this.mineTargetPos);
            if (state.isOf(Blocks.REDSTONE_BLOCK)) this.autoMine(this.mineTargetPos);
            else this.resetTimers();
         }
         default -> { }
      }
   }
   private void resetTimers() {
      this.resetMine();
      this.redstonePlaceTimer.reset();
      this.crystalBreakTimer.reset();
      this.redstoneBlockPlaceTimer.reset();
      this.stopwatch.reset();
   }

   private void autoMine(BlockPos pos) {
      if ((Boolean)this.autoMineSetting.getValue()) {
         if (pos != null && !SpeedMineModule.isUnbreakable(pos)) {
            if (SpeedMineModule.INSTANCE != null && SpeedMineModule.INSTANCE.isEnabled()) {
               SpeedMineModule.INSTANCE.damageBlock(pos);
            }
         }
      }
   }

   private boolean isFireSet(BlockPos pos) {
      if (mc.world.getBlockState(pos).isOf(Blocks.FIRE)) {
         return true;
      } else {
         BlockPos pos2 = pos.down();
         return !mc.world.getBlockState(pos2).isReplaceable() ? this.canPlaceWith(pos, (Predicate<ItemStack>)(stack -> PistonCrystalModule.isFlintAndSteel(stack))) : false;
      }
   }

   private boolean canPlaceWith(BlockPos pos, Predicate<ItemStack> predicate) {
      BlockState state = mc.world.getBlockState(pos);
      if (predicate.test(new ItemStack(state.getBlock().asItem()))) {
         return true;
      } else {
         Direction dir = BlockUtil.findDirection(pos, (Double)this.placeRangeSetting.getValue());
         if (dir != null && lalahack.LaLaHack.itemSwitchManager != null) {
            Vec3d vec = BlockUtil.getPlacementVec(pos, dir);
            Runnable action = () -> this.placeBlockWithPredicate(predicate, pos, dir);
            this.rotateThenRun(AimRotation.fromVec(vec), action);
            return true;
         } else {
            return false;
         }
      }
   }

   private boolean canPlaceRedstoneAt(BlockPos pos, Direction dir) {
      Direction dir2 = BlockUtil.findDirection(pos, (Double)this.placeRangeSetting.getValue());
      if (dir2 != null && lalahack.LaLaHack.itemSwitchManager != null) {
         float value = this.getYawFor(dir.getOpposite());
         float value2 = this.getVerticalOffset(pos);
         Runnable action = () -> this.placePistonBlock(pos, dir2);
         this.rotateThenRun(new AimRotation(value, value2), action);
         return true;
      } else {
         return false;
      }
   }

   private boolean tryBreak(BlockPos pos) {
      if (lalahack.LaLaHack.itemSwitchManager == null) {
         return false;
      } else {
         BlockHitResult hit = new BlockHitResult(
            new Vec3d((double)pos.getX() + 0.5, (double)pos.getY() + 1.0, (double)pos.getZ() + 0.5),
            Direction.UP,
            pos,
            false
         );
         Runnable action = () -> this.interactCrystalBlock(hit);
         this.rotateToVecThenRun(hit.getPos(), action);
         return true;
      }
   }

   private void rotateThenRun(AimRotation aimRotation, Runnable action) {
      RotateMode rotateMode = this.getRotateMode();
      if (!(Boolean)this.rotateSetting.getValue() || aimRotation == null || rotateMode == RotateMode.NONE || lalahack.LaLaHack.rotationManager == null) {
         action.run();
      } else if (rotateMode == RotateMode.C06) {
         lalahack.LaLaHack.rotationManager.rotateOnTick(aimRotation, 860, action);
      } else {
         lalahack.LaLaHack.rotationManager.rotate(aimRotation, 860, action, rotateMode, this, this::isEnabled);
      }
   }

   private void rotateToVecThenRun(Vec3d vec, Runnable action) {
      this.rotateThenRun(AimRotation.fromVec(vec), action);
   }

   private boolean canPlaceCrystalOn(BlockPos pos) {
      return mc.world.getBlockState(pos).isReplaceable() && BlockUtil.findDirection(pos, (Double)this.placeRangeSetting.getValue()) != null;
   }

   private boolean inPlaceRange(Vec3d vec) {
      double value = (Double)this.placeRangeSetting.getValue();
      return mc.player.getEyePos().squaredDistanceTo(vec) <= value * value;
   }

   private boolean isBaseBlock(BlockState state) {
      return state.isOf(Blocks.OBSIDIAN) || state.isOf(Blocks.BEDROCK);
   }

   private boolean hasObstruction(BlockPos pos) {

      for (Entity entity : mc.world.getEntitiesByClass(Entity.class, new Box(pos), Entity::isAlive)) {
         if (!(entity instanceof ItemEntity) && !(entity instanceof ExperienceOrbEntity)) {
            return true;
         }
      }

      return false;
   }

   private float getVerticalOffset(BlockPos pos) {
      double value = (double)pos.getY() + 0.5 - (mc.player.getY() + (double)mc.player.getStandingEyeHeight());
      double value2 = (double)pos.getX() + 0.5 - mc.player.getX();
      double value3 = (double)pos.getZ() + 0.5 - mc.player.getZ();
      double value4 = Math.sqrt(value2 * value2 + value3 * value3);
      float value5 = (float)(-Math.toDegrees(Math.atan2(value, value4)));
      return Math.max(-25.0F, Math.min(25.0F, value5));
   }

   private float getYawFor(Direction dir) {
      return switch (DirectionSwitchMap.intArray[dir.ordinal()]) {
         case 1 -> -90.0F;
         case 2 -> 90.0F;
         case 3 -> 180.0F;
         case 4 -> 0.0F;
         default -> mc.player.getYaw();
      };
   }

   private boolean isPistonItem(ItemStack stack) {
      if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof PistonBlock) {
         return true;
      }

      return false;
   }

   private boolean hasItemMatching(Predicate<ItemStack> predicate) {
      for (int i = 0; i < 36; i++) {
         if (predicate.test(mc.player.getInventory().getStack(i))) {
            return true;
         }
      }

      return false;
   }

   private void onSwingResult(Hand param1, ActionResult param2) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.IndexOutOfBoundsException: Index 1 out of bounds for length 0
      //   at java.base/jdk.internal.util.Preconditions.outOfBounds(Preconditions.java:100)
      //   at java.base/jdk.internal.util.Preconditions.outOfBoundsCheckIndex(Preconditions.java:106)
      //   at java.base/jdk.internal.util.Preconditions.checkIndex(Preconditions.java:302)
      //   at java.base/java.util.Objects.checkIndex(Objects.java:385)
      //   at java.base/java.util.ArrayList.get(ArrayList.java:427)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifyNewEnumSwitch(SwitchHelper.java:337)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplify(SwitchHelper.java:41)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:30)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:34)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:34)
      //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava(MethodProcessor.java:376)
      //
      // Bytecode:
      // 00: bipush 0
      // 01: pop
      // 02: aload 0
      // 03: getfield lalahack/PistonCrystalModule.swingModeSetting Llalahack/Setting;
      // 06: invokevirtual lalahack/Setting.getValue ()Ljava/lang/Object;
      // 09: checkcast lalahack/SwingMode14
      // 0c: invokevirtual lalahack/SwingMode14.ordinal ()I
      // 0f: tableswitch 99 0 4 89 36 51 66 33
      // 30: goto 72
      // 33: getstatic lalahack/PistonCrystalModule.mc Lnet/minecraft/MinecraftClient;
      // 36: getfield net/minecraft/MinecraftClient.player Lnet/minecraft/ClientPlayerEntity;
      // 39: getstatic net/minecraft/Hand.MAIN_HAND Lnet/minecraft/Hand;
      // 3c: invokevirtual net/minecraft/ClientPlayerEntity.swingHand (Lnet/minecraft/Hand;)V
      // 3f: goto 72
      // 42: getstatic lalahack/PistonCrystalModule.mc Lnet/minecraft/MinecraftClient;
      // 45: getfield net/minecraft/MinecraftClient.player Lnet/minecraft/ClientPlayerEntity;
      // 48: getstatic net/minecraft/Hand.OFF_HAND Lnet/minecraft/Hand;
      // 4b: invokevirtual net/minecraft/ClientPlayerEntity.swingHand (Lnet/minecraft/Hand;)V
      // 4e: goto 72
      // 51: getstatic lalahack/PistonCrystalModule.mc Lnet/minecraft/MinecraftClient;
      // 54: getfield net/minecraft/MinecraftClient.player Lnet/minecraft/ClientPlayerEntity;
      // 57: getfield net/minecraft/ClientPlayerEntity.networkHandler Lnet/minecraft/ClientPlayNetworkHandler;
      // 5a: new net/minecraft/HandSwingC2SPacket
      // 5d: dup
      // 5e: aload 1
      // 5f: invokespecial net/minecraft/HandSwingC2SPacket.<init> (Lnet/minecraft/Hand;)V
      // 62: invokevirtual net/minecraft/ClientPlayNetworkHandler.sendPacket (Lnet/minecraft/Packet;)V
      // 65: goto 72
      // 68: getstatic lalahack/PistonCrystalModule.mc Lnet/minecraft/MinecraftClient;
      // 6b: getfield net/minecraft/MinecraftClient.player Lnet/minecraft/ClientPlayerEntity;
      // 6e: aload 1
      // 6f: invokevirtual net/minecraft/ClientPlayerEntity.swingHand (Lnet/minecraft/Hand;)V
      // 72: return
   }

   private PlayerEntity findTarget() {
      return mc.world
         .getPlayers()
         .stream()
         .filter(PistonCrystalModule::isNotSelf)
         .filter(LivingEntity::isAlive)
         .filter(PistonCrystalModule::isNotSpectator)
         .filter(PistonCrystalModule::isNotCreative)
         .filter(PistonCrystalModule::isNotFriend)
         .filter(this::isInTargetRange)
         .min(Comparator.comparingDouble(PistonCrystalModule::distanceToPlayer).thenComparingInt(Entity::getId))
         .orElse(null);
   }

   private RotateMode getRotateMode() {
      RotateMode15 rotateMode15 = (RotateMode15)this.rotateModeSetting.getValue();
      if (rotateMode15 != RotateMode15.DEFAULT) {
         return rotateMode15.toRotateMode();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         return antiCheatModule == null ? RotateMode.NONE : (RotateMode)antiCheatModule.rotateModeSetting.getValue();
      }
   }

   private SwitchMode getSwitchMode() {
      SwitchMode14 switchMode14 = (SwitchMode14)this.switchModeSetting.getValue();
      if (switchMode14 != SwitchMode14.DEFAULT) {
         return switchMode14.toSwitchMode();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         return antiCheatModule == null ? SwitchMode.NONE : (SwitchMode)antiCheatModule.switchModeSetting.getValue();
      }
   }

   @Subscribe
   @Override
   public void onRender3D(Render3DEvent event) {
      if ((Boolean)this.renderSetting.getValue() && this.blockPos != null) {
         Render2DUtil.drawBoxOutline(event.getMatrices(), new Box(this.blockPos), (Color)this.pistonColorSetting.getValue());
         if (this.crystalBasePos != null) {
            Render2DUtil.drawBoxOutline(event.getMatrices(), new Box(this.crystalBasePos), (Color)this.crystalBaseColorSetting.getValue());
         }

         if (this.redstonePos != null) {
            Render2DUtil.drawBoxOutline(event.getMatrices(), new Box(this.redstonePos), (Color)this.redstoneColorSetting.getValue());
         }
      }
   }

   private static double distanceToPlayer(PlayerEntity player) {
      return mc.player.squaredDistanceTo(player);
   }

   private boolean isInTargetRange(AbstractClientPlayerEntity abstractClientPlayerEntity) {
      return mc.player.squaredDistanceTo(abstractClientPlayerEntity) <= (Double)this.targetRangeSetting.getValue() * (Double)this.targetRangeSetting.getValue();
   }

   private static boolean isNotFriend(AbstractClientPlayerEntity abstractClientPlayerEntity) {
      return lalahack.LaLaHack.friendManager == null || !lalahack.LaLaHack.friendManager.isFriend(abstractClientPlayerEntity);
   }

   private static boolean isNotCreative(AbstractClientPlayerEntity abstractClientPlayerEntity) {
      return !abstractClientPlayerEntity.isCreative();
   }

   private static boolean isNotSpectator(AbstractClientPlayerEntity abstractClientPlayerEntity) {
      return !abstractClientPlayerEntity.isSpectator();
   }

   private static boolean isNotSelf(AbstractClientPlayerEntity abstractClientPlayerEntity) {
      return abstractClientPlayerEntity != mc.player;
   }

   private void interactCrystalBlock(BlockHitResult hit) {
      SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(PistonCrystalModule::isCrystalItem, this.getSwitchMode(), this);
      if (switchResult.isSuccess()) {
         try {
            ActionResult actionResult = mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
            this.onSwingResult(Hand.MAIN_HAND, actionResult);
         } finally {
            lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
         }
      }
   }

   private static boolean isCrystalItem(ItemStack stack) {
      return stack.isOf(Items.END_CRYSTAL);
   }

   private void placePistonBlock(BlockPos pos, Direction dir) {
      SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(this::isPistonItem, this.getSwitchMode(), this);
      if (switchResult.isSuccess()) {
         try {
            BlockUtil.tryPlaceBlock(pos, false, Hand.MAIN_HAND, true, dir);
         } finally {
            lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
         }
      }
   }

   private void placeBlockWithPredicate(Predicate predicate, BlockPos pos, Direction dir) {
      SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(predicate, this.getSwitchMode(), this);
      if (switchResult.isSuccess()) {
         try {
            BlockUtil.tryPlaceBlock(pos, false, Hand.MAIN_HAND, true, dir);
         } finally {
            lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
         }
      }
   }

   private static boolean isFlintAndSteel(ItemStack stack) {
      return stack.isOf(Items.FLINT_AND_STEEL);
   }

   private void attackCrystal(EndCrystalEntity crystal) {
      mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(crystal, mc.player.isSneaking()));
      this.onSwingResult(Hand.MAIN_HAND, null);
   }

   private static boolean isRedstoneBlock(ItemStack stack) {
      return stack.isOf(Items.REDSTONE_BLOCK);
   }

   private static boolean isFireStarter(ItemStack stack) {
      return stack.isOf(Items.FLINT_AND_STEEL);
   }

   private static boolean isEndCrystalItem(ItemStack stack) {
      return stack.isOf(Items.END_CRYSTAL);
   }

   private static boolean isRedstoneBlockItem(ItemStack stack) {
      return stack.isOf(Items.REDSTONE_BLOCK);
   }

   private boolean isStrictMode(Long value) {
      return (Boolean)this.strictSetting.getValue();
   }

   private boolean isRotateEnabled(RotateMode15 rotateMode15) {
      return (Boolean)this.rotateSetting.getValue();
   }
}
