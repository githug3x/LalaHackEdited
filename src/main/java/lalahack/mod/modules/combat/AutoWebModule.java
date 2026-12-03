package lalahack.mod.modules.combat;

import bichi.event.system.Subscribe;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.MathHelper;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.lifecycle.ClientTickPostEvent;
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.mod.modules.player.SpeedMineModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.placement.PlaceStatus;
import lalahack.mod.settings.enums.combat.rotation.rotation_mode.RotateMode11;
import lalahack.mod.settings.enums.combat.rotation.rotation_mode.RotateMode2_0308;
import lalahack.mod.settings.enums.combat.rotation.swing.SwingMode6;
import lalahack.mod.settings.enums.combat.rotation.switching.general.SwitchMode10;
import lalahack.mod.settings.enums.combat.rotation.switching.rotation.RotateModeSwitchMap32;
import lalahack.mod.settings.enums.lifecycle.EventTiming2;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.mod.settings.enums.ui.ModuleOption5;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.domain.world.BlockUtil;
import lalahack.util.entity.combat.HitboxPredictionUtil;
import lalahack.util.misc.game.MotionPrediction;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.enums.SwitchResult;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;

public final class AutoWebModule extends Module {
   public static AutoWebModule autoWebModule;
   public final Setting<ModuleOption5> pageSetting = this.addEnum("Page", ModuleOption5.GENERAL);
   public final Setting<Long> placeDelaySetting = this.addNumber("PlaceDelay", 50L, 0L, 500L, 1L);
   public final Setting<Integer> blocksPerSetting = this.addNumber("BlocksPer", 2, 1, 10);
   public final Setting<Integer> predictTicksSetting = this.addNumber("PredictTicks", 21, 0, 50);
   public final Setting<Integer> maxWebsSetting = this.addNumber("MaxWebs", 8, 1, 8);
   public final Setting<Double> placeRangeSetting = this.addNumber("PlaceRange", 5.0, 0.0, 6.0, 0.1);
   public final Setting<Double> targetRangeSetting = this.addNumber("TargetRange", 6.2, 0.0, 8.0, 0.1);
   public final Setting<Boolean> detectMiningSetting = this.addBoolean("DetectMining", true);
   public final Setting<EventTiming2> timingSetting = this.addEnum("Timing", EventTiming2.PRE);
   public final Setting<Boolean> feetSetting = this.addBoolean("Feet", true);
   public final Setting<Boolean> feetExtendSetting = this.addBoolean("FeetExtend", false);
   public final Setting<Boolean> faceSetting = this.addBoolean("Face", false);
   public final Setting<Boolean> downSetting = this.addBoolean("Down", false);
   public final Setting<Boolean> usingPauseSetting = this.addBoolean("UsingPause", true);
   public final Setting<SwitchMode10> switchModeSetting = this.addEnum("SwitchMode", SwitchMode10.INVENTORY);
   public final Setting<SwingMode6> swingSetting = this.addEnum("Swing", SwingMode6.PACKET);
   public final Setting<Boolean> rotateSetting = this.addBoolean("Rotate", false);
   public final Setting<RotateMode11> rotateModeSetting = this.addEnum("RotateMode", RotateMode11.SMOOTH);
   public final Setting<Boolean> yawStepSetting = this.addBoolean("YawStep", false);
   public final Setting<Boolean> fallFlyingSetting = this.addBoolean("FallFlying", true);
   public final Setting<Double> stepsSetting = this.addNumber("Steps", 0.3, 0.1, 1.0, 0.01);
   public final Setting<Boolean> onlyLookingSetting = this.addBoolean("OnlyLooking", true);
   public final Setting<Double> fovSetting = this.addNumber("Fov", 20.0, 0.0, 360.0, 0.1);
   public final Setting<Integer> prioritySetting = this.addNumber("Priority", 10, 0, 100);
   private final StopwatchTimer stopwatch = new StopwatchTimer();
   private final Set setValue = new LinkedHashSet();
   private BlockPos blockPos;
   private boolean flagValue;
   private int countValue;

   public AutoWebModule() {
      super("AutoWeb", "Places cobwebs in nearby enemy positions.", Category.COMBAT);
      autoWebModule = this;
      this.initSettings();
   }

   @Override
   public int getEventPriority(Class type) {
      return type != ClientTickEvent.class && type != ClientTickPostEvent.class ? 0 : 600;
   }

   private void initSettings() {
      Setting[] value = new Setting[]{
         this.placeDelaySetting,
         this.blocksPerSetting,
         this.predictTicksSetting,
         this.maxWebsSetting,
         this.placeRangeSetting,
         this.targetRangeSetting,
         this.detectMiningSetting,
         this.timingSetting,
         this.feetSetting,
         this.feetExtendSetting,
         this.faceSetting,
         this.downSetting,
         this.usingPauseSetting,
         this.switchModeSetting,
         this.swingSetting
      };

      for (Setting setting : value) {
         setting.setVisibility(this::generalPageVisibility);
      }

      this.rotateSetting.setVisibility(this::rotateVisibility);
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
   }

   @Override
   public void onEnable() {
      this.setValue.clear();
      this.blockPos = null;
      this.flagValue = false;
      this.countValue = 0;
      this.stopwatch.setElapsedMillis((Long)this.placeDelaySetting.getValue());
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }
   }

   @Override
   public void onDisable() {
      this.setValue.clear();
      this.blockPos = null;
      this.flagValue = false;
      this.countValue = 0;
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.revertOwned(this);
      }
   }

   @Override
   public String getDisplayInfo() {
      return this.blockPos == null ? null : "Working";
   }

   @Subscribe
   public void onClientTickWeb(ClientTickEvent event) {
      if (this.timingSetting.getValue() != EventTiming2.POST) {
         this.tickPlacement();
      }
   }

   @Subscribe
   public void onClientTickPost(ClientTickPostEvent event) {
      if (this.timingSetting.getValue() != EventTiming2.PRE) {
         this.tickPlacement();
      }
   }

   private void tickPlacement() {
      if (!isNotInGame() && mc.interactionManager != null) {
         if (this.blockPos != null) {
            if (this.isPendingPlacementValid(this.blockPos)) {
               return;
            }

            this.blockPos = null;
            this.flagValue = false;
            if (lalahack.LaLaHack.rotationManager != null) {
               lalahack.LaLaHack.rotationManager.cancel(this);
            }
         }

         if (this.stopwatch.hasElapsed((Long)this.placeDelaySetting.getValue())) {
            if (this.hasWebInHotbar()) {
               if (!(Boolean)this.usingPauseSetting.getValue() || !mc.player.isUsingItem()) {
                  this.setValue.clear();
                  this.countValue = 0;

                  try {
                     for (PlayerEntity player : this.getNearbyPlayers()) {
                        if (this.countValue >= (Integer)this.blocksPerSetting.getValue()) {
                           return;
                        }

                        Box box = this.getPredictedBox(player);
                        Box box2 = player.getBoundingBox();
                        List<BlockPos> list = this.collectBlockPositions(0.0, new Box[]{box, box2});
                        List<BlockPos> list2 = this.collectBlockPositions(1.1, new Box[]{box, box2});
                        int index = this.countPlaceablePositions(new Box[]{box, box2});
                        if ((Boolean)this.feetSetting.getValue()) {
                           boolean flag = false;

                           for (BlockPos pos : list) {
                              if (this.isExistingWeb(pos)) {
                                 flag = true;
                                 break;
                              }
                           }

                           if (!flag) {
                              for (BlockPos pos2 : list) {
                                 PlaceStatus placeStatus = this.tryPlaceWeb(pos2);
                                 if (placeStatus == PlaceStatus.PENDING) {
                                    return;
                                 }

                                 if (placeStatus == PlaceStatus.PLACED) {
                                    index++;
                                    break;
                                 }
                              }
                           }
                        }

                        if ((Boolean)this.downSetting.getValue()) {
                           Vec3d vec = box.getCenter();
                           PlaceStatus placeStatus2 = this.tryPlaceWeb(BlockPos.ofFloored(vec.x, box.minY - 0.8, vec.z));
                           if (placeStatus2 == PlaceStatus.PENDING) {
                              return;
                           }
                        }

                        if (index < (Integer)this.maxWebsSetting.getValue()) {
                           if ((Boolean)this.feetExtendSetting.getValue()) {
                              for (BlockPos pos3 : list) {
                                 PlaceStatus placeStatus3 = this.tryPlaceWeb(pos3);
                                 if (placeStatus3 == PlaceStatus.PENDING) {
                                    return;
                                 }

                                 if (placeStatus3 == PlaceStatus.PLACED) {
                                    if (++index >= (Integer)this.maxWebsSetting.getValue()) {
                                       break;
                                    }
                                 }
                              }
                           }

                           if (index < (Integer)this.maxWebsSetting.getValue() && (Boolean)this.faceSetting.getValue()) {
                              for (BlockPos pos4 : list2) {
                                 PlaceStatus placeStatus4 = this.tryPlaceWeb(pos4);
                                 if (placeStatus4 == PlaceStatus.PENDING) {
                                    return;
                                 }

                                 if (placeStatus4 == PlaceStatus.PLACED) {
                                    if (++index >= (Integer)this.maxWebsSetting.getValue()) {
                                       break;
                                    }
                                 }
                              }
                           }
                        }
                     }
                  } finally {
                     ;
                  }
               }
            }
         }
      }
   }

   private PlaceStatus tryPlaceWeb(BlockPos pos) {
      if (pos == null || !this.setValue.add(pos.toImmutable()) || this.countValue >= (Integer)this.blocksPerSetting.getValue()) {
         return PlaceStatus.SKIPPED;
      } else if ((Boolean)this.detectMiningSetting.getValue() && this.isSpeedMineTarget(pos)) {
         return PlaceStatus.SKIPPED;
      } else {
         boolean flag = false;
         if (!this.canReplace(pos, flag)) {
            return PlaceStatus.SKIPPED;
         } else {
            Direction dir = BlockUtil.findDirection(pos, (Double)this.placeRangeSetting.getValue());
            if (dir != null && pos.getY() < 320) {
               Vec3d vec = BlockUtil.getPlacementVec(pos, dir);
               if (this.isWithinFovWeb(vec)) {
                  return PlaceStatus.PENDING;
               } else {
                  RotateMode2_0308 rotateMode2_0308 = this.getRotationMode();
                  if (rotateMode2_0308 == RotateMode2_0308.NONE) {
                     return this.placeWebAt(pos, dir, flag) ? PlaceStatus.PLACED : PlaceStatus.SKIPPED;
                  } else if (rotateMode2_0308 == RotateMode2_0308.C06) {
                     boolean[] value = new boolean[]{false};
                     lalahack.LaLaHack.rotationManager.rotateOnTick(AimRotation.fromVec(vec), this.getRotationPriority(), () -> this.placeWebAndRecordResult(value, pos, dir, flag));
                     return value[0] ? PlaceStatus.PLACED : PlaceStatus.SKIPPED;
                  } else {
                     this.blockPos = pos.toImmutable();
                     this.flagValue = flag;
                     lalahack.LaLaHack.rotationManager
                        .rotate(
                           AimRotation.fromVec(vec), this.getRotationPriority(), () -> this.placeWebThenClearPending(pos, dir, flag), rotateMode2_0308.toRotateMode(), this, () -> this.isPlacementStillValid(pos)
                        );
                     return PlaceStatus.PENDING;
                  }
               }
            } else {
               return PlaceStatus.SKIPPED;
            }
         }
      }
   }

   private boolean placeWebAt(BlockPos pos, Direction dir, boolean flag) {
      if (this.isEnabled() && !isNotInGame() && this.canReplace(pos, flag)) {
         SwitchMode switchMode = this.resolveSwitchMode();
         if (lalahack.LaLaHack.itemSwitchManager == null) {
            return false;
         } else {
            SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(this::isWebStack, switchMode, this);
            if (!switchResult.isSuccess()) {
               return false;
            } else {
               boolean flag2;
               try {
                  if (this.isWebStack(mc.player.getMainHandStack())) {
                     flag2 = BlockUtil.tryPlaceBlockFacingCobweb(pos, Hand.MAIN_HAND, false, dir, flag);
                     if (flag2) {
                        this.swingHand(Hand.MAIN_HAND);
                        this.countValue++;
                        this.stopwatch.reset();
                     }

                     return flag2;
                  }

                  flag2 = false;
               } finally {
                  lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
               }

               return flag2;
            }
         }
      } else {
         return false;
      }
   }

   private boolean isWithinFovWeb(Vec3d vec) {
      if (this.shouldSmoothRotate() && lalahack.LaLaHack.rotationManager != null) {
         AimRotation aimRotation = AimRotation.fromVec(vec);
         if (lalahack.LaLaHack.rotationManager.isRotationWithinThreshold(aimRotation, ((Double)this.fovSetting.getValue()).floatValue())) {
            return false;
         } else {
            float value = ((Double)this.stepsSetting.getValue()).floatValue();
            float value2 = lalahack.LaLaHack.rotationManager.getRotationSpeed();
            float value3 = lalahack.LaLaHack.rotationManager.getRotationStep();
            AimRotation aimRotation2 = new AimRotation(value2 + MathHelper.wrapDegrees(aimRotation.getAmount() - value2) * value, value3 + (aimRotation.getAmount2() - value3) * value);
            lalahack.LaLaHack.rotationManager.rotate(aimRotation2, this.getRotationPriority(), AutoWebModule::emptyRotationAction, RotateMode.SMOOTH, this, this::isEnabled);
            return (Boolean)this.onlyLookingSetting.getValue();
         }
      } else {
         return false;
      }
   }

   private boolean isPendingPlacementValid(BlockPos pos) {
      boolean flag = this.isEnabled()
         && pos != null
         && pos.equals(this.blockPos)
         && this.canReplace(pos, this.flagValue)
         && BlockUtil.findDirection(pos, (Double)this.placeRangeSetting.getValue()) != null;
      if (!flag && pos != null && pos.equals(this.blockPos)) {
         this.blockPos = null;
         this.flagValue = false;
      }

      return flag;
   }

   private boolean canReplace(BlockPos pos, boolean flag) {
      if (mc.world != null && pos != null) {
         BlockState state = mc.world.getBlockState(pos);
         return state.isReplaceable() || flag && state.isOf(Blocks.COBWEB);
      } else {
         return false;
      }
   }

   private boolean hasWebInHotbar() {
      if (this.isWebStack(mc.player.getMainHandStack())) {
         return true;
      } else {
         SwitchMode switchMode = this.resolveSwitchMode();
         if (switchMode == SwitchMode.NONE) {
            return false;
         } else {
            int index = switchMode == SwitchMode.INVENTORY ? 36 : 9;

            for (int i = 0; i < index; i++) {
               if (this.isWebStack(mc.player.getInventory().getStack(i))) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   private boolean isWebStack(ItemStack stack) {
      return stack != null && stack.isOf(Items.COBWEB);
   }

   private boolean isSpeedMineTarget(BlockPos pos) {
      return pos.equals(SpeedMineModule.getTargetBlockPos()) || pos.equals(SpeedMineModule.blockPos);
   }

   private List<PlayerEntity> getNearbyPlayers() {
      if (isNotInGame()) {
         return List.of();
      } else {
         double value = (Double)this.targetRangeSetting.getValue();
         double value2 = value * value;
         ArrayList<PlayerEntity> list = new ArrayList<>();

         for (PlayerEntity player : mc.world
            .getEntitiesByClass(PlayerEntity.class, mc.player.getBoundingBox().expand(value), Entity::isAlive)) {
            if (player != mc.player
               && player.isAlive()
               && (lalahack.LaLaHack.friendManager == null || !lalahack.LaLaHack.friendManager.isFriend(player))
               && mc.player.squaredDistanceTo(player) <= value2) {
               list.add(player);
            }
         }

         return list;
      }
   }

   private Box getPredictedBox(PlayerEntity player) {
      int index = (Integer)this.predictTicksSetting.getValue();
      return index <= 0 ? player.getBoundingBox() : HitboxPredictionUtil.predictHitbox(mc.world, player, index, new MotionPrediction(false, 1.0, 1.0, 1.0));
   }

   private List<BlockPos> collectBlockPositions(double set, Box[] set2) {
      LinkedHashSet<BlockPos> set3 = new LinkedHashSet<>();
      double value = 0.001;
      boolean flag = false;

      for (Box box : set2) {
         double value2 = box.minY + set;
         if (!(set > 0.0) || !(value2 >= box.maxY)) {
            int index = MathHelper.floor(value2 + 0.001);
            int index2 = MathHelper.floor(box.minX + 0.001);
            int index3 = MathHelper.floor(box.maxX - 0.001);
            int index4 = MathHelper.floor(box.minZ + 0.001);
            int index5 = MathHelper.floor(box.maxZ - 0.001);
            Vec3d vec = box.getCenter();
            ArrayList<BlockPos> list = new ArrayList<>();

            for (int i = index2; i <= index3; i++) {
               for (int j = index4; j <= index5; j++) {
                  list.add(new BlockPos(i, index, j));
               }
            }

            list.sort(Comparator.comparingDouble(pos -> horizontalDistanceTo(vec, pos)));
            set3.addAll(list);
         }
      }

      return new ArrayList<>(set3);
   }

   private boolean isExistingWeb(BlockPos pos) {
      return mc.world.getBlockState(pos).isOf(Blocks.COBWEB) && !this.isSpeedMineTarget(pos);
   }

   private int countPlaceablePositions(Box[] set) {
      LinkedHashSet set2 = new LinkedHashSet();
      int count = 0;
      double[] values = new double[]{0.0, 1.1};

      for (double value : values) {
         for (BlockPos pos : this.collectBlockPositions(value, set)) {
            if (set2.add(pos) && this.isExistingWeb(pos)) {
               count++;
            }
         }
      }

      return count;
   }

   private boolean shouldSmoothRotate() {
      return (Boolean)this.rotateSetting.getValue()
         && (Boolean)this.yawStepSetting.getValue()
         && ((Boolean)this.fallFlyingSetting.getValue() || !mc.player.isGliding());
   }

   private int getRotationPriority() {
      return 600 + (Integer)this.prioritySetting.getValue();
   }

   private RotateMode2_0308 getRotationMode() {
      if (!this.rotateSetting.getValue() || lalahack.LaLaHack.rotationManager == null || this.shouldSmoothRotate()) return RotateMode2_0308.NONE;
      return switch (this.resolveRotateMode()) {
         case SMOOTH -> RotateMode2_0308.SMOOTH; case ONTICK -> RotateMode2_0308.ONTICK;
         case C06 -> RotateMode2_0308.C06; default -> RotateMode2_0308.NONE;
      };
   }

   private RotateMode11 resolveRotateMode() {
      RotateMode11 rotateMode11 = (RotateMode11)this.rotateModeSetting.getValue();
      if (rotateMode11 != RotateMode11.DEFAULT) {
         return rotateMode11;
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         if (antiCheatModule == null) {
            return RotateMode11.NONE;
         } else {
            return switch (RotateModeSwitchMap32.intArray[((RotateMode)antiCheatModule.rotateModeSetting.getValue()).ordinal()]) {
               case 1 -> RotateMode11.NONE;
               case 2 -> RotateMode11.SMOOTH;
               case 3 -> RotateMode11.ONTICK;
               case 4 -> RotateMode11.C06;
               default -> throw new MatchException(null, null);
            };
         }
      }
   }

   private SwitchMode resolveSwitchMode() {
      SwitchMode10 switchMode10 = (SwitchMode10)this.switchModeSetting.getValue();
      if (switchMode10 != SwitchMode10.DEFAULT) {
         return switchMode10.toSwitchMode();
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

   private static double horizontalDistanceTo(Vec3d vec, BlockPos pos) {
      double value = (double)pos.getX() + 0.5 - vec.x;
      double value2 = (double)pos.getZ() + 0.5 - vec.z;
      return value * value + value2 * value2;
   }

   private static void emptyRotationAction() {
   }

   private boolean isPlacementStillValid(BlockPos pos) {
      return this.isPendingPlacementValid(pos);
   }

   private void placeWebThenClearPending(BlockPos pos, Direction dir, boolean flag) {

      try {
         this.placeWebAt(pos, dir, flag);
      } finally {
         if (pos.equals(this.blockPos)) {
            this.blockPos = null;
            this.flagValue = false;
         }
      }
   }

   private void placeWebAndRecordResult(boolean[] value, BlockPos pos, Direction dir, boolean flag) {
      value[0] = this.placeWebAt(pos, dir, flag);
   }

   private boolean priorityVisibility(Integer integer) {
      return this.pageSetting.getValue() == ModuleOption5.ROTATE && (Boolean)this.rotateSetting.getValue() && (Boolean)this.yawStepSetting.getValue();
   }

   private boolean fovVisibility(Double value) {
      return this.pageSetting.getValue() == ModuleOption5.ROTATE
         && (Boolean)this.rotateSetting.getValue()
         && (Boolean)this.yawStepSetting.getValue()
         && (Boolean)this.onlyLookingSetting.getValue();
   }

   private boolean onlyLookingVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption5.ROTATE && (Boolean)this.rotateSetting.getValue() && (Boolean)this.yawStepSetting.getValue();
   }

   private boolean stepsVisibility(Double value) {
      return this.pageSetting.getValue() == ModuleOption5.ROTATE && (Boolean)this.rotateSetting.getValue() && (Boolean)this.yawStepSetting.getValue();
   }

   private boolean fallFlyingVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption5.ROTATE && (Boolean)this.rotateSetting.getValue() && (Boolean)this.yawStepSetting.getValue();
   }

   private boolean yawStepVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption5.ROTATE && (Boolean)this.rotateSetting.getValue();
   }

   private boolean rotateModeVisibility(RotateMode11 rotateMode11) {
      return this.pageSetting.getValue() == ModuleOption5.ROTATE && (Boolean)this.rotateSetting.getValue();
   }

   private boolean rotateVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption5.ROTATE;
   }

   private boolean generalPageVisibility(Object object) {
      return this.pageSetting.getValue() == ModuleOption5.GENERAL;
   }
}
