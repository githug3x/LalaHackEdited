package lalahack.mod.modules.combat;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PotionItem;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.util.math.Direction.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.function.BooleanBiFunction;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.PistonBlock;
import net.minecraft.block.PistonHeadBlock;
import net.minecraft.block.BlockState;
import net.minecraft.state.property.Properties;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.component.DataComponentTypes;
import java.util.Map.Entry;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.render.Render3DEvent;
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.mod.modules.player.AutoPotModule;
import lalahack.mod.modules.player.SpeedMineModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.combat.ExplosionKind;
import lalahack.mod.settings.enums.combat.placement.BlockPlacementCandidate;
import lalahack.mod.settings.enums.combat.rotation.rotation_mode.RotateMode8;
import lalahack.mod.settings.enums.combat.rotation.swing.SwingMode4;
import lalahack.mod.settings.enums.combat.rotation.swing.SwingType2;
import lalahack.mod.settings.enums.combat.rotation.switching.general.SwitchMode12;
import lalahack.mod.settings.enums.general.OuterPlacementCandidate;
import lalahack.mod.settings.enums.lifecycle.DirectionSwitchMap2;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.mod.settings.enums.ui.ModuleOption3;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.domain.world.BlockUtil;
import lalahack.util.domain.world.PendingPlacementEntry;
import lalahack.util.misc.support.AntiHungerMode;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.enums.SwitchResult;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public class BlockOuterModule extends Module {
   public static BlockOuterModule INSTANCE;
   public final Setting<ModuleOption3> pageSetting = this.addEnum("Page", ModuleOption3.BREAK);
   public final Setting<Double> targetRangeSetting = this.addNumber("TargetRange", 6.0, 2.0, 6.0, 0.1);
   public final Setting<Double> placeRangeSetting = this.addNumber("PlaceRange", 6.0, 2.0, 6.0, 0.1);
   public final Setting<Double> delaySetting = this.addNumber("Delay", 0.0, 0.0, 500.0, 1.0);
   public final Setting<Double> redstoneDelaySetting = this.addNumber("RedstoneDelay", 150.0, 50.0, 1000.0, 10.0);
   public final Setting<Boolean> rotateSetting = this.addBoolean("Rotate", true);
   public final Setting<RotateMode8> rotateModeSetting = this.addEnum("RotateMode", RotateMode8.SMOOTH);
   public final Setting<SwitchMode12> switchModeSetting = this.addEnum("SwitchMode", SwitchMode12.INVENTORY);
   public final Setting<SwingMode4> swingSetting = this.addEnum("Swing", SwingMode4.PACKET);
   public final Setting<Boolean> pauseOnMoveSetting = this.addBoolean("PauseOnMove", false);
   public final Setting<Boolean> pauseOnUseSetting = this.addBoolean("PauseOnUse", true);
   public final Setting<Boolean> eatPauseSetting = this.addBoolean("EatPause", true);
   public final Setting<Boolean> containerPauseSetting = this.addBoolean("ContainerPause", true);
   public final Setting<AntiHungerMode> moveFixSetting = this.addEnum("MoveFix", AntiHungerMode.OFF);
   public final Setting<Boolean> breakCrystalSetting = this.addBoolean("BreakCrystal", true);
   public final Setting<SwingType2> explodeModeSetting = this.addEnum("ExplodeMode", SwingType2.PACKET);
   public final Setting<Boolean> sidePushSetting = this.addBoolean("SidePush", true);
   public final Setting<Long> sidePushDelaySetting = this.addNumber("SidePushDelay", 200L, 0L, 1000L, 10L);
   public final Setting<Double> minExposureSetting = this.addNumber("MinExposure", 10.0, 0.0, 100.0, 5.0);
   public final Setting<Double> maxExposureSetting = this.addNumber("MaxExposure", 70.0, 0.0, 100.0, 5.0);
   public final Setting<Boolean> bedrockPushSetting = this.addBoolean("BedrockPush", true);
   public final Setting<Long> bedrockDelaySetting = this.addNumber("BedrockDelay", 200L, 0L, 1000L, 10L);
   public final Setting<Boolean> autoMineSetting = this.addBoolean("AutoMine", true);
   public final Setting<ExplosionKind> mineTargetSetting = this.addEnum("MineTarget", ExplosionKind.PISTON);
   public final Setting<Double> mineDelaySetting = this.addNumber("MineDelay", 200.0, 0.0, 500.0, 10.0);
   public final Setting<Boolean> savePistonSetting = this.addBoolean("SavePiston", false);
   public final Setting<Integer> tryCountSetting = this.addNumber("TryCount", 3, 1, 20);
   public final Setting<Double> updateDelaySetting = this.addNumber("UpdateDelay", 2000.0, 500.0, 10000.0, 100.0);
   public final Setting<Boolean> renderSetting = this.addBoolean("Render", true);
   public final Setting<Color> pistonColorSetting = this.addColor("PistonColor", new Color(98, 207, 216, 21));
   public final Setting<Color> pistonOutlineSetting = this.addColor("PistonOutline", new Color(105, 216, 216, 255));
   public final Setting<Color> redstoneColorSetting = this.addColor("RedstoneColor", new Color(98, 207, 216, 21));
   public final Setting<Color> redstoneOutlineSetting = this.addColor("RedstoneOutline", new Color(105, 216, 216, 255));
   private final StopwatchTimer stopwatch = new StopwatchTimer();
   private final StopwatchTimer mineDelayStopwatch = new StopwatchTimer();
   private final StopwatchTimer bedrockDelayStopwatch = new StopwatchTimer();
   private final StopwatchTimer sidePushDelayStopwatch = new StopwatchTimer();
   private PlayerEntity targetPlayer;
   private boolean flagValue;
   private BlockPos blockPos;
   private BlockPos powerPos;
   private final Map<UUID, PendingPlacementEntry> mapValue = new HashMap<>();
   private final Map<UUID, Integer> tryCounts = new HashMap<>();
   private final Map nextUpdateTimes = new HashMap();
   private final Map<BlockPos, Long> placementTimes = new HashMap<>();
   private boolean sprinting = false;
   private UUID uUID;
   private int countValue;
   private static final double[] doubleArray = new double[]{0.1, 0.3, 0.5, 0.7, 0.9};

   public BlockOuterModule() {
      super("BlockOuter", "Violently kicks enemies out of holes using pistons.", Category.COMBAT);
      INSTANCE = this;
      this.configureVisibility();
   }

   private void configureVisibility() {
      this.targetRangeSetting.setVisibility(this::targetRangeVisibility);
      this.placeRangeSetting.setVisibility(this::placeRangeVisibility);
      this.delaySetting.setVisibility(this::delayVisibility);
      this.redstoneDelaySetting.setVisibility(this::redstoneDelayVisibility);
      this.rotateSetting.setVisibility(this::rotateVisibility);
      this.rotateModeSetting.setVisibility(this::rotateModeVisibility);
      this.switchModeSetting.setVisibility(this::switchModeVisibility);
      this.swingSetting.setVisibility(this::swingVisibility);
      this.pauseOnMoveSetting.setVisibility(this::pauseOnMoveVisibility);
      this.pauseOnUseSetting.setVisibility(this::pauseOnUseVisibility);
      this.eatPauseSetting.setVisibility(this::eatPauseVisibility);
      this.containerPauseSetting.setVisibility(this::containerPauseVisibility);
      this.moveFixSetting.setVisibility(this::moveFixVisibility);
      this.breakCrystalSetting.setVisibility(this::breakCrystalVisibility);
      this.explodeModeSetting.setVisibility(this::explodeModeVisibility);
      this.sidePushSetting.setVisibility(this::sidePushVisibility);
      this.sidePushDelaySetting.setVisibility(this::sidePushDelayVisibility);
      this.minExposureSetting.setVisibility(this::minExposureVisibility);
      this.maxExposureSetting.setVisibility(this::maxExposureVisibility);
      this.bedrockPushSetting.setVisibility(this::bedrockPushVisibility);
      this.bedrockDelaySetting.setVisibility(this::bedrockDelayVisibility);
      this.autoMineSetting.setVisibility(this::autoMineVisibility);
      this.mineTargetSetting.setVisibility(this::mineTargetVisibility);
      this.mineDelaySetting.setVisibility(this::mineDelayVisibility);
      this.savePistonSetting.setVisibility(this::savePistonVisibility);
      this.tryCountSetting.setVisibility(this::tryCountVisibility);
      this.updateDelaySetting.setVisibility(this::updateDelayVisibility);
      this.renderSetting.setVisibility(this::renderVisibility);
      this.pistonColorSetting.setVisibility(this::pistonColorVisibility);
      this.pistonOutlineSetting.setVisibility(this::pistonOutlineVisibility);
      this.redstoneColorSetting.setVisibility(this::redstoneColorVisibility);
      this.redstoneOutlineSetting.setVisibility(this::redstoneOutlineVisibility);
   }

   public boolean isBusy() {
      return this.isEnabled() && this.flagValue && this.targetPlayer != null;
   }

   public boolean isMineTarget(BlockPos pos) {
      if (this.isEnabled() && this.flagValue && pos != null) {
         BlockPos pos2 = this.mineTargetSetting.getValue() == ExplosionKind.PISTON ? this.blockPos : this.powerPos;
         return pos.equals(pos2);
      } else {
         return false;
      }
   }

   @Override
   public void onEnable() {
      this.targetPlayer = null;
      this.flagValue = false;
      this.blockPos = null;
      this.powerPos = null;
      this.mapValue.clear();
      this.tryCounts.clear();
      this.nextUpdateTimes.clear();
      this.placementTimes.clear();
      this.mineDelayStopwatch.reset();
      this.bedrockDelayStopwatch.reset();
      this.sidePushDelayStopwatch.reset();
   }

   @Override
   public void onDisable() {
      this.onEnable();
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.revertOwned(this);
      }
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (!isNotInGame()) {
         if (this.stopwatch.hasElapsed(((Double)this.delaySetting.getValue()).longValue())) {
            if (!(Boolean)this.pauseOnMoveSetting.getValue() || !this.isMoving()) {
               if (!(Boolean)this.pauseOnUseSetting.getValue() || !mc.player.isUsingItem()) {
                  if ((Boolean)this.containerPauseSetting.getValue() && mc.currentScreen instanceof HandledScreen) {
                     this.flagValue = false;
                  } else if (this.isEatingPaused()) {
                     this.flagValue = false;
                  } else {
                     AutoPotModule autoPotModule = lalahack.LaLaHack.moduleManager == null ? null : (AutoPotModule)lalahack.LaLaHack.moduleManager.getModule(AutoPotModule.class);
                     if (autoPotModule == null || !autoPotModule.isEnabled() || !autoPotModule.isPottingActive()) {
                        if (!this.hasItemInInventory(Items.PISTON) && !this.hasItemInInventory(Items.STICKY_PISTON)) {
                           this.flagValue = false;
                           this.blockPos = null;
                        } else if (!this.hasItemInInventory(Items.REDSTONE_BLOCK)) {
                           this.flagValue = false;
                           this.powerPos = null;
                        } else {
                           this.stopwatch.reset();
                           this.targetPlayer = null;
                           this.flagValue = false;
                           List<PlayerEntity> list = this.findTargets();
                           if (list.isEmpty()) {
                              this.blockPos = null;
                              this.powerPos = null;
                              this.mapValue.clear();
                           } else {
                              if ((Boolean)this.savePistonSetting.getValue()) {
                                 this.pruneTrackedPlayers(list);
                              }

                              long now = System.currentTimeMillis();
                              this.mapValue.entrySet().removeIf(entry -> isPendingPlacementExpired(now, entry));
                              this.placementTimes.entrySet().removeIf(entry -> this.isRedstoneDelayExpired(now, entry));

                              for (PlayerEntity player : list) {
                                 UUID uuid = player.getUuid();
                                 PendingPlacementEntry pendingPlacementEntry = (PendingPlacementEntry)this.mapValue.get(uuid);
                                 List<BlockPos> list2 = this.findTargetPositions(player);
                                 if (list2.isEmpty()) {
                                    this.uUID = null;
                                    this.mapValue.remove(uuid);
                                 } else {
                                    int index = MathHelper.floor(player.getBoundingBox().minY);
                                    boolean flag = false;
                                    boolean flag2 = false;

                                    for (BlockPos pos : list2) {
                                       if (pos.getY() > index) {
                                          flag = true;
                                       }

                                       if (mc.world.getBlockState(pos).isOf(Blocks.BEDROCK)) {
                                          flag2 = true;
                                       }
                                    }

                                    boolean flag3 = pendingPlacementEntry != null && new Box(pendingPlacementEntry.blockPos).expand(1.6).intersects(player.getBoundingBox());
                                    if (this.isExposedHole(player.getBlockPos())
                                       && !flag3
                                       && (!(Boolean)this.sidePushSetting.getValue() || !this.hasEnoughExposure(player))
                                       && !flag2) {
                                       this.mapValue.remove(uuid);
                                       if ((Boolean)this.savePistonSetting.getValue()) {
                                          this.clearPlayerState(player);
                                       }
                                    } else {
                                       if (uuid.equals(this.uUID)) {
                                          if (this.countValue > 0) {
                                             this.countValue--;
                                             this.targetPlayer = player;
                                             this.flagValue = true;
                                             return;
                                          }

                                          this.uUID = null;
                                       }

                                       if (!this.shouldSavePistonFor(player)) {
                                          if ((Boolean)this.bedrockPushSetting.getValue() && flag2) {
                                             List<BlockPos> list3 = this.findSurroundPositions(player);
                                             boolean flag4 = true;

                                             for (BlockPos pos2 : list3) {
                                                if (!mc.world.getBlockState(pos2).blocksMovement()) {
                                                   flag4 = false;
                                                   break;
                                                }
                                             }

                                             if (flag4) {
                                                this.mapValue.remove(uuid);
                                                if ((Boolean)this.savePistonSetting.getValue()) {
                                                   this.clearPlayerState(player);
                                                }
                                                continue;
                                             }

                                             if (this.bedrockDelayStopwatch.hasElapsed((Long)this.bedrockDelaySetting.getValue()) && this.hasUnplacedAround(player, list2)) {
                                                this.bedrockDelayStopwatch.reset();
                                                this.targetPlayer = player;
                                                this.flagValue = true;
                                                return;
                                             }
                                          }

                                          if (flag) {
                                             if ((Boolean)this.sidePushSetting.getValue()
                                                && this.hasEnoughExposure(player)
                                                && this.sidePushDelayStopwatch.hasElapsed((Long)this.sidePushDelaySetting.getValue())
                                                && this.needsPlacement(player)) {
                                                this.sidePushDelayStopwatch.reset();
                                                this.targetPlayer = player;
                                                this.flagValue = true;
                                                return;
                                             }
                                          } else {
                                             List<BlockPlacementCandidate> list4 = this.buildCandidates(player, list2);
                                             if (!list4.isEmpty() && this.hasPendingPlacement(player, list4)) {
                                                this.targetPlayer = player;
                                                this.flagValue = true;
                                                return;
                                             }
                                          }
                                       }
                                    }
                                 }
                              }

                              if (!this.flagValue) {
                                 this.blockPos = null;
                                 this.powerPos = null;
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

   private List<BlockPlacementCandidate> buildCandidates(PlayerEntity list, List<BlockPos> list2) {
      ArrayList<BlockPlacementCandidate> list3 = new ArrayList<>();
      HashSet set = new HashSet(list2);
      ArrayList<OuterPlacementCandidate> list4 = new ArrayList<>();

      for (Direction dir6 : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
         Direction dir = dir6.getOpposite();

         for (BlockPos pos7 : list2) {
            BlockPos pos = pos7.offset(dir);
            if (!set.contains(pos)) {
               BlockPos pos2 = pos7.offset(dir6);

               for (int i = 0; set.contains(pos2) && i < 6; i++) {
                  pos2 = pos2.offset(dir6);
               }

               boolean flag = mc.world.getBlockState(pos7.up(2)).blocksMovement();
               BlockPos pos3 = flag ? pos2.down() : pos2.up();
               if (!mc.world.getBlockState(pos2).blocksMovement() && !mc.world.getBlockState(pos3).blocksMovement()) {
                  list4.add(new OuterPlacementCandidate(dir6, dir, pos7, pos2));
               }
            }
         }
      }

      if (list4.isEmpty()) {
         return list3;
      } else {
         ArrayList<BlockPlacementCandidate> list5 = new ArrayList<>();

         for (OuterPlacementCandidate outerPlacementCandidate : list4) {
            BlockPos pos4 = outerPlacementCandidate.blockPos.offset(outerPlacementCandidate.oppositeDirection).up();
            if (this.isPistonAt(pos4, outerPlacementCandidate.oppositeDirection) && this.isSideBlocked(list, list2, outerPlacementCandidate.direction, outerPlacementCandidate.blockPos)) {
               list5.add(new BlockPlacementCandidate(outerPlacementCandidate.direction, outerPlacementCandidate.oppositeDirection, outerPlacementCandidate.blockPos, outerPlacementCandidate.outerPos, true));
            }
         }

         if (!list5.isEmpty()) {
            return list5;
         } else {
            for (OuterPlacementCandidate outerPlacementCandidate2 : list4) {
               Direction dir2 = outerPlacementCandidate2.direction;
               Direction dir3 = dir2.rotateYClockwise();
               Direction dir4 = dir2.rotateYCounterclockwise();

               for (BlockPos pos8 : list2) {
                  if (this.sideScore(pos8.subtract(outerPlacementCandidate2.blockPos), dir3) != 0) {
                     for (Direction dir7 : new Direction[]{dir3, dir4}) {
                        BlockPos pos5 = pos8.offset(dir7);
                        if (this.sideScore(pos5.subtract(outerPlacementCandidate2.blockPos), dir3) == 0) {
                           Direction dir5 = dir7.getOpposite();
                           BlockPos pos6 = pos8.offset(dir5).up();
                           if (this.isPistonAt(pos6, dir5)) {
                              list3.add(new BlockPlacementCandidate(dir7, dir5, pos8, pos5, false));
                           }
                        }
                     }
                  }
               }
            }

            return list3;
         }
      }
   }

   private boolean isSideBlocked(PlayerEntity player, List<BlockPos> list, Direction dir, BlockPos pos) {
      Direction dir2 = dir.rotateYClockwise();

      for (BlockPos pos3 : list) {
         if (this.sideScore(pos3.subtract(pos), dir2) != 0) {
            BlockPos pos2 = pos3.offset(dir);

            while (list.contains(pos2)) {
               pos2 = pos2.offset(dir);
            }

            if (mc.world.getBlockState(pos2).blocksMovement()) {
               return false;
            }
         }
      }

      return true;
   }

   private int sideScore(BlockPos pos, Direction dir) {
      return pos.getX() * dir.getOffsetX() + pos.getZ() * dir.getOffsetZ();
   }

   private boolean hasPendingPlacement(PlayerEntity player, List<BlockPlacementCandidate> list) {
      PendingPlacementEntry pendingPlacementEntry = (PendingPlacementEntry)this.mapValue.get(player.getUuid());

      for (BlockPlacementCandidate blockPlacementCandidate : list) {
         double value = 0.0;
         double value2;
         if (blockPlacementCandidate.flagValue) {
            value2 = 5000.0;
         } else {
            value2 = 1000.0;
         }

         if (pendingPlacementEntry != null && blockPlacementCandidate.secondaryDirection == pendingPlacementEntry.direction) {
            value2 += 500.0;
         }

         if (pendingPlacementEntry != null && blockPlacementCandidate.secondaryDirection == pendingPlacementEntry.direction.getOpposite()) {
            value2 -= 9999.0;
         }

         int index = this.countExposedSides(blockPlacementCandidate.secondaryBlockPos, blockPlacementCandidate.secondaryDirection);
         value2 += (double)(index * 40);
         if (index == 0) {
            value2 -= 150.0;
         }

         BlockPos pos = blockPlacementCandidate.blockPos.offset(blockPlacementCandidate.secondaryDirection).up();
         if (this.canPlaceAt(pos)) {
            value2 += 25.0;
         }

         if (BlockUtil.findDirection(pos, (Double)this.placeRangeSetting.getValue()) != null) {
            value2 += 15.0;
         }

         BlockState state = mc.world.getBlockState(pos);
         if (state.getBlock() instanceof PistonBlock && this.isSameFace(pos, blockPlacementCandidate.secondaryDirection)) {
            value2 += 150.0;
         }

         blockPlacementCandidate.ratio = value2;
      }

      list.sort(Comparator.comparingDouble(BlockOuterModule::negatedExposureRatio));

      for (BlockPlacementCandidate blockPlacementCandidate2 : list) {
         BlockPos pos2 = blockPlacementCandidate2.blockPos.offset(blockPlacementCandidate2.secondaryDirection).up();
         BlockState state2 = mc.world.getBlockState(pos2);
         if (state2.getBlock() instanceof PistonBlock) {
            if (!this.isSameFace(pos2, blockPlacementCandidate2.secondaryDirection)) {
               if ((Boolean)this.autoMineSetting.getValue()) {
                  this.damageOrMine(pos2);
               }
               continue;
            }

            this.blockPos = pos2;
            BlockPos pos3 = this.findAirNeighbor(pos2);
            this.trackPlacement(player, blockPlacementCandidate2.secondaryDirection, blockPlacementCandidate2.blockPos);
            if (pos3 != null) {
               this.powerPos = pos3;
               if ((Boolean)this.autoMineSetting.getValue()) {
                  BlockPos pos4 = this.mineTargetSetting.getValue() == ExplosionKind.PISTON ? pos2 : pos3;
                  this.breakBlock(pos4);
                  if (this.mineDelayStopwatch.hasElapsed(((Double)this.mineDelaySetting.getValue()).longValue())) {
                     this.damageOrMine(pos4);
                     this.trackPiston(player);
                  }
               }

               return true;
            }

            if (this.isRecentlyFailed(pos2, blockPlacementCandidate2.secondaryDirection, blockPlacementCandidate2.blockPos)) {
               this.mineDelayStopwatch.reset();
               this.trackPiston(player);
               return true;
            }
         }

         if (!this.isVerticalGap(pos2, player)) {
            this.breakCrystalAt(pos2);
            if (this.canPlaceAt(pos2)) {
               if (BlockUtil.findDirection(pos2, (Double)this.placeRangeSetting.getValue()) != null || !this.tryPlace(pos2, blockPlacementCandidate2.blockPos, blockPlacementCandidate2.secondaryDirection)) {
                  this.trackPlacement(player, blockPlacementCandidate2.secondaryDirection, blockPlacementCandidate2.blockPos);
                  this.placeAt(blockPlacementCandidate2.secondaryDirection, pos2, blockPlacementCandidate2.blockPos);
                  this.mineDelayStopwatch.reset();
                  this.trackPiston(player);
                  return true;
               }
               break;
            }
         }
      }

      return false;
   }

   private void trackPlacement(PlayerEntity player, Direction dir, BlockPos pos) {
      PendingPlacementEntry pendingPlacementEntry = this.mapValue.computeIfAbsent(player.getUuid(), id -> createPendingPlacement(dir, pos, id));
      pendingPlacementEntry.timeValue = System.currentTimeMillis();
   }

   private int countExposedSides(BlockPos pos, Direction dir) {
      int count = 0;

      for (Direction dir2 : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
         if (dir2 != dir) {
            BlockPos pos2 = pos.offset(dir2);
            if (!mc.world.getBlockState(pos2).blocksMovement() && !mc.world.getBlockState(pos2.up()).blocksMovement()) {
               count++;
            }
         }
      }

      return count;
   }

   private int countEmptySides(BlockPos pos) {
      int count = 0;

      for (Direction dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
         BlockPos pos2 = pos.offset(dir);
         if (!mc.world.getBlockState(pos2).blocksMovement() && !mc.world.getBlockState(pos2.up()).blocksMovement()) {
            count++;
         }
      }

      return count;
   }

   private boolean isExposedHole(BlockPos pos) {
      return !mc.world.getBlockState(pos).blocksMovement() && this.countEmptySides(pos) >= 3;
   }

   private boolean shouldIgnorePlayer(BlockPos pos, PlayerEntity player) {
      if (mc.world != null && pos != null && player != null) {
         if (player.getY() - player.lastY > 0.05) {
            return false;
         } else if (player.getY() >= (double)pos.getY() + 0.5) {
            return false;
         } else {
            BlockState state = mc.world.getBlockState(pos);
            if (!state.blocksMovement()) {
               return false;
            } else {
               VoxelShape voxelShape = state.getCollisionShape(mc.world, pos);
               if (voxelShape.isEmpty()) {
                  return false;
               } else {
                  VoxelShape voxelShape2 = voxelShape.offset((double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
                  Box box = player.getBoundingBox().contract(0.04, 0.0, 0.04);
                  return VoxelShapes.matchesAnywhere(VoxelShapes.cuboid(box), voxelShape2, BooleanBiFunction.AND);
               }
            }
         }
      } else {
         return false;
      }
   }

   private List<BlockPos> findTargetPositions(PlayerEntity list) {
      ArrayList<BlockPos> list2 = new ArrayList<>();
      if (mc.world == null) {
         return list2;
      } else {
         Box box = list.getBoundingBox();
         int index = MathHelper.floor(box.minX);
         int index2 = MathHelper.floor(box.maxX);
         int index3 = MathHelper.floor(box.minY);
         int index4 = MathHelper.floor(box.maxY);
         int index5 = MathHelper.floor(box.minZ);
         int index6 = MathHelper.floor(box.maxZ);
         net.minecraft.util.math.BlockPos.Mutable mutable = new net.minecraft.util.math.BlockPos.Mutable();

         for (int i = index; i <= index2; i++) {
            for (int j = index3; j <= index4; j++) {
               for (int k = index5; k <= index6; k++) {
                  mutable.set(i, j, k);
                  if (this.shouldIgnorePlayer(mutable, list)) {
                     list2.add(mutable.toImmutable());
                  }
               }
            }
         }

         return list2;
      }
   }

   private double calcExposure(PlayerEntity player) {
      Box box = player.getBoundingBox().contract(0.04, 0.0, 0.04);
      int index = MathHelper.floor(box.minY);
      int index2 = MathHelper.floor(box.maxY);
      int count = 0;
      int count2 = 0;
      net.minecraft.util.math.BlockPos.Mutable mutable = new net.minecraft.util.math.BlockPos.Mutable();

      for (int i = index; i <= index2; i++) {
         for (double value3 : doubleArray) {
            for (double value4 : doubleArray) {
               double value = box.minX + (box.maxX - box.minX) * value3;
               double value2 = box.minZ + (box.maxZ - box.minZ) * value4;
               mutable.set(MathHelper.floor(value), i, MathHelper.floor(value2));
               count2++;
               if (!mc.world.getBlockState(mutable).blocksMovement()) {
                  count++;
               }
            }
         }
      }

      return count2 == 0 ? 0.0 : 100.0 * (double)count / (double)count2;
   }

   private boolean hasEnoughExposure(PlayerEntity player) {
      double value = this.calcExposure(player);
      return value >= (Double)this.minExposureSetting.getValue() && value <= (Double)this.maxExposureSetting.getValue();
   }

   private List<BlockPos> findSurroundPositions(PlayerEntity list) {
      ArrayList<BlockPos> list2 = new ArrayList<>();
      Box box = list.getBoundingBox().contract(0.04, 0.0, 0.04);
      int index = MathHelper.floor(box.minX);
      int index2 = MathHelper.floor(box.maxX);
      int index3 = MathHelper.floor(box.minY);
      int index4 = MathHelper.floor(box.maxY);
      int index5 = MathHelper.floor(box.minZ);
      int index6 = MathHelper.floor(box.maxZ);

      for (int i = index; i <= index2; i++) {
         for (int j = index3; j <= index4; j++) {
            for (int k = index5; k <= index6; k++) {
               if (new Box((double)i, (double)j, (double)k, (double)i + 1.0, (double)j + 1.0, (double)k + 1.0).intersects(box)) {
                  list2.add(new BlockPos(i, j, k));
               }
            }
         }
      }

      return list2;
   }

   private BlockPos findCrystalBasePos(PlayerEntity player) {
      Box box = player.getBoundingBox().contract(0.04, 0.0, 0.04);
      int index = MathHelper.floor(player.getY());
      BlockPos pos = null;
      BlockPos pos2 = null;

      for (BlockPos pos3 : this.findSurroundPositions(player)) {
         if (new Box(pos3).intersects(box) && !mc.world.getBlockState(pos3).blocksMovement()) {
            if (pos3.getY() == index) {
               pos = pos3;
            } else if (pos3.getY() == index + 1) {
               pos2 = pos3;
            }
         }
      }

      return pos != null ? pos : pos2;
   }

   private boolean needsPlacement(PlayerEntity player) {
      BlockPos pos = this.findCrystalBasePos(player);
      if (pos == null) {
         return false;
      } else {
         int index = MathHelper.floor(player.getY());

         for (Direction dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
            if (this.isFaceExposed(player, dir)) {
               BlockPos pos2 = pos.offset(dir);
               if (!mc.world.getBlockState(pos2).blocksMovement()) {
                  BlockPos pos3 = pos.offset(dir.getOpposite());
                  if (pos3.getY() <= index + 1 && !this.isVerticalGap(pos3, player)) {
                     BlockState state = mc.world.getBlockState(pos3);
                     if (state.getBlock() instanceof PistonBlock) {
                        if (!this.isSameFace(pos3, dir.getOpposite())) {
                           if ((Boolean)this.autoMineSetting.getValue()) {
                              this.damageOrMine(pos3);
                           }
                        } else {
                           this.trackPlacement(player, dir.getOpposite(), pos);
                           if (this.findAirNeighbor(pos3) != null) {
                              this.trackPiston(player);
                              this.setTargetPlayer(player);
                              return true;
                           }

                           if (this.isRecentlyFailed(pos3, dir.getOpposite(), pos)) {
                              this.trackPiston(player);
                              this.setTargetPlayer(player);
                              return true;
                           }
                        }
                     } else if (!this.canPlaceAt(pos3)) {
                        if (this.isPiston(state) && (Boolean)this.autoMineSetting.getValue()) {
                           this.damageOrMine(pos3);
                        }
                     } else if (BlockUtil.findDirection(pos3, (Double)this.placeRangeSetting.getValue()) == null) {
                        this.tryPlace(pos3, pos, dir.getOpposite());
                     } else {
                        this.trackPlacement(player, dir.getOpposite(), pos);
                        if (this.placeAt(dir.getOpposite(), pos3, pos)) {
                           this.trackPiston(player);
                           this.setTargetPlayer(player);
                           return true;
                        }
                     }
                  }
               }
            }
         }

         return false;
      }
   }

   private boolean hasUnplacedAround(PlayerEntity player, List<BlockPos> list) {
      List<BlockPos> list2 = this.findSurroundPositions(player);
      int index = MathHelper.floor(player.getY());

      for (BlockPos pos3 : list) {
         if (mc.world.getBlockState(pos3).isOf(Blocks.BEDROCK)) {
            for (Direction dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
               BlockPos pos = pos3.offset(dir);
               if (!mc.world.getBlockState(pos).blocksMovement() && list2.contains(pos)) {
                  BlockPos pos2 = pos.offset(dir);
                  if (pos2.getY() <= index + 1 && !this.isVerticalGap(pos2, player)) {
                     BlockState state = mc.world.getBlockState(pos2);
                     if (state.getBlock() instanceof PistonBlock) {
                        if (this.isSameFace(pos2, dir)) {
                           this.trackPlacement(player, dir, pos3);
                           if (this.findAirNeighbor(pos2) != null) {
                              this.trackPiston(player);
                              this.setTargetPlayer(player);
                              return true;
                           }

                           if (this.isRecentlyFailed(pos2, dir, pos3)) {
                              this.trackPiston(player);
                              this.setTargetPlayer(player);
                              return true;
                           }
                        }
                     } else if (this.canPlaceAt(pos2) && BlockUtil.findDirection(pos2, (Double)this.placeRangeSetting.getValue()) != null) {
                        this.trackPlacement(player, dir, pos3);
                        if (this.placeAt(dir, pos2, pos3)) {
                           this.trackPiston(player);
                           this.setTargetPlayer(player);
                           return true;
                        }
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   private boolean isFaceExposed(PlayerEntity player, Direction dir) {
      Box box = player.getBoundingBox().contract(0.04, 0.0, 0.04);
      net.minecraft.util.math.Direction.Axis axis = dir.getAxis();
      boolean flag = axis == net.minecraft.util.math.Direction.Axis.X;
      boolean flag2 = dir.getDirection().offset() > 0;
      double value = flag ? box.minX : box.minZ;
      double value2 = flag ? box.maxX : box.maxZ;
      double value3 = flag ? box.minZ : box.minX;
      double value4 = flag ? box.maxZ : box.maxX;
      int index = MathHelper.floor(flag2 ? value : value - 1.0);
      int index2 = MathHelper.floor(flag2 ? value2 + 1.0 : value2);
      int index3 = MathHelper.floor(value3);
      int index4 = MathHelper.floor(value4);
      int index5 = MathHelper.floor(box.minY);
      int index6 = MathHelper.floor(box.maxY);
      double value5 = 0.0;
      double value6 = 1.0;
      net.minecraft.util.math.BlockPos.Mutable mutable = new net.minecraft.util.math.BlockPos.Mutable();

      for (int i = index; i <= index2; i++) {
         for (int j = index3; j <= index4; j++) {
            for (int k = index5; k <= index6; k++) {
               if (flag) {
                  mutable.set(i, k, j);
               } else {
                  mutable.set(j, k, i);
               }

               BlockState state = mc.world.getBlockState(mutable);
               if (state.blocksMovement()) {
                  double value7 = (double)i;
                  double value8 = (double)i + 1.0;
                  boolean flag3 = value4 > (double)j
                     && value3 < (double)j + 1.0
                     && box.maxY > (double)k
                     && box.minY < (double)k + 1.0;
                  if (flag3) {
                     if (value8 > value && value7 < value2) {
                        value5 = Math.max(value5, flag2 ? value8 - value : value2 - value7);
                     } else if (flag2 ? value7 >= value2 : value8 <= value) {
                        value6 = Math.min(value6, Math.max(0.0, flag2 ? value7 - value2 : value - value8));
                     }
                  }
               }
            }
         }
      }

      return value6 >= value5 - 1.0E-6;
   }

   private boolean isPiston(BlockState state) {
      return state.getBlock() instanceof PistonBlock || state.getBlock() instanceof PistonHeadBlock || state.getBlock() == Blocks.MOVING_PISTON;
   }

   private boolean isPistonAt(BlockPos pos, Direction dir) {
      BlockState state = mc.world.getBlockState(pos);
      if (state.getBlock() instanceof PistonBlock) {
         return this.isSameFace(pos, dir);
      } else {
         if (this.isPiston(state) && (Boolean)this.autoMineSetting.getValue()) {
            this.damageOrMine(pos);
         }

         return state.isReplaceable();
      }
   }

   private void breakBlock(BlockPos pos) {
      SpeedMineModule speedMineModule = SpeedMineModule.INSTANCE;
      if (speedMineModule != null && speedMineModule.isEnabled()) {
         BlockPos pos2 = SpeedMineModule.getTargetBlockPos();
         if (pos2 == null || !pos2.equals(pos)) {
            speedMineModule.damageBlock(pos);
         }
      }
   }

   private void damageOrMine(BlockPos pos) {
      SpeedMineModule speedMineModule = SpeedMineModule.INSTANCE;
      if (speedMineModule != null && speedMineModule.isEnabled()) {
         BlockPos pos2 = SpeedMineModule.getTargetBlockPos();
         if (pos2 != null && pos2.equals(pos)) {
            speedMineModule.tickRetarget();
         } else {
            speedMineModule.damageBlock(pos);
         }
      }
   }

   private boolean placeAt(Direction dir, BlockPos pos, BlockPos pos2) {
      Direction dir2 = BlockUtil.findDirection(pos, (Double)this.placeRangeSetting.getValue());
      if (dir2 == null) {
         return false;
      } else {
         this.blockPos = pos;
         float value = this.getYawFor(dir);
         float value2 = this.getVerticalOffset(pos);
         Runnable action = () -> this.placePiston(pos, dir2, dir, pos2);
         this.rotateThenRun(new AimRotation(value, value2), action);
         return true;
      }
   }

   private boolean isRecentlyFailed(BlockPos pos, Direction dir, BlockPos pos2) {
      Long value = (Long)this.placementTimes.get(pos);
      if (value != null && System.currentTimeMillis() - value < ((Double)this.redstoneDelaySetting.getValue()).longValue()) {
         return true;
      } else {
         Direction dir2 = this.getPistonDirection(pos);
         Direction dir3 = dir.getOpposite();
         BlockPos pos3 = pos2.offset(dir3);

         for (Direction dir4 : Direction.values()) {
            if (dir4 != dir2) {
               BlockPos pos4 = pos.offset(dir4);
               if (!pos4.equals(pos3) && !pos4.equals(pos3.up())) {
                  this.breakCrystalAt(pos4);
                  if (!this.canSkipPlacement(pos4)) {
                     this.placementTimes.put(pos.toImmutable(), System.currentTimeMillis());
                     return true;
                  }
               }
            }
         }

         return false;
      }
   }

   private boolean canSkipPlacement(BlockPos pos) {
      if (!this.canPlaceAt(pos)) {
         return true;
      } else {
         Direction dir = BlockUtil.findDirection(pos, (Double)this.placeRangeSetting.getValue());
         if (dir == null) {
            return true;
         } else {
            Vec3d vec = BlockUtil.getPlacementVec(pos, dir);
            Runnable action = () -> this.placeRedstoneAt(pos, dir);
            this.powerPos = pos;
            this.rotateThenRun(AimRotation.fromVec(vec), action);
            return false;
         }
      }
   }

   private boolean tryPlace(BlockPos pos, BlockPos pos2, Direction dir) {
      if (BlockUtil.findDirection(pos, (Double)this.placeRangeSetting.getValue()) != null) {
         return false;
      } else {
         BlockPos pos3 = pos.down();
         Direction dir2 = dir.getOpposite();
         BlockPos pos4 = pos2.offset(dir2);
         if (pos3.equals(pos4) || pos3.equals(pos4.up())) {
            return true;
         } else if (!this.canPlaceAt(pos3)) {
            return true;
         } else {
            Direction dir3 = BlockUtil.findDirection(pos3, (Double)this.placeRangeSetting.getValue());
            if (dir3 == null) {
               return true;
            } else {
               Vec3d vec = BlockUtil.getPlacementVec(pos3, dir3);
               Runnable action = () -> this.placeRedstoneBelow(pos3, dir3);
               this.powerPos = pos3;
               this.rotateThenRun(AimRotation.fromVec(vec), action);
               return false;
            }
         }
      }
   }

   private BlockPos findAirNeighbor(BlockPos pos) {

      for (Direction dir : Direction.values()) {
         BlockPos pos2 = pos.offset(dir);
         if (mc.world.getBlockState(pos2).isOf(Blocks.REDSTONE_BLOCK)) {
            return pos2;
         }
      }

      return null;
   }

   private boolean canPlaceAt(BlockPos pos) {
      if (mc.player.getEyePos().squaredDistanceTo(pos.toCenterPos()) > (Double)this.placeRangeSetting.getValue() * (Double)this.placeRangeSetting.getValue()) {
         return false;
      } else if (!mc.world.getBlockState(pos).isReplaceable()) {
         return false;
      } else {
         Box box = new Box(pos);

         for (Entity entity : mc.world.getEntitiesByClass(Entity.class, box, Entity::isAlive)) {
            if (!(entity instanceof ItemEntity) && !(entity instanceof ExperienceOrbEntity)) {
               return false;
            }
         }

         return true;
      }
   }

   private void rotateThenRun(AimRotation aimRotation, Runnable action) {
      if ((Boolean)this.rotateSetting.getValue() && lalahack.LaLaHack.rotationManager != null && this.rotateModeSetting.getValue() != RotateMode8.NONE) {
         RotateMode8 rotateMode8 = (RotateMode8)this.rotateModeSetting.getValue();
         if (rotateMode8 == RotateMode8.C06) {
            lalahack.LaLaHack.rotationManager.rotateOnTick(aimRotation, 800, action);
         } else {
            lalahack.LaLaHack.rotationManager.rotate(aimRotation, 800, action, rotateMode8.toRotateMode(), this, this::isEnabled);
         }
      } else {
         action.run();
      }
   }

   private void breakCrystalAt(BlockPos pos) {
      if ((Boolean)this.breakCrystalSetting.getValue() && mc.world != null) {
         if (this.explodeModeSetting.getValue() == SwingType2.PACKET) {
            for (EndCrystalEntity crystal : mc.world.getNonSpectatingEntities(EndCrystalEntity.class, new Box(pos).expand(2.0))) {
               if (crystal.squaredDistanceTo((double)pos.getX() + 0.5, (double)pos.getY(), (double)pos.getZ() + 0.5) <= 4.0) {
                  mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(crystal, mc.player.isSneaking()));
                  this.swingHand(Hand.MAIN_HAND);
                  return;
               }
            }
         } else {
            for (EndCrystalEntity crystal2 : mc.world.getNonSpectatingEntities(EndCrystalEntity.class, new Box(pos).expand(2.0))) {
               if (crystal2.squaredDistanceTo((double)pos.getX() + 0.5, (double)pos.getY(), (double)pos.getZ() + 0.5) <= 4.0) {
                  mc.interactionManager.attackEntity(mc.player, crystal2);
                  this.swingHand(Hand.MAIN_HAND);
                  return;
               }
            }
         }
      }
   }

   private boolean isSameFace(BlockPos pos, Direction dir) {
      Direction dir2 = this.getPistonDirection(pos);
      return dir2 != null && dir2.getOpposite() == dir;
   }

   private Direction getPistonDirection(BlockPos pos) {
      BlockState state = mc.world.getBlockState(pos);
      return state.getBlock() instanceof PistonBlock ? (Direction)state.get(Properties.FACING) : null;
   }

   private float getVerticalOffset(BlockPos pos) {
      double value = (double)pos.getY() + 0.5 - (mc.player.getY() + (double)mc.player.getStandingEyeHeight());
      double value2 = (double)pos.getX() + 0.5 - mc.player.getX();
      double value3 = (double)pos.getZ() + 0.5 - mc.player.getZ();
      double value4 = Math.sqrt(value2 * value2 + value3 * value3);
      float value5 = (float)(-Math.toDegrees(Math.atan2(value, value4)));
      return (float)Math.max(-30.0, Math.min(30.0, (double)value5));
   }

   private float getYawFor(Direction dir) {
      return switch (DirectionSwitchMap2.intArray[dir.ordinal()]) {
         case 1 -> -90.0F;
         case 2 -> 90.0F;
         case 3 -> 180.0F;
         case 4 -> 0.0F;
         default -> mc.player.getYaw();
      };
   }

   private boolean isVerticalGap(BlockPos pos, PlayerEntity player) {
      double value = mc.player.getY() - player.getY();
      return (value <= -1.0 || value >= 2.0) && mc.player.squaredDistanceTo(pos.toCenterPos()) < 6.76;
   }

   private boolean isMoving() {
      return mc.player.forwardSpeed != 0.0F || mc.player.sidewaysSpeed != 0.0F;
   }

   private boolean isEatingPaused() {
      if (!(Boolean)this.eatPauseSetting.getValue()) {
         return false;
      } else {
         return !mc.player.isUsingItem()
            ? false
            : mc.player.getActiveItem().getItem() instanceof PotionItem || mc.player.getActiveItem().contains(DataComponentTypes.FOOD);
      }
   }

   private boolean hasItemInInventory(Item item) {
      for (int i = 0; i < 36; i++) {
         if (mc.player.getInventory().getStack(i).isOf(item)) {
            return true;
         }
      }

      return false;
   }

   private List<PlayerEntity> findTargets() {
      ArrayList<PlayerEntity> list = new ArrayList<>();
      double value = (Double)this.targetRangeSetting.getValue() * (Double)this.targetRangeSetting.getValue();

      for (PlayerEntity player : mc.world.getPlayers()) {
         if (player != mc.player
            && player.isAlive()
            && !player.isSpectator()
            && (lalahack.LaLaHack.friendManager == null || !lalahack.LaLaHack.friendManager.isFriend(player))
            && mc.player.squaredDistanceTo(player) <= value) {
            list.add(player);
         }
      }

      return list;
   }

   private boolean shouldSavePistonFor(PlayerEntity player) {
      if (!(Boolean)this.savePistonSetting.getValue()) {
         return false;
      } else {
         Long value = (Long)this.nextUpdateTimes.get(player.getUuid());
         if (value != null) {
            if (System.currentTimeMillis() < value) {
               return true;
            }

            this.nextUpdateTimes.remove(player.getUuid());
            this.tryCounts.remove(player.getUuid());
         }

         return false;
      }
   }

   private void trackPiston(PlayerEntity player) {
      if ((Boolean)this.savePistonSetting.getValue()) {
         UUID uuid = player.getUuid();
         int index = this.tryCounts.getOrDefault(uuid, 0) + 1;
         this.tryCounts.put(uuid, index);
         if (index >= (Integer)this.tryCountSetting.getValue()) {
            this.nextUpdateTimes.put(uuid, System.currentTimeMillis() + ((Double)this.updateDelaySetting.getValue()).longValue());
            this.tryCounts.remove(uuid);
         }
      }
   }

   private void clearPlayerState(PlayerEntity player) {
      this.tryCounts.remove(player.getUuid());
      this.nextUpdateTimes.remove(player.getUuid());
   }

   private void pruneTrackedPlayers(List<PlayerEntity> set) {
      HashSet set2 = new HashSet();

      for (PlayerEntity player : set) {
         set2.add(player.getUuid());
      }

      this.tryCounts.keySet().removeIf(id -> isUuidAbsent(set2, id));
   }

   private SwitchMode getSwitchMode() {
      SwitchMode12 switchMode12 = (SwitchMode12)this.switchModeSetting.getValue();
      if (switchMode12 != SwitchMode12.DEFAULT) {
         return switchMode12.toSwitchMode();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         return antiCheatModule == null ? SwitchMode.NONE : (SwitchMode)antiCheatModule.switchModeSetting.getValue();
      }
   }

   private void tickMoveFix() {
      if (this.moveFixSetting.getValue() != AntiHungerMode.OFF) {
         if (this.moveFixSetting.getValue() == AntiHungerMode.SPRINT_PACKET) {
            this.sprinting = mc.player.isSprinting();
            if (this.sprinting) {
               mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode.STOP_SPRINTING));
            }
         }
      }
   }

   private void tickMoveFixPost() {
      if (this.moveFixSetting.getValue() != AntiHungerMode.OFF) {
         if (this.moveFixSetting.getValue() == AntiHungerMode.SPRINT_PACKET && this.sprinting) {
            mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode.START_SPRINTING));
         }
      }
   }

   private void setTargetPlayer(PlayerEntity player) {
      this.uUID = player.getUuid();
      this.countValue = 3;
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

   @Subscribe
   @Override
   public void onRender3D(Render3DEvent event) {
      if ((Boolean)this.renderSetting.getValue()) {
         if (this.blockPos != null) {
            Render2DUtil.drawBoxOutline(event.getMatrices(), new Box(this.blockPos), (Color)this.pistonColorSetting.getValue());
            Render2DUtil.drawBoxOutlineWithWidth(event.getMatrices(), new Box(this.blockPos), (Color)this.pistonOutlineSetting.getValue(), 1.5F);
         }

         if (this.powerPos != null) {
            Render2DUtil.drawBoxOutline(event.getMatrices(), new Box(this.powerPos), (Color)this.redstoneColorSetting.getValue());
            Render2DUtil.drawBoxOutlineWithWidth(event.getMatrices(), new Box(this.powerPos), (Color)this.redstoneOutlineSetting.getValue(), 1.5F);
         }
      }
   }

   private static boolean isUuidAbsent(Set set, UUID uuid) {
      return !set.contains(uuid);
   }

   private void placeRedstoneBelow(BlockPos pos, Direction dir) {
      this.tickMoveFix();
      SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(BlockOuterModule::isRedstoneBlockStack, this.getSwitchMode(), this);
      if (switchResult.isSuccess()) {
         BlockUtil.tryPlaceBlock(pos, false, Hand.MAIN_HAND, true, dir);
         lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
      }

      this.tickMoveFixPost();
   }

   private static boolean isRedstoneBlockStack(ItemStack stack) {
      return stack.isOf(Items.REDSTONE_BLOCK);
   }

   private void placeRedstoneAt(BlockPos pos, Direction dir) {
      this.tickMoveFix();
      SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(BlockOuterModule::isRedstoneBlock, this.getSwitchMode(), this);
      if (switchResult.isSuccess()) {
         BlockUtil.tryPlaceBlock(pos, false, Hand.MAIN_HAND, true, dir);
         lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
      }

      this.tickMoveFixPost();
   }

   private static boolean isRedstoneBlock(ItemStack stack) {
      return stack.isOf(Items.REDSTONE_BLOCK);
   }

   private void placePiston(BlockPos pos, Direction dir, Direction dir2, BlockPos pos2) {
      this.tickMoveFix();
      SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(BlockOuterModule::isPistonItem, this.getSwitchMode(), this);
      boolean flag = false;
      if (switchResult.isSuccess()) {
         flag = BlockUtil.tryPlaceBlock(pos, false, Hand.MAIN_HAND, true, dir);
         lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
      }

      this.tickMoveFixPost();
      if (flag) {
         if (this.findAirNeighbor(pos) != null) {
            this.mineDelayStopwatch.reset();
         } else {
            this.isRecentlyFailed(pos, dir2, pos2);
         }
      }
   }

   private static boolean isPistonItem(ItemStack stack) {
      if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof PistonBlock) {
         return true;
      }

      return false;
   }

   private static PendingPlacementEntry createPendingPlacement(Direction dir, BlockPos pos, UUID uuid) {
      return new PendingPlacementEntry(dir, pos.toImmutable());
   }

   private static double negatedExposureRatio(BlockPlacementCandidate blockPlacementCandidate) {
      return -blockPlacementCandidate.ratio;
   }

   private boolean isRedstoneDelayExpired(long time, Entry entry) {
      return time - (Long)entry.getValue() > ((Double)this.redstoneDelaySetting.getValue()).longValue() * 2L;
   }

   private static boolean isPendingPlacementExpired(long time, Entry entry) {
      return time - ((PendingPlacementEntry)entry.getValue()).timeValue > 2500L;
   }

   private boolean redstoneOutlineVisibility(Color color) {
      return this.pageSetting.getValue() == ModuleOption3.RENDER && (Boolean)this.renderSetting.getValue();
   }

   private boolean redstoneColorVisibility(Color color) {
      return this.pageSetting.getValue() == ModuleOption3.RENDER && (Boolean)this.renderSetting.getValue();
   }

   private boolean pistonOutlineVisibility(Color color) {
      return this.pageSetting.getValue() == ModuleOption3.RENDER && (Boolean)this.renderSetting.getValue();
   }

   private boolean pistonColorVisibility(Color color) {
      return this.pageSetting.getValue() == ModuleOption3.RENDER && (Boolean)this.renderSetting.getValue();
   }

   private boolean renderVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption3.RENDER;
   }

   private boolean updateDelayVisibility(Double value) {
      return this.pageSetting.getValue() == ModuleOption3.MINING && (Boolean)this.savePistonSetting.getValue();
   }

   private boolean tryCountVisibility(Integer integer) {
      return this.pageSetting.getValue() == ModuleOption3.MINING && (Boolean)this.savePistonSetting.getValue();
   }

   private boolean savePistonVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption3.MINING;
   }

   private boolean mineDelayVisibility(Double value) {
      return this.pageSetting.getValue() == ModuleOption3.MINING && (Boolean)this.autoMineSetting.getValue();
   }

   private boolean mineTargetVisibility(ExplosionKind explosionKind) {
      return this.pageSetting.getValue() == ModuleOption3.MINING && (Boolean)this.autoMineSetting.getValue();
   }

   private boolean autoMineVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption3.MINING;
   }

   private boolean bedrockDelayVisibility(Long value) {
      return this.pageSetting.getValue() == ModuleOption3.SPECIAL && (Boolean)this.bedrockPushSetting.getValue();
   }

   private boolean bedrockPushVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption3.SPECIAL;
   }

   private boolean maxExposureVisibility(Double value) {
      return this.pageSetting.getValue() == ModuleOption3.SPECIAL && (Boolean)this.sidePushSetting.getValue();
   }

   private boolean minExposureVisibility(Double value) {
      return this.pageSetting.getValue() == ModuleOption3.SPECIAL && (Boolean)this.sidePushSetting.getValue();
   }

   private boolean sidePushDelayVisibility(Long value) {
      return this.pageSetting.getValue() == ModuleOption3.SPECIAL && (Boolean)this.sidePushSetting.getValue();
   }

   private boolean sidePushVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption3.SPECIAL;
   }

   private boolean explodeModeVisibility(SwingType2 swingType2) {
      return this.pageSetting.getValue() == ModuleOption3.BREAK && (Boolean)this.breakCrystalSetting.getValue();
   }

   private boolean breakCrystalVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption3.BREAK;
   }

   private boolean moveFixVisibility(AntiHungerMode antiHungerMode) {
      return this.pageSetting.getValue() == ModuleOption3.GENERAL;
   }

   private boolean containerPauseVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption3.GENERAL;
   }

   private boolean eatPauseVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption3.GENERAL;
   }

   private boolean pauseOnUseVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption3.GENERAL;
   }

   private boolean pauseOnMoveVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption3.GENERAL;
   }

   private boolean swingVisibility(SwingMode4 swingMode4) {
      return this.pageSetting.getValue() == ModuleOption3.GENERAL;
   }

   private boolean switchModeVisibility(SwitchMode12 switchMode12) {
      return this.pageSetting.getValue() == ModuleOption3.GENERAL;
   }

   private boolean rotateModeVisibility(RotateMode8 rotateMode8) {
      return this.pageSetting.getValue() == ModuleOption3.GENERAL && (Boolean)this.rotateSetting.getValue();
   }

   private boolean rotateVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption3.GENERAL;
   }

   private boolean redstoneDelayVisibility(Double value) {
      return this.pageSetting.getValue() == ModuleOption3.GENERAL;
   }

   private boolean delayVisibility(Double value) {
      return this.pageSetting.getValue() == ModuleOption3.GENERAL;
   }

   private boolean placeRangeVisibility(Double value) {
      return this.pageSetting.getValue() == ModuleOption3.GENERAL;
   }

   private boolean targetRangeVisibility(Double value) {
      return this.pageSetting.getValue() == ModuleOption3.GENERAL;
   }
}
