package lalahack.mod.modules.player;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.text.DecimalFormat;
import java.util.function.Predicate;
import mixin.render.AccessorClientLevel;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.PendingUpdateManager;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.lifecycle.ClientTickPostEvent;
import lalahack.api.events.render.Render3DEvent;
import lalahack.api.events.world.PacketSendEvent;
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.mod.modules.combat.AutoCevModule;
import lalahack.mod.modules.combat.BlockOuterModule;
import lalahack.mod.modules.combat.MaceGodModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.rotation.rotation_mode.RotateMode10;
import lalahack.mod.settings.enums.combat.rotation.switching.general.SwitchMode2;
import lalahack.mod.settings.enums.combat.rotation.switching.rotation.RotateModeSwitchMap2;
import lalahack.mod.settings.enums.general.EasingFunction;
import lalahack.mod.settings.enums.lifecycle.EventTiming3;
import lalahack.mod.settings.enums.lifecycle.Side;
import lalahack.mod.settings.enums.lifecycle.TimerPhase;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.mod.settings.enums.ui.Keybind;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.domain.world.BlockUtil;
import lalahack.util.entity.inventory.EnchantmentUtil;
import lalahack.util.network.OnGroundPacketAccessor;
import lalahack.util.render.effects.HaloAnimation;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.ModuleOption;
import lalahack.util.types.settings.Setting;
public class SpeedMineModule extends Module {
   public static SpeedMineModule INSTANCE;
   public static BlockPos blockPos;
   public static double ratio;
   public static boolean flagValue;
   public static boolean blockBreakable;
   public static volatile BlockPos noCollidePos;
   public final Setting<ModuleOption> pageSetting = this.addEnum("Page", ModuleOption.PLACE);
   public final Setting<Boolean> deferBreakActions = this.addBoolean("1.21", false);
   public final Setting<Boolean> noCollideSetting = this.addBoolean("NoCollide", false);
   public final Setting<Double> range;
   public final Setting<Double> stopDelay;
   public final Setting<Double> startDelay;
   public final Setting<Double> damage;
   public final Setting<Integer> maxBreak;
   public final Setting<EventTiming3> timing;
   public final Setting<Boolean> grimDisabler;
   public final Setting<Boolean> instant;
   public final Setting<Boolean> wait;
   public final Setting<Boolean> mineAir;
   public final Setting<Boolean> doubleBreak;
   public final Setting<Boolean> doubleMineSwitcher;
   public final Setting<Double> keepTime;
   public final Setting<SwitchMode2> switchMode;
   public final Setting<Double> doubleDelay;
   public final Setting<Double> start;
   public final Setting<Double> timeOut;
   public final Setting<Boolean> setAir;
   public final Setting<Boolean> swing;
   public final Setting<Boolean> endSwing;
   public final Setting<Side> swingSide;
   public final Setting<Boolean> unbreakableCancel;
   public final Setting<Boolean> switchReset;
   public final Setting<Boolean> preferWeb;
   public final Setting<Boolean> preferHead;
   public final Setting<Boolean> farCancel;
   public final Setting<Boolean> onlyGround;
   public final Setting<Boolean> webBypass;
   public final Setting<Boolean> noWeb;
   public final Setting<Boolean> checkWeb;
   public final Setting<Boolean> checkGround;
   public final Setting<Boolean> smart;
   public final Setting<Boolean> usingPause;
   public final Setting<Boolean> macePause;
   public final Setting<Boolean> allowOffhand;
   public final Setting<Boolean> bypassGround;
   public final Setting<Double> bypassTime;
   public final Setting<Keybind> pause;
   public final Setting<Boolean> startRotate;
   public final Setting<Boolean> endRotate;
   public final Setting<Boolean> doubleEndRotate;
   public final Setting<Boolean> doubleStartRotate;
   public final Setting<Double> sync;
   public final Setting<Boolean> yawStep;
   public final Setting<Boolean> fallFlying;
   public final Setting<Double> steps;
   public final Setting<Boolean> onlyLooking;
   public final Setting<Double> fov;
   public final Setting<Double> priority;
   public final Setting<RotateMode10> rotateMode;
   public final Setting<Boolean> crystal;
   public final Setting<Boolean> onlyCev;
   public final Setting<Boolean> waitPlace;
   public final Setting<Boolean> spamPlace;
   public final Setting<Boolean> afterBreak;
   public final Setting<Boolean> detectProgress;
   public final Setting<Double> progress;
   public final Setting<Keybind> obsidian;
   public final Setting<Keybind> enderChest;
   public final Setting<Boolean> placeRotate;
   public final Setting<Double> placeDelay;
   public final Setting<Boolean> checkDouble;
   public final Setting<HaloAnimation> animation;
   public final Setting<EasingFunction> ease;
   public final Setting<EasingFunction> fadeEase;
   public final Setting<Double> expandLine;
   public final Setting<Color> startFill;
   public final Setting<Color> startOutline;
   public final Setting<Color> endFill;
   public final Setting<Color> endOutline;
   public final Setting<Color> doubleStartFill;
   public final Setting<Color> doubleStartOutline;
   public final Setting<Color> doubleEndFill;
   public final Setting<Color> doubleEndOutline;
   public final Setting<Boolean> text;
   public final Setting<Double> textScale;
   public final Setting<Boolean> box;
   public final Setting<Boolean> outlineSetting;
   private final StopwatchTimer stopwatch;
   private final StopwatchTimer secondaryStopwatch;
   private final StopwatchTimer stopDelayStopwatch;
   private final StopwatchTimer startDelayStopwatch;
   private final StopwatchTimer placeDelayStopwatch;
   private final DecimalFormat decimalFormat;
   private BlockPos targetPos;
   private Direction direction;
   private Direction secondDirection;
   private boolean mainStarted;
   private boolean secondaryStartSent;
   private boolean secondaryPairSent;
   private boolean secondaryStopped;
   public boolean secondaryBreakActive;
   private boolean secondBreakQueued;
   private boolean secondaryStopQueued;
   private boolean supportPlaced;
   private boolean bypassActive;
   private boolean grimDisabling;
   private int countValue;
   private double mainBreakTime;
   private double secondaryBreakTime;
   private long timeValue;
   private long mainBreakSeq;
   private long secondaryBreakSeq;
   private Runnable runnable;
   private Runnable deferredSecondaryAction;
   private int previousSlot;
   private long toolRestoreDeadline;

   public SpeedMineModule() {
      super("SpeedMine", "ForeverHack packet mining and DoubleBreak.", Category.PLAYER);
      this.range = this.addNumber("Range", 6.0, 3.0, 10.0, 0.1);
      this.stopDelay = this.addNumber("StopDelay", 0.0, 0.0, 500.0, 1.0);
      this.startDelay = this.addNumber("StartDelay", 0.0, 0.0, 500.0, 1.0);
      this.damage = this.addNumber("Damage", 0.64, 0.0, 2.0, 0.01);
      this.maxBreak = this.addNumber("MaxBreak", 20, 0, 20);
      this.timing = this.addEnum("Timing", EventTiming3.ALL);
      this.grimDisabler = this.addBoolean("GrimDisabler", false);
      this.instant = this.addBoolean("Instant", true);
      this.wait = this.addBoolean("Wait", true);
      this.mineAir = this.addBoolean("MineAir", true);
      this.doubleBreak = this.addBoolean("DoubleBreak", true);
      this.doubleMineSwitcher = this.addBoolean("DoubleMineSwitcher", true);
      this.keepTime = this.addNumber("KeepTime", 600.0, 0.0, 2000.0, 1.0);
      this.switchMode = this.addEnum("SwitchMode", SwitchMode2.INVENTORY);
      this.doubleDelay = this.addNumber("DoubleDelay", 50.0, 0.0, 500.0, 1.0);
      this.start = this.addNumber("Start", 0.9, 0.0, 2.0, 0.01);
      this.timeOut = this.addNumber("TimeOut", 1.52, 0.0, 2.0, 0.01);
      this.setAir = this.addBoolean("SetAir", false);
      this.swing = this.addBoolean("Swing", false);
      this.endSwing = this.addBoolean("EndSwing", false);
      this.swingSide = this.addEnum("SwingSide", Side.SERVER);
      this.unbreakableCancel = this.addBoolean("UnbreakableCancel", false);
      this.switchReset = this.addBoolean("SwitchReset", false);
      this.preferWeb = this.addBoolean("PreferWeb", false);
      this.preferHead = this.addBoolean("PreferHead", true);
      this.farCancel = this.addBoolean("FarCancel", true);
      this.onlyGround = this.addBoolean("OnlyGround", false);
      this.webBypass = this.addBoolean("WebBypass", false);
      this.noWeb = this.addBoolean("NoWeb", false);
      this.checkWeb = this.addBoolean("CheckWeb", false);
      this.checkGround = this.addBoolean("CheckGround", false);
      this.smart = this.addBoolean("Smart", true);
      this.usingPause = this.addBoolean("UsingPause", true);
      this.macePause = this.addBoolean("MacePause", true);
      this.allowOffhand = this.addBoolean("AllowOffhand", true);
      this.bypassGround = this.addBoolean("BypassGround", true);
      this.bypassTime = this.addNumber("BypassTime", 800.0, 0.0, 2000.0, 1.0);
      this.pause = this.addKeybind("Pause", Keybind.createKeybind());
      this.startRotate = this.addBoolean("StartRotate", true);
      this.endRotate = this.addBoolean("EndRotate", true);
      this.doubleEndRotate = this.addBoolean("DoubleEndRotate", true);
      this.doubleStartRotate = this.addBoolean("DoubleStartRotate", false);
      this.sync = this.addNumber("Sync", 300.0, 0.0, 1000.0, 1.0);
      this.yawStep = this.addBoolean("YawStep", true);
      this.fallFlying = this.addBoolean("FallFlying", true);
      this.steps = this.addNumber("Steps", 1.0, 0.0, 1.0, 0.01);
      this.onlyLooking = this.addBoolean("OnlyLooking", false);
      this.fov = this.addNumber("Fov", 360.0, 0.0, 360.0, 0.1);
      this.priority = this.addNumber("Priority", 100.0, 0.0, 1000000.0, 1.0);
      this.rotateMode = this.addEnum("RotateMode", RotateMode10.NONE);
      this.crystal = this.addBoolean("Crystal", true);
      this.onlyCev = this.addBoolean("OnlyCev", false);
      this.waitPlace = this.addBoolean("WaitPlace", true);
      this.spamPlace = this.addBoolean("SpamPlace", false);
      this.afterBreak = this.addBoolean("AfterBreak", true);
      this.detectProgress = this.addBoolean("DetectProgress", true);
      this.progress = this.addNumber("Progress", 0.9, 0.0, 1.0, 0.01);
      this.obsidian = this.addKeybind("Obsidian", Keybind.createKeybind());
      this.enderChest = this.addKeybind("EnderChest", Keybind.createKeybind());
      this.placeRotate = this.addBoolean("PlaceRotate", true);
      this.placeDelay = this.addNumber("PlaceDelay", 100.0, 0.0, 1000.0, 1.0);
      this.checkDouble = this.addBoolean("CheckDouble", true);
      this.animation = this.addEnum("Animation", HaloAnimation.UP);
      this.ease = this.addEnum("Ease", EasingFunction.CUBIC_OUT);
      this.fadeEase = this.addEnum("FadeEase", EasingFunction.CUBIC_IN_OUT);
      this.expandLine = this.addNumber("ExpandLine", 0.0, 0.0, 1.0, 0.01);
      this.startFill = this.addColor("StartFill", 98, 207, 216, 21);
      this.startOutline = this.addColor("StartOutline", 105, 216, 216, 255);
      this.endFill = this.addColor("EndFill", 98, 207, 216, 21);
      this.endOutline = this.addColor("EndOutline", 105, 216, 216, 255);
      this.doubleStartFill = this.addColor("DoubleStartFill", 98, 207, 216, 21);
      this.doubleStartOutline = this.addColor("DoubleStartOutline", 105, 216, 216, 255);
      this.doubleEndFill = this.addColor("DoubleEndFill", 98, 207, 216, 21);
      this.doubleEndOutline = this.addColor("DoubleEndOutline", 105, 216, 216, 255);
      this.text = this.addBoolean("Text", true);
      this.textScale = this.addNumber("TextScale", 1.0, 0.1, 5.0, 0.1);
      this.box = this.addBoolean("Box", true);
      this.outlineSetting = this.addBoolean("Outline", true);
      this.stopwatch = new StopwatchTimer();
      this.secondaryStopwatch = new StopwatchTimer();
      this.stopDelayStopwatch = new StopwatchTimer();
      this.startDelayStopwatch = new StopwatchTimer();
      this.placeDelayStopwatch = new StopwatchTimer();
      this.decimalFormat = new DecimalFormat("0.0");
      this.secondaryBreakActive = false;
      this.mainBreakTime = 1.7976931348623157E308;
      this.secondaryBreakTime = 1.7976931348623157E308;
      this.previousSlot = -1;
      this.toolRestoreDeadline = -1L;
      INSTANCE = this;
      this.configureVisibility();
      this.bindSettingParents();
   }

   @Override
   public int getEventPriority(Class type) {
      if (type != ClientTickEvent.class && type != ClientTickPostEvent.class) {
         return type == PacketSendEvent.class ? -200 : 0;
      } else {
         return 900;
      }
   }

   private void configureVisibility() {
      this.deferBreakActions.setVisibility(this::deferBreakActionsVisibility);
      this.noCollideSetting.setVisibility(this::noCollideVisibility);
      this.range.setVisibility(this::rangeVisibility);
      this.stopDelay.setVisibility(this::stopDelayVisibility);
      this.startDelay.setVisibility(this::startDelayVisibility);
      this.damage.setVisibility(this::damageVisibility);
      this.maxBreak.setVisibility(this::maxBreakVisibility);
      this.timing.setVisibility(this::timingVisibility);
      this.grimDisabler.setVisibility(this::grimDisablerVisibility);
      this.instant.setVisibility(this::instantVisibility);
      this.wait.setVisibility(this::waitVisibility);
      this.mineAir.setVisibility(this::mineAirVisibility);
      this.doubleBreak.setVisibility(this::doubleBreakVisibility);
      this.doubleMineSwitcher.setVisibility(this::doubleMineSwitcherVisibility);
      this.keepTime.setVisibility(this::keepTimeVisibility);
      this.switchMode.setVisibility(this::switchModeVisibility);
      this.doubleDelay.setVisibility(this::doubleDelayVisibility);
      this.start.setVisibility(this::startVisibility);
      this.timeOut.setVisibility(this::timeOutVisibility);
      this.setAir.setVisibility(this::setAirVisibility);
      this.swing.setVisibility(this::swingVisibility);
      this.endSwing.setVisibility(this::endSwingVisibility);
      this.swingSide.setVisibility(this::swingSideVisibility);
      this.unbreakableCancel.setVisibility(this::unbreakableCancelVisibility);
      this.switchReset.setVisibility(this::switchResetVisibility);
      this.preferWeb.setVisibility(this::preferWebVisibility);
      this.preferHead.setVisibility(this::preferHeadVisibility);
      this.farCancel.setVisibility(this::farCancelVisibility);
      this.onlyGround.setVisibility(this::onlyGroundVisibility);
      this.webBypass.setVisibility(this::webBypassVisibility);
      this.noWeb.setVisibility(this::noWebVisibility);
      this.checkWeb.setVisibility(this::checkWebVisibility);
      this.checkGround.setVisibility(this::checkGroundVisibility);
      this.smart.setVisibility(this::smartVisibility);
      this.usingPause.setVisibility(this::usingPauseVisibility);
      this.allowOffhand.setVisibility(this::allowOffhandVisibility);
      this.bypassGround.setVisibility(this::bypassGroundVisibility);
      this.bypassTime.setVisibility(this::bypassTimeVisibility);
      this.pause.setVisibility(this::pauseVisibility);
      this.startRotate.setVisibility(this::startRotateVisibility);
      this.endRotate.setVisibility(this::endRotateVisibility);
      this.doubleEndRotate.setVisibility(this::doubleEndRotateVisibility);
      this.doubleStartRotate.setVisibility(this::doubleStartRotateVisibility);
      this.sync.setVisibility(this::syncVisibility);
      this.yawStep.setVisibility(this::yawStepVisibility);
      this.fallFlying.setVisibility(this::fallFlyingVisibility);
      this.steps.setVisibility(this::stepsVisibility);
      this.onlyLooking.setVisibility(this::onlyLookingVisibility);
      this.fov.setVisibility(this::fovVisibility);
      this.priority.setVisibility(this::priorityVisibility);
      this.rotateMode.setVisibility(this::rotateModeVisibility);
      this.crystal.setVisibility(this::crystalVisibility);
      this.onlyCev.setVisibility(this::onlyCevVisibility);
      this.waitPlace.setVisibility(this::waitPlaceVisibility);
      this.spamPlace.setVisibility(this::spamPlaceVisibility);
      this.afterBreak.setVisibility(this::afterBreakVisibility);
      this.detectProgress.setVisibility(this::detectProgressVisibility);
      this.progress.setVisibility(this::progressVisibility);
      this.obsidian.setVisibility(this::obsidianVisibility);
      this.enderChest.setVisibility(this::enderChestVisibility);
      this.placeRotate.setVisibility(this::placeRotateVisibility);
      this.placeDelay.setVisibility(this::placeDelayVisibility);
      this.checkDouble.setVisibility(this::checkDoubleVisibility);
      this.animation.setVisibility(this::animationVisibility);
      this.ease.setVisibility(this::easeVisibility);
      this.fadeEase.setVisibility(this::fadeEaseVisibility);
      this.expandLine.setVisibility(this::expandLineVisibility);
      this.startFill.setVisibility(this::startFillVisibility);
      this.startOutline.setVisibility(this::startOutlineVisibility);
      this.endFill.setVisibility(this::endFillVisibility);
      this.endOutline.setVisibility(this::endOutlineVisibility);
      this.doubleStartFill.setVisibility(this::doubleStartFillVisibility);
      this.doubleStartOutline.setVisibility(this::doubleStartOutlineVisibility);
      this.doubleEndFill.setVisibility(this::doubleEndFillVisibility);
      this.doubleEndOutline.setVisibility(this::doubleEndOutlineVisibility);
      this.text.setVisibility(this::textVisibility);
      this.textScale.setVisibility(this::textScaleVisibility);
      this.box.setVisibility(this::boxVisibility);
      this.outlineSetting.setVisibility(this::outlineSettingVisibility);
   }

   private void bindSettingParents() {
      this.doubleMineSwitcher.setParent(this.doubleBreak);
      this.keepTime.setParent(this.doubleMineSwitcher);
      this.doubleDelay.setParent(this.doubleBreak);
      this.start.setParent(this.doubleBreak);
      this.timeOut.setParent(this.doubleBreak);
      this.doubleEndRotate.setParent(this.doubleBreak);
      this.doubleStartRotate.setParent(this.doubleBreak);
      this.allowOffhand.setParent(this.usingPause);
      this.bypassTime.setParent(this.bypassGround);
      this.fallFlying.setParent(this.yawStep);
      this.steps.setParent(this.yawStep);
      this.onlyLooking.setParent(this.yawStep);
      this.fov.setParent(this.onlyLooking);
      this.onlyCev.setParent(this.crystal);
      this.waitPlace.setParent(this.crystal);
      this.spamPlace.setParent(this.crystal);
      this.afterBreak.setParent(this.crystal);
      this.detectProgress.setParent(this.crystal);
      this.progress.setParent(this.detectProgress);
      this.textScale.setParent(this.text);
   }

   private boolean isPageSelected(ModuleOption moduleOption) {
      return this.pageSetting.getValue() == moduleOption;
   }

   @Override
   public void onEnable() {
      this.clearTargets();
   }

   @Override
   public void onDisable() {
      this.sendStopPacket();
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.processQueue();
      }

      this.clearTargets();
   }

   private void clearTargets() {
      this.sendStopPacket();
      this.targetPos = null;
      noCollidePos = null;
      this.direction = null;
      blockPos = null;
      this.secondDirection = null;
      this.mainStarted = false;
      this.secondaryStartSent = false;
      this.secondaryPairSent = false;
      this.secondaryStopped = false;
      this.secondaryBreakActive = false;
      this.secondBreakQueued = false;
      this.secondaryStopQueued = false;
      this.runnable = null;
      this.deferredSecondaryAction = null;
      this.supportPlaced = false;
      this.bypassActive = false;
      flagValue = false;
      blockBreakable = false;
      ratio = 0.0;
      this.countValue = 0;
      this.mainBreakTime = 1.7976931348623157E308;
      this.secondaryBreakTime = 1.7976931348623157E308;
      this.mainBreakSeq++;
      this.secondaryBreakSeq++;
   }

   public static BlockPos getTargetBlockPos() {
      return INSTANCE != null && INSTANCE.isEnabled() ? INSTANCE.targetPos : null;
   }

   public BlockPos getBlockPos3() {
      return this.targetPos;
   }

   public BlockPos getBlockPos() {
      return blockPos;
   }

   public void tickRetarget() {
      if (this.targetPos != null && !this.isBreakableAt(this.targetPos)) {
         this.startSecondBreak();
      }
   }

   public static boolean isTargetPos(BlockPos pos) {
      if (INSTANCE != null && INSTANCE.isEnabled() && pos != null) {
         if (pos.equals(INSTANCE.targetPos)) {
            if (flagValue) {
               return true;
            }

            if (blockBreakable) {
               return true;
            }

            if (ratio >= 1.0) {
               return true;
            }

            if (INSTANCE.mainBreakTime != 1.7976931348623157E308 && INSTANCE.stopwatch.hasElapsed((long)INSTANCE.mainBreakTime)) {
               return true;
            }
         }

         if ((Boolean)INSTANCE.doubleBreak.getValue() && pos.equals(blockPos)) {
            if (INSTANCE.secondaryStopped) {
               return true;
            }

            if (INSTANCE.secondaryBreakTime != 1.7976931348623157E308 && INSTANCE.secondaryStopwatch.hasElapsed((long)INSTANCE.secondaryBreakTime)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean isDoubleTargetPos(BlockPos pos) {
      return INSTANCE != null && INSTANCE.isEnabled() && pos != null
         ? pos.equals(INSTANCE.targetPos) || (Boolean)INSTANCE.doubleBreak.getValue() && pos.equals(blockPos)
         : false;
   }

   public static void startBreak(BlockPos pos) {
      if (INSTANCE != null) {
         INSTANCE.resetTarget(pos);
      }
   }

   private void resetTarget(BlockPos pos) {
      blockPos = pos == null ? null : pos.toImmutable();
      this.secondDirection = null;
      this.secondaryStartSent = false;
      this.secondaryPairSent = false;
      this.secondaryStopped = false;
      this.secondaryStopQueued = false;
      this.deferredSecondaryAction = null;
      this.secondaryStopwatch.reset();
      this.secondaryBreakSeq++;
   }

   public static boolean tryMine(BlockPos pos, Direction dir) {
      SpeedMineModule speedMineModule = INSTANCE;
      if (speedMineModule == null || !speedMineModule.isEnabled() || isNotInGame() || mc.player.isCreative()) {
         return false;
      } else if (speedMineModule.isUsingPaused()) {
         return false;
      } else {
         boolean flag = speedMineModule.canStartMine(pos, dir, true, true);
         if (flag) {
            speedMineModule.secondaryBreakActive = true;
         }

         return flag;
      }
   }

   public void damageBlock(BlockPos pos) {
      if (!isNotInGame() && pos != null && this.isEnabled()) {
         if (mc.player.isCreative()) {
            mc.interactionManager.attackBlock(pos, this.findBestDirection(pos));
         } else if (!this.secondaryBreakActive || !this.isDoubleBreakActive()) {
            if (!pos.equals(this.targetPos)) {
               this.canStartMine(pos, null, false, true);
            }
         }
      }
   }

   private boolean canStartMine(BlockPos pos, Direction dir, boolean flag, boolean flag2) {
      if (pos == null || pos.equals(this.targetPos) || this.isBreakableAt(pos) || isUnbreakable(pos) || !this.inBreakRange(pos)) {
         return false;
      } else if ((Boolean)this.noWeb.getValue() && this.isCobweb(pos)) {
         return false;
      } else if ((Boolean)this.preferWeb.getValue() && this.isCobweb(this.targetPos)) {
         return false;
      } else if ((Boolean)this.preferHead.getValue() && this.isInsideBlock(this.targetPos)) {
         return false;
      } else {
         Direction dir2 = dir == null ? this.resolveDirection(pos) : dir;
         if (dir2 == null) {
            return false;
         } else {
            this.targetPos = pos.toImmutable();
            this.direction = dir2;
            this.secondaryBreakActive = flag;
            this.mainStarted = false;
            this.secondBreakQueued = false;
            this.runnable = null;
            this.supportPlaced = false;
            this.countValue = 0;
            flagValue = false;
            blockBreakable = false;
            ratio = 0.0;
            noCollidePos = null;
            this.stopwatch.reset();
            this.startDelayStopwatch.reset();
            this.mainBreakSeq++;
            if (flag2 && this.startDelayStopwatch.hasElapsed(((Double)this.startDelay.getValue()).longValue())) {
               this.startMainBreak();
            }

            return true;
         }
      }
   }

   public boolean isDoubleBreakActive() {
      if (!this.secondaryBreakActive) {
         return false;
      } else if (this.targetPos != null && !this.isBreakableAt(this.targetPos) && !isUnbreakable(this.targetPos) && this.inBreakRange(this.targetPos)) {
         return true;
      } else {
         this.secondaryBreakActive = false;
         return false;
      }
   }

   private boolean isMacePaused() {
      return (Boolean)this.macePause.getValue() && MaceGodModule.INSTANCE != null && MaceGodModule.INSTANCE.isEnabled();
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (!isNotInGame() && !this.isMacePaused()) {
         this.sendPackets();
         this.runPending();
         if (this.timing.getValue() != EventTiming3.POST) {
            this.tickMain();
         }

         this.updateNoCollidePos();
      }
   }

   @Subscribe
   public void onClientTickPost(ClientTickPostEvent event) {
      if (!isNotInGame() && !this.isMacePaused()) {
         this.sendPackets();
         if (this.timing.getValue() != EventTiming3.PRE) {
            this.tickMain();
         }

         this.updateNoCollidePos();
      }
   }

   private void updateNoCollidePos() {
      noCollidePos = this.noCollideSetting.getValue() && ratio >= 1.0 && this.targetPos != null ? this.targetPos : null;
   }

   private void runPending() {
      if (this.runnable != null) {
         Runnable action = this.runnable;
         this.runnable = null;
         action.run();
      }

      if (this.deferredSecondaryAction != null) {
         Runnable action2 = this.deferredSecondaryAction;
         this.deferredSecondaryAction = null;
         action2.run();
      }
   }

   private void sendPackets() {
      if (this.previousSlot != -1 && System.currentTimeMillis() >= this.toolRestoreDeadline) {
         if (mc.player != null && mc.player.networkHandler != null) {
            mc.player.getInventory().setSelectedSlot(this.previousSlot);
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(this.previousSlot));
         }

         this.previousSlot = -1;
         this.toolRestoreDeadline = -1L;
      }
   }

   private void sendStopPacket() {
      if (this.previousSlot != -1 && mc.player != null && mc.player.networkHandler != null) {
         mc.player.getInventory().setSelectedSlot(this.previousSlot);
         mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(this.previousSlot));
      }

      this.previousSlot = -1;
      this.toolRestoreDeadline = -1L;
   }

   private void tickMain() {
      if (mc.player.isCreative()) {
         this.clearTargets();
      } else {
         if ((Boolean)this.noWeb.getValue() && this.isCobweb(this.targetPos)) {
            this.updateTarget();
         }

         if ((Boolean)this.noWeb.getValue() && this.isCobweb(blockPos)) {
            this.resetTarget(null);
         }

         this.clearDoubleTarget();
         if (this.targetPos == null) {
            this.countValue = 0;
            ratio = 0.0;
         } else if (isUnbreakable(this.targetPos)) {
            if ((Boolean)this.unbreakableCancel.getValue()) {
               this.updateTarget();
            }
         } else if (!this.inBreakRange(this.targetPos)) {
            if ((Boolean)this.farCancel.getValue()) {
               this.updateTarget();
            }
         } else if (!this.isUsingPaused() && !((Keybind)this.pause.getValue()).isPressed()) {
            boolean flag = this.isBreakableAt(this.targetPos);
            if (flag) {
               blockBreakable = true;
               this.countValue = 0;
               this.tickPlaceCheck();
               if (!(Boolean)this.wait.getValue() && !(Boolean)this.instant.getValue()) {
                  this.updateTarget();
               }
            } else {
               blockBreakable = false;
               int index = this.findToolSlot(this.targetPos);
               this.mainBreakTime = this.estimateBreakTime(this.targetPos, index, (Double)this.damage.getValue());
               ratio = this.mainBreakTime == 1.7976931348623157E308 ? 0.0 : Math.min(1.0, (double)this.stopwatch.toMillis() / this.mainBreakTime);
               if (!this.mainStarted) {
                  if ((Integer)this.maxBreak.getValue() <= 0 || this.countValue < (Integer)this.maxBreak.getValue()) {
                     if (this.startDelayStopwatch.hasElapsed(((Double)this.startDelay.getValue()).longValue())) {
                        this.startMainBreak();
                     }
                  }
               } else {
                  if (this.supportPlaced && (Boolean)this.waitPlace.getValue()) {
                     if (this.hasCrystalAbove(this.targetPos)) {
                        this.supportPlaced = false;
                     } else {
                        if (!this.placeDelayStopwatch.hasElapsed(((Double)this.placeDelay.getValue()).longValue())) {
                           return;
                        }

                        this.supportPlaced = false;
                     }
                  }

                  if ((Boolean)this.crystal.getValue()
                     && this.hasCrystalSupport(this.targetPos.up())
                     && this.placeDelayStopwatch.hasElapsed(((Double)this.placeDelay.getValue()).longValue())) {
                     boolean flag2 = !(Boolean)this.detectProgress.getValue() || ratio >= (Double)this.progress.getValue();
                     if (flag2 && this.tryPlaceSupport()) {
                        return;
                     }
                  }

                  if (!(Boolean)this.onlyGround.getValue() || mc.player.isOnGround()) {
                     if (AutoCevModule.INSTANCE == null || !AutoCevModule.INSTANCE.isEnabled() || !AutoCevModule.INSTANCE.isCurrentCeilingPos(this.targetPos)) {
                        if (BlockOuterModule.INSTANCE == null || !BlockOuterModule.INSTANCE.isMineTarget(this.targetPos)) {
                           if (this.stopDelayStopwatch.hasElapsed(((Double)this.stopDelay.getValue()).longValue())
                              && this.stopwatch.hasElapsed((long)this.mainBreakTime)
                              && !((double)(System.currentTimeMillis() - this.timeValue) < (Double)this.doubleDelay.getValue())) {
                              this.startSecondBreak();
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void tickPlaceCheck() {
      if (this.targetPos != null && this.placeDelayStopwatch.hasElapsed(((Double)this.placeDelay.getValue()).longValue())) {
         if (((Keybind)this.enderChest.getValue()).isPressed()) {
            this.tryPlaceBlock(Blocks.ENDER_CHEST);
         } else if (((Keybind)this.obsidian.getValue()).isPressed()) {
            this.tryPlaceBlock(Blocks.OBSIDIAN);
         }
      }
   }

   private void clearDoubleTarget() {
      if (!(Boolean)this.doubleBreak.getValue()) {
         if (blockPos != null) {
            this.resetTarget(null);
         }
      } else if (blockPos != null) {
         if (!this.isBreakableAt(blockPos) && !isUnbreakable(blockPos) && this.inBreakRange(blockPos)) {
            int index = this.findOffhandToolSlot(blockPos);
            this.secondaryBreakTime = this.estimateBreakTime(blockPos, index, 1.0);
            if (!SwitchEatModule.isFakeEating() && this.secondaryStopwatch.hasElapsed((long)(this.secondaryBreakTime * (Double)this.timeOut.getValue()))) {
               this.resetTarget(null);
            } else if (this.targetPos == null || this.mainStarted || this.secondBreakQueued) {
               if (!this.secondaryStartSent) {
                  BlockPos pos = blockPos;
                  Direction dir = this.getSecondDirection();
                  long time = this.secondaryBreakSeq;
                  if (dir == null) {
                     this.resetTarget(null);
                  } else {
                     this.startBreakWithRotation(pos, dir, (Boolean)this.doubleStartRotate.getValue(), TimerPhase.SECOND_START, time, () -> this.startSecondaryBlock(pos, time, dir));
                  }
               } else if (this.targetPos == null || this.mainStarted || this.secondBreakQueued) {
                  if (!blockPos.equals(this.targetPos) && !this.secondaryStopped && !this.secondaryStopQueued) {
                     if (!mc.player.isUsingItem() && !SwitchEatModule.isFakeEating()) {
                        if (this.secondaryStopwatch.hasElapsed((long)(this.secondaryBreakTime * (Double)this.start.getValue()))
                           && !((double)(System.currentTimeMillis() - this.timeValue) < (Double)this.doubleDelay.getValue())) {
                           BlockPos pos2 = blockPos;
                           Direction dir2 = this.getSecondDirection();
                           long time2 = this.secondaryBreakSeq;
                           if (dir2 == null) {
                              this.resetTarget(null);
                           } else {
                              this.secondaryStopQueued = true;
                              Runnable action = () -> this.stopSecondaryWithToolSwitch(pos2, time2, dir2);
                              this.startBreakWithRotation(pos2, dir2, (Boolean)this.doubleEndRotate.getValue(), TimerPhase.SECOND_STOP, time2, () -> this.deferSecondaryAction(action));
                           }
                        }
                     }
                  }
               }
            }
         } else {
            this.resetTarget(null);
         }
      }
   }

   private void startMainBreak() {
      BlockPos pos = this.targetPos;
      Direction dir = this.getTargetDirection();
      long time = this.mainBreakSeq;
      if (pos != null && dir != null && !this.mainStarted) {
         this.startBreakWithRotation(pos, dir, (Boolean)this.startRotate.getValue(), TimerPhase.MAIN_START, time, () -> this.startMainBlock(pos, time, dir));
      }
   }

   private void startSecondBreak() {
      if (!this.secondBreakQueued) {
         BlockPos pos = this.targetPos;
         Direction dir = this.getTargetDirection();
         long time = this.mainBreakSeq;
         if (pos != null && dir != null) {
            this.secondBreakQueued = true;
            Runnable action = () -> this.stopMainWithToolSwitch(pos, time, dir);
            this.startBreakWithRotation(pos, dir, (Boolean)this.endRotate.getValue(), TimerPhase.MAIN_STOP, time, () -> this.deferStopMainAction(action));
         }
      }
   }

   private void runOrDefer(Runnable action) {
      if ((Boolean)this.deferBreakActions.getValue()) {
         this.runnable = action;
      } else {
         action.run();
      }
   }

   private void runOrDeferSecondary(Runnable action) {
      if ((Boolean)this.deferBreakActions.getValue()) {
         this.deferredSecondaryAction = action;
      } else {
         action.run();
      }
   }

   private void startBreakWithRotation(BlockPos pos, Direction dir, boolean flag, TimerPhase timerPhase, long time, Runnable action) {
      if (flag && lalahack.LaLaHack.rotationManager != null && this.getRotateMode() != RotateMode10.NONE) {
         Vec3d vec = centerOffset(pos, dir);
         RotateMode10 rotateMode10 = this.getRotateMode();
         int index = this.getActionId(timerPhase);
         if (rotateMode10 == RotateMode10.C06) {
            lalahack.LaLaHack.rotationManager.rotateOnTick(AimRotation.fromVec(vec), index, action);
         } else {
            lalahack.LaLaHack.rotationManager.rotate(AimRotation.fromVec(vec), index, action, rotateMode10.toRotateMode(), this, () -> this.isRotationStillValid(pos, timerPhase, time));
         }
      } else {
         action.run();
      }
   }

   private int getActionId(TimerPhase phase) {
      return switch (phase) {
         case MAIN_START -> 900;
         case MAIN_STOP -> 899;
         case SECOND_START -> 898;
         case SECOND_STOP -> 897;
      };
   }
   private boolean isOwnPacket(BlockPos pos, TimerPhase phase, long token) {
      return switch (phase) {
         case MAIN_START, MAIN_STOP -> this.isMainTarget(pos, token);
         case SECOND_START, SECOND_STOP -> this.isSecondTarget(pos, token);
      };
   }
   private boolean isMainTarget(BlockPos pos, long time) {
      return this.targetPos != null && this.targetPos.equals(pos) && this.mainBreakSeq == time;
   }

   private boolean isSecondTarget(BlockPos pos, long time) {
      return blockPos != null && blockPos.equals(pos) && this.secondaryBreakSeq == time;
   }

   private RotateMode10 getRotateMode() {
      if (this.rotateMode.getValue() != RotateMode10.DEFAULT) {
         return (RotateMode10)this.rotateMode.getValue();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         if (antiCheatModule != null && antiCheatModule.rotateModeSetting.getValue() != RotateMode.NONE) {
            return switch (RotateModeSwitchMap2.intArray[((RotateMode)antiCheatModule.rotateModeSetting.getValue()).ordinal()]) {
               case 1 -> RotateMode10.SMOOTH;
               case 2 -> RotateMode10.ONTICK;
               case 3 -> RotateMode10.C06;
               case 4 -> RotateMode10.NONE;
               default -> throw new MatchException(null, null);
            };
         } else {
            return RotateMode10.ONTICK;
         }
      }
   }

   private SwitchMode getSwitchMode() {
      if (this.switchMode.getValue() != SwitchMode2.DEFAULT) {
         return ((SwitchMode2)this.switchMode.getValue()).toSwitchMode();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         return antiCheatModule == null ? SwitchMode.NONE : (SwitchMode)antiCheatModule.switchModeSetting.getValue();
      }
   }

   private void withTool(BlockPos pos, Runnable action) {
      if (lalahack.LaLaHack.itemSwitchManager == null) {
         action.run();
      } else {
         Predicate predicate = this.getToolPredicate(pos);
         SwitchMode switchMode2 = this.getSwitchMode();
         if (!lalahack.LaLaHack.itemSwitchManager.canSwitch(predicate, switchMode2)) {
            action.run();
         } else {
            try {
               action.run();
            } finally {
               lalahack.LaLaHack.itemSwitchManager.processQueue();
            }
         }
      }
   }

   private void withDoubleMineTool(BlockPos pos, Runnable action) {
      if ((Boolean)this.doubleMineSwitcher.getValue() && mc.player != null && mc.player.networkHandler != null) {
         int index = mc.player.getInventory().getSelectedSlot();
         int index2 = this.findOffhandToolSlot(pos);
         if (index2 != index) {
            mc.player.getInventory().setSelectedSlot(index2);
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(index2));
            this.previousSlot = index;
            this.toolRestoreDeadline = System.currentTimeMillis() + ((Double)this.keepTime.getValue()).longValue();
         }

         action.run();
         if ((Double)this.keepTime.getValue() <= 0.0 && this.previousSlot != -1) {
            mc.player.getInventory().setSelectedSlot(this.previousSlot);
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(this.previousSlot));
            this.previousSlot = -1;
            this.toolRestoreDeadline = -1L;
         }
      } else {
         action.run();
      }
   }

   private Predicate<ItemStack> getToolPredicate(BlockPos pos) {
      boolean flag = this.isCobweb(pos);
      BlockState state = mc.world.getBlockState(pos);
      return (Predicate<ItemStack>)(stack -> SpeedMineModule.isValidMiningTool(flag, state, stack));
   }

   private void sendBlockAction(net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action action, BlockPos pos, Direction dir) {
      if (mc.player != null && mc.player.networkHandler != null && pos != null && dir != null) {
         ClientWorld world = mc.world;
         if (world instanceof ClientWorld) {
            PendingUpdateManager pendingUpdateManager = ((AccessorClientLevel)world).lalahack$getBlockStatePredictionHandler();
            PendingUpdateManager pendingUpdateManager2 = pendingUpdateManager.incrementSequence();

            try {
               mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(action, pos, dir, pendingUpdateManager.getSequence()));
            } catch (Throwable cause) {
               if (pendingUpdateManager2 != null) {
                  try {
                     pendingUpdateManager2.close();
                  } catch (Throwable caught) {
                     cause.addSuppressed(caught);
                  }
               }

               throw cause;
            }

            if (pendingUpdateManager2 != null) {
               pendingUpdateManager2.close();
            }
         } else {
            mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(action, pos, dir));
         }
      }
   }

   @Subscribe
   public void onPacketSend(PacketSendEvent event) {
      if (!isNotInGame() && !this.isMacePaused()) {
         if (event.getPacket() instanceof UpdateSelectedSlotC2SPacket && (Boolean)this.switchReset.getValue()) {
            this.mainStarted = false;
            flagValue = false;
            blockBreakable = false;
            this.stopwatch.reset();
         } else if (event.getPacket() instanceof PlayerMoveC2SPacket playerMoveC2SPacket) {
            this.bypassActive = this.shouldBypass();
            if (this.bypassActive && playerMoveC2SPacket instanceof OnGroundPacketAccessor onGroundPacketAccessor) {
               onGroundPacketAccessor.lalahack$setOnGround(true);
            }
         } else if (event.getPacket() instanceof PlayerActionC2SPacket playerActionC2SPacket) {
            if (playerActionC2SPacket.getAction() == net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.START_DESTROY_BLOCK) {
               if (playerActionC2SPacket.getPos().equals(this.targetPos)) {
                  this.mainStarted = true;
                  if ((Boolean)this.grimDisabler.getValue() && !this.grimDisabling) {
                     this.grimDisabling = true;

                     try {
                        this.sendBlockAction(net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK, playerActionC2SPacket.getPos(), playerActionC2SPacket.getDirection());
                     } finally {
                        this.grimDisabling = false;
                     }

                     this.mainStarted = true;
                  }
               }

               if (playerActionC2SPacket.getPos().equals(blockPos) && !playerActionC2SPacket.getPos().equals(this.targetPos)) {
                  this.secondaryStartSent = true;
               }
            } else if (playerActionC2SPacket.getAction() == net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK
               && playerActionC2SPacket.getPos().equals(this.targetPos)
               && !(Boolean)this.instant.getValue()
               && !this.grimDisabling) {
               this.mainStarted = false;
               flagValue = false;
               blockBreakable = false;
            }
         }
      }
   }

   private boolean shouldBypass() {
      if (!(Boolean)this.bypassGround.getValue() && !(Boolean)this.webBypass.getValue()) {
         return false;
      } else if (!(Boolean)this.webBypass.getValue() || !this.isSelfTrapped() || !this.isNewTarget(this.targetPos) && !this.isNewTarget(blockPos)) {
         if (!(Boolean)this.bypassGround.getValue()) {
            return false;
         } else {
            if (this.isNewTarget(this.targetPos)) {
               int index = this.findToolSlot(this.targetPos);
               if (this.stopwatch
                  .hasElapsed(
                     (long)Math.max(0.0, this.estimateBreakTime(this.targetPos, index, (Double)this.damage.getValue()) - (Double)this.bypassTime.getValue())
                  )) {
                  return true;
               }
            }

            if (this.isNewTarget(blockPos)) {
               int index2 = this.findOffhandToolSlot(blockPos);
               return this.secondaryStopwatch.hasElapsed((long)Math.max(0.0, this.estimateBreakTime(blockPos, index2, 1.0) - (Double)this.bypassTime.getValue()));
            } else {
               return false;
            }
         }
      } else {
         return true;
      }
   }

   private boolean isNewTarget(BlockPos pos) {
      return pos != null && !this.isBreakableAt(pos);
   }

   private boolean isUsingPaused() {
      return (Boolean)this.usingPause.getValue()
         && mc.player.isUsingItem()
         && (!(Boolean)this.allowOffhand.getValue() || mc.player.getActiveHand() == Hand.MAIN_HAND);
   }

   private void updateTarget() {
      boolean flag = this.targetPos != null && this.targetPos.equals(blockPos);
      this.targetPos = null;
      noCollidePos = null;
      this.direction = null;
      this.mainStarted = false;
      this.secondBreakQueued = false;
      this.runnable = null;
      this.secondaryBreakActive = false;
      flagValue = false;
      blockBreakable = false;
      ratio = 0.0;
      this.mainBreakSeq++;
      if (flag) {
         this.resetTarget(null);
      }
   }

   private Direction getTargetDirection() {
      if (this.targetPos == null) {
         return null;
      } else {
         if (this.direction == null) {
            this.direction = this.findBestDirection(this.targetPos);
         }

         return this.direction;
      }
   }

   private Direction getSecondDirection() {
      if (blockPos == null) {
         return null;
      } else {
         if (this.secondDirection == null) {
            this.secondDirection = this.findBestDirection(blockPos);
         }

         return this.secondDirection;
      }
   }

   public Direction resolveDirection(BlockPos pos) {
      return this.inBreakRange(pos) ? this.findBestDirection(pos) : null;
   }

   private Direction findBestDirection(BlockPos pos) {
      if (pos == null) {
         return null;
      } else {
         Direction dir = Direction.UP;
         double value = 1.7976931348623157E308;

         for (Direction dir2 : Direction.values()) {
            Vec3d vec = Vec3d.ofCenter(pos)
               .add((double)dir2.getOffsetX() * 0.5, (double)dir2.getOffsetY() * 0.5, (double)dir2.getOffsetZ() * 0.5);
            double value2 = mc.player.getEyePos().squaredDistanceTo(vec);
            if (value2 <= value) {
               dir = dir2;
               value = value2;
            }
         }

         return dir;
      }
   }

   private static Vec3d centerOffset(BlockPos pos, Direction dir) {
      return Vec3d.ofCenter(pos).add((double)dir.getOffsetX() * 0.5, (double)dir.getOffsetY() * 0.5, (double)dir.getOffsetZ() * 0.5);
   }

   private int findToolSlot(BlockPos pos) {
      if (pos == null) {
         return mc.player.getInventory().getSelectedSlot();
      } else {
         BlockState state = mc.world.getBlockState(pos);
         boolean flag = this.isCobweb(pos);
         int index = mc.player.getInventory().getSelectedSlot();
         float amount = 1.0F;

         for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty()) {
               float value;
               if (flag && stack.isIn(ItemTags.SWORDS)) {
                  value = stack.getMiningSpeedMultiplier(Blocks.COBWEB.getDefaultState()) + (float)EnchantmentUtil.getEnchantLevel(Enchantments.EFFICIENCY, stack);
               } else {
                  value = stack.getMiningSpeedMultiplier(state) + (float)EnchantmentUtil.getEnchantLevel(Enchantments.EFFICIENCY, stack);
               }

               if (value > amount) {
                  index = i;
               }
            }
         }

         return index;
      }
   }

   private int findOffhandToolSlot(BlockPos pos) {
      if (pos == null) {
         return mc.player.getInventory().getSelectedSlot();
      } else {
         boolean flag = this.isCobweb(pos);
         int index = mc.player.getInventory().getSelectedSlot();
         float amount = 1.0F;

         for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty()) {
               float value;
               if (flag && stack.isIn(ItemTags.SWORDS)) {
                  value = stack.getMiningSpeedMultiplier(Blocks.COBWEB.getDefaultState()) + (float)EnchantmentUtil.getEnchantLevel(Enchantments.EFFICIENCY, stack);
               } else {
                  value = stack.isIn(ItemTags.PICKAXES) ? 100.0F : 1.0F;
               }

               if (value > amount) {
                  index = i;
               }
            }
         }

         return index;
      }
   }

   private double estimateBreakTime(BlockPos pos, int index, double value) {
      int index2 = Math.max(0, Math.min(35, index));
      float value2 = this.calcBreakProgress(pos, mc.player.getInventory().getStack(index2));
      return value2 <= 0.0F ? 1.7976931348623157E308 : 1.0 / (double)value2 / 20.0 * 1000.0 * value;
   }

   private float calcBreakProgress(BlockPos pos, ItemStack stack) {
      BlockState state = mc.world.getBlockState(pos);
      float value = state.getHardness(mc.world, pos);
      if (value < 0.0F) {
         return 0.0F;
      } else {
         float value2 = state.isToolRequired() && !stack.isSuitableFor(state) ? 100.0F : 30.0F;
         return this.calcRelativeHardness(pos, state, stack) / value / value2;
      }
   }

   private float calcRelativeHardness(BlockPos pos, BlockState state, ItemStack stack) {
      float value = stack.isEmpty() ? 1.0F : stack.getMiningSpeedMultiplier(state);
      if (value > 1.0F && !stack.isEmpty()) {
         int index = EnchantmentUtil.getEnchantLevel(Enchantments.EFFICIENCY, stack);
         if (index > 0) {
            value += (float)(index * index) + 1.0F;
         }
      }

      if (mc.player.hasStatusEffect(StatusEffects.HASTE)) {
         value *= 1.0F + (float)(mc.player.getStatusEffect(StatusEffects.HASTE).getAmplifier() + 1) * 0.2F;
      }

      if (mc.player.hasStatusEffect(StatusEffects.MINING_FATIGUE)) {
         value *= switch (mc.player.getStatusEffect(StatusEffects.MINING_FATIGUE).getAmplifier()) {
            case 0 -> 0.3F;
            case 1 -> 0.09F;
            case 2 -> 0.0027F;
            default -> 8.1E-4F;
         };
      }

      if (mc.player.isSubmergedIn(FluidTags.WATER) && !EnchantmentUtil.hasEquippedEnchantment(Enchantments.AQUA_AFFINITY, EquipmentSlot.HEAD)) {
         value /= 5.0F;
      }

      boolean flag = this.bypassActive || (Boolean)this.webBypass.getValue() && this.isSelfTrapped();
      boolean flag2 = (Boolean)this.checkWeb.getValue() && !flag && this.isSelfTrapped() && this.isCobweb(pos);
      if ((Boolean)this.checkGround.getValue()
         && (!mc.player.isOnGround() || flag2)
         && (!(Boolean)this.smart.getValue() || flag2 || mc.player.isGliding())) {
         value /= 5.0F;
      }

      return Math.max(0.0F, value);
   }

   public static boolean isUnbreakable(BlockPos pos) {
      if (INSTANCE != null && !isNotInGame() && pos != null) {
         float value = mc.world.getBlockState(pos).getHardness(mc.world, pos);
         return value < 0.0F || value == 100.0F;
      } else {
         return false;
      }
   }

   private boolean inBreakRange(BlockPos pos) {
      return pos != null && mc.player.getEyePos().distanceTo(Vec3d.ofCenter(pos)) <= (Double)this.range.getValue();
   }

   private boolean isBreakableAt(BlockPos pos) {
      if (pos == null) {
         return true;
      } else {
         BlockState state = mc.world.getBlockState(pos);
         return state.isAir() || state.isOf(Blocks.FIRE) && this.hasCrystalAbove(pos);
      }
   }

   private boolean isCobweb(BlockPos pos) {
      return pos != null && mc.world.getBlockState(pos).isOf(Blocks.COBWEB);
   }

   private boolean isInsideBlock(BlockPos pos) {
      return pos != null && mc.player.isInSneakingPose() && pos.equals(mc.player.getBlockPos().up());
   }

   private boolean isSelfTrapped() {
      Box box2 = mc.player.getBoundingBox();
      BlockPos pos = BlockPos.ofFloored(box2.minX, box2.minY, box2.minZ);
      BlockPos pos2 = BlockPos.ofFloored(box2.maxX, box2.maxY, box2.maxZ);

      for (BlockPos pos3 : BlockPos.iterate(pos, pos2)) {
         if (mc.world.getBlockState(pos3).isOf(Blocks.COBWEB)) {
            return true;
         }
      }

      return false;
   }

   private boolean hasCrystalSupport(BlockPos pos) {
      if ((Boolean)this.crystal.getValue() && (!(Boolean)this.onlyCev.getValue() || ((Keybind)this.obsidian.getValue()).isPressed())) {
         BlockPos pos2 = pos.down();
         Block block = mc.world.getBlockState(pos2).getBlock();
         return (block == Blocks.OBSIDIAN || block == Blocks.BEDROCK)
            && mc.world.getBlockState(pos).isAir()
            && mc.world.getBlockState(pos.up()).isAir()
            && this.hasEntityAt(pos)
            && this.hasEntityAt(pos.up());
      } else {
         return false;
      }
   }

   private boolean hasEntityAt(BlockPos pos) {

      for (Entity entity : mc.world.getEntitiesByClass(Entity.class, new Box(pos), Entity::isAlive)) {
         if (!(entity instanceof ItemEntity) && !(entity instanceof ArmorStandEntity)) {
            return false;
         }
      }

      return true;
   }

   private boolean tryPlaceSupport() {
      if (this.targetPos != null && this.hasCrystalSupport(this.targetPos.up())) {
         Predicate<ItemStack> predicate = stack -> SpeedMineModule.isEndCrystalItem(stack);
         boolean flag = this.switchItemThen(predicate, this::placeEndCrystal);
         if (flag) {
            this.supportPlaced = true;
            this.placeDelayStopwatch.reset();
         }

         return flag && (Boolean)this.waitPlace.getValue();
      } else {
         return false;
      }
   }

   private void tryPlaceBlock(Block block) {
      if (this.targetPos != null && mc.world.getBlockState(this.targetPos).isReplaceable()) {
         Predicate<ItemStack> predicate = stack -> SpeedMineModule.isMatchingBlockItem(block, stack);
         if (this.switchItemThen(predicate, this::placeBoundBlock)) {
            this.placeDelayStopwatch.reset();
         }
      }
   }

   private boolean switchItemThen(Predicate predicate, Runnable action) {
      if (lalahack.LaLaHack.itemSwitchManager == null) {
         return false;
      } else {
         SwitchMode switchMode2 = this.getSwitchMode();
         if (!lalahack.LaLaHack.itemSwitchManager.canSwitch(predicate, switchMode2)) {
            return false;
         } else {
            boolean flag;
            try {
               action.run();
               flag = true;
            } finally {
               lalahack.LaLaHack.itemSwitchManager.processQueue();
            }

            return flag;
         }
      }
   }

   private boolean hasCrystalAbove(BlockPos pos) {
      return this.hasCrystalIn(new Box(pos.up()));
   }

   private boolean hasCrystalIn(Box box2) {
      return !mc.world.getEntitiesByClass(EndCrystalEntity.class, box2, Entity::isAlive).isEmpty();
   }

   private void placeAround(BlockPos pos) {

      for (Direction dir : Direction.values()) {
         Box box2 = new Box(pos.offset(dir));

         for (EndCrystalEntity crystal2 : mc.world.getEntitiesByClass(EndCrystalEntity.class, box2, Entity::isAlive)) {
            if (mc.player.squaredDistanceTo(crystal2) <= 36.0) {
               mc.interactionManager.attackEntity(mc.player, crystal2);
               this.swingIfClient();
            }
         }
      }
   }

   private void swingIfClient() {
      if (this.swingSide.getValue() != Side.CLIENT) {
         mc.player.swingHand(Hand.MAIN_HAND);
      }
   }

   @Subscribe
   @Override
   public void onRender3D(Render3DEvent event) {
      if (!isNotInGame() && !mc.player.isCreative() && !this.isMacePaused()) {
         if (this.targetPos != null) {
            double value = this.mainBreakTime == 1.7976931348623157E308 ? 0.0 : Math.min(1.0, (double)this.stopwatch.toMillis() / this.mainBreakTime);
            ratio = value;
            this.renderProgress(
               event,
               this.targetPos,
               value,
               (Color)this.startFill.getValue(),
               (Color)this.startOutline.getValue(),
               (Color)this.endFill.getValue(),
               (Color)this.endOutline.getValue()
            );
         }

         if (blockPos != null && (!(Boolean)this.checkDouble.getValue() || !blockPos.equals(this.targetPos))) {
            double value2 = this.secondaryBreakTime == 1.7976931348623157E308 ? 0.0 : Math.min(1.0, (double)this.secondaryStopwatch.toMillis() / this.secondaryBreakTime);
            this.renderProgress(
               event,
               blockPos,
               value2,
               (Color)this.doubleStartFill.getValue(),
               (Color)this.doubleStartOutline.getValue(),
               (Color)this.doubleEndFill.getValue(),
               (Color)this.doubleEndOutline.getValue()
            );
         }
      }
   }

   private void renderProgress(Render3DEvent event, BlockPos pos, double value, Color color, Color color2, Color color3, Color color4) {
      double value2 = ((EasingFunction)this.ease.getValue()).ease(value);
      double value3 = ((EasingFunction)this.fadeEase.getValue()).ease(value);
      Box box2 = this.buildProgressBox(pos, value2, false);
      Box box3 = this.buildProgressBox(pos, Math.min(1.0, value2 + (Double)this.expandLine.getValue()), true);
      if ((Boolean)this.box.getValue()) {
         Render2DUtil.drawBoxOutline(event.getMatrices(), box2, createColor(color, color3, value3));
      }

      if ((Boolean)this.outlineSetting.getValue()) {
         Render2DUtil.drawBoxOutlineWithWidth(event.getMatrices(), box3, createColor(color2, color4, value3), 1.0F);
      }
   }

   private Box buildProgressBox(BlockPos pos, double progress, boolean outline) {
      double x = pos.getX(), y = pos.getY(), z = pos.getZ();
      double inset = (1.0 - progress) * 0.5;
      return switch (this.animation.getValue()) {
         case CENTER, OSCILLATION -> new Box(x + inset, y + inset, z + inset, x + 1.0 - inset, y + 1.0 - inset, z + 1.0 - inset);
         case GROW -> new Box(x + inset, y, z + inset, x + 1.0 - inset, y + progress, z + 1.0 - inset);
         case UP -> new Box(x, y + 1.0 - progress, z, x + 1.0, y + 1.0, z + 1.0);
         case DOWN -> new Box(x, y, z, x + 1.0, y + progress, z + 1.0);
         case NONE -> new Box(pos);
      };
   }
   private static Color createColor(Color color, Color color2, double value) {
      return new Color(
         (int)Math.round((double)color.getRed() + (double)(color2.getRed() - color.getRed()) * value),
         (int)Math.round((double)color.getGreen() + (double)(color2.getGreen() - color.getGreen()) * value),
         (int)Math.round((double)color.getBlue() + (double)(color2.getBlue() - color.getBlue()) * value),
         (int)Math.round((double)color.getAlpha() + (double)(color2.getAlpha() - color.getAlpha()) * value)
      );
   }

   @Override
   public String getPingText() {
      return this.targetPos == null ? null : (ratio >= 1.0 ? "Done" : this.decimalFormat.format(ratio * 100.0) + "%");
   }

   private void placeBoundBlock() {
      BlockUtil.tryPlaceBlock(this.targetPos, false, Hand.MAIN_HAND, true);
   }

   private static boolean isMatchingBlockItem(Block block, ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() == block) {
            return true;
         }

         return false;
      } else {
         return false;
      }
   }

   private void placeEndCrystal() {
      BlockPos pos = this.targetPos;
      BlockHitResult hit = new BlockHitResult(centerOffset(pos, Direction.UP), Direction.UP, pos, false);
      ClientWorld world = mc.world;
      if (world instanceof ClientWorld) {
         PendingUpdateManager pendingUpdateManager = ((AccessorClientLevel)world).lalahack$getBlockStatePredictionHandler();
         PendingUpdateManager pendingUpdateManager2 = pendingUpdateManager.incrementSequence();

         try {
            mc.player.networkHandler.sendPacket(new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, hit, pendingUpdateManager.getSequence()));
         } catch (Throwable cause) {
            if (pendingUpdateManager2 != null) {
               try {
                  pendingUpdateManager2.close();
               } catch (Throwable caught) {
                  cause.addSuppressed(caught);
               }
            }

            throw cause;
         }

         if (pendingUpdateManager2 != null) {
            pendingUpdateManager2.close();
         }
      } else {
         mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
      }

      this.swingIfClient();
   }

   private static boolean isEndCrystalItem(ItemStack stack) {
      return stack != null && stack.isOf(Items.END_CRYSTAL);
   }

   private static boolean isValidMiningTool(boolean flag, BlockState state, ItemStack stack) {
      if (stack == null || stack.isEmpty()) {
         return false;
      } else {
         return flag ? stack.isIn(ItemTags.SWORDS) : stack.getMiningSpeedMultiplier(state) > 1.0F;
      }
   }

   private boolean isRotationStillValid(BlockPos pos, TimerPhase timerPhase, long time) {
      return this.isEnabled() && this.isOwnPacket(pos, timerPhase, time);
   }

   private void deferStopMainAction(Runnable action) {
      this.runOrDefer(action);
   }

   private void stopMainWithToolSwitch(BlockPos pos, long time, Direction dir) {

      try {
         if (this.isMainTarget(pos, time) && this.mainStarted && !this.isBreakableAt(pos)) {
            this.withTool(pos, () -> this.stopMainBlock(pos, this.mainBreakSeq, this.getTargetDirection()));
            return;
         }
      } finally {
         this.secondBreakQueued = false;
      }
   }

   private void stopMainBlock(BlockPos pos, long time, Direction dir) {
      if (this.isMainTarget(pos, time) && this.mainStarted && !this.isBreakableAt(pos)) {
         this.sendBlockAction(net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK, pos, dir);
         if ((Boolean)this.endSwing.getValue()) {
            this.swingIfClient();
         }

         this.timeValue = System.currentTimeMillis();
         this.countValue++;
         this.stopDelayStopwatch.reset();
         this.startDelayStopwatch.reset();
         if ((Boolean)this.setAir.getValue()) {
            mc.world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
         }

         if ((Boolean)this.afterBreak.getValue() && (Boolean)this.crystal.getValue()) {
            this.placeAround(pos);
         }

         flagValue = true;
      }
   }

   private void startMainBlock(BlockPos pos, long time, Direction dir) {
      if (this.isMainTarget(pos, time) && !this.mainStarted && !this.isBreakableAt(pos)) {
         this.stopwatch.reset();
         this.stopDelayStopwatch.reset();
         this.supportPlaced = false;
         if ((Boolean)this.swing.getValue()) {
            this.swingIfClient();
         }

         if ((Boolean)this.doubleBreak.getValue()) {
            if (blockPos == null || this.isBreakableAt(blockPos)) {
               this.resetTarget(pos);
               this.secondaryBreakTime = this.estimateBreakTime(pos, this.findToolSlot(pos), 1.0);
            }

            if (pos.equals(blockPos) && !this.secondaryPairSent) {
               this.sendBlockAction(net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.START_DESTROY_BLOCK, pos, dir);
               this.sendBlockAction(net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK, pos, dir);
               this.secondaryPairSent = true;
               this.secondaryStartSent = true;
               this.secondaryStopwatch.reset();
            } else if (!pos.equals(blockPos)) {
               this.sendBlockAction(net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.START_DESTROY_BLOCK, pos, dir);
               this.sendBlockAction(net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK, pos, dir);
            }
         }

         this.sendBlockAction(net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.START_DESTROY_BLOCK, pos, dir);
         this.mainStarted = true;
         this.startDelayStopwatch.reset();
      }
   }

   private void deferSecondaryAction(Runnable action) {
      this.runOrDeferSecondary(action);
   }

   private void stopSecondaryWithToolSwitch(BlockPos pos, long time, Direction dir) {

      try {
         if (this.isSecondTarget(pos, time) && !this.secondaryStopped) {
            this.withDoubleMineTool(pos, () -> this.stopSecondaryBlock(pos, this.secondaryBreakSeq, this.getSecondDirection()));
            return;
         }
      } finally {
         this.secondaryStopQueued = false;
      }
   }

   private void stopSecondaryBlock(BlockPos pos, long time, Direction dir) {
      if (this.isSecondTarget(pos, time) && !this.secondaryStopped) {
         this.sendBlockAction(net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK, pos, dir);
         if ((Boolean)this.endSwing.getValue()) {
            this.swingIfClient();
         }

         this.secondaryStopped = true;
         this.timeValue = System.currentTimeMillis();
      }
   }

   private void startSecondaryBlock(BlockPos pos, long time, Direction dir) {
      if (this.isSecondTarget(pos, time) && !this.secondaryStartSent) {
         this.secondaryStopwatch.reset();
         if (!this.secondaryPairSent) {
            this.sendBlockAction(net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.START_DESTROY_BLOCK, pos, dir);
            this.sendBlockAction(net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK, pos, dir);
            this.sendBlockAction(net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.START_DESTROY_BLOCK, pos, dir);
            this.secondaryPairSent = true;
         } else if (!pos.equals(this.targetPos)) {
            this.sendBlockAction(net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.START_DESTROY_BLOCK, pos, dir);
         }

         this.secondaryStartSent = true;
      }
   }

   private boolean outlineSettingVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.RENDER);
   }

   private boolean boxVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.RENDER);
   }

   private boolean textScaleVisibility(Double value) {
      return this.isPageSelected(ModuleOption.RENDER);
   }

   private boolean textVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.RENDER);
   }

   private boolean doubleEndOutlineVisibility(Color color) {
      return this.isPageSelected(ModuleOption.RENDER);
   }

   private boolean doubleEndFillVisibility(Color color) {
      return this.isPageSelected(ModuleOption.RENDER);
   }

   private boolean doubleStartOutlineVisibility(Color color) {
      return this.isPageSelected(ModuleOption.RENDER);
   }

   private boolean doubleStartFillVisibility(Color color) {
      return this.isPageSelected(ModuleOption.RENDER);
   }

   private boolean endOutlineVisibility(Color color) {
      return this.isPageSelected(ModuleOption.RENDER);
   }

   private boolean endFillVisibility(Color color) {
      return this.isPageSelected(ModuleOption.RENDER);
   }

   private boolean startOutlineVisibility(Color color) {
      return this.isPageSelected(ModuleOption.RENDER);
   }

   private boolean startFillVisibility(Color color) {
      return this.isPageSelected(ModuleOption.RENDER);
   }

   private boolean expandLineVisibility(Double value) {
      return this.isPageSelected(ModuleOption.RENDER);
   }

   private boolean fadeEaseVisibility(EasingFunction easingFunction) {
      return this.isPageSelected(ModuleOption.RENDER);
   }

   private boolean easeVisibility(EasingFunction easingFunction) {
      return this.isPageSelected(ModuleOption.RENDER);
   }

   private boolean animationVisibility(HaloAnimation haloAnimation) {
      return this.isPageSelected(ModuleOption.RENDER);
   }

   private boolean checkDoubleVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.RENDER);
   }

   private boolean placeDelayVisibility(Double value) {
      return this.isPageSelected(ModuleOption.PLACE);
   }

   private boolean placeRotateVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.PLACE);
   }

   private boolean enderChestVisibility(Keybind keybind) {
      return this.isPageSelected(ModuleOption.PLACE);
   }

   private boolean obsidianVisibility(Keybind keybind) {
      return this.isPageSelected(ModuleOption.PLACE);
   }

   private boolean progressVisibility(Double value) {
      return this.isPageSelected(ModuleOption.PLACE);
   }

   private boolean detectProgressVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.PLACE);
   }

   private boolean afterBreakVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.PLACE);
   }

   private boolean spamPlaceVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.PLACE);
   }

   private boolean waitPlaceVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.PLACE);
   }

   private boolean onlyCevVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.PLACE);
   }

   private boolean crystalVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.PLACE);
   }

   private boolean rotateModeVisibility(RotateMode10 rotateMode10) {
      return this.isPageSelected(ModuleOption.ROTATION);
   }

   private boolean priorityVisibility(Double value) {
      return this.isPageSelected(ModuleOption.ROTATION);
   }

   private boolean fovVisibility(Double value) {
      return this.isPageSelected(ModuleOption.ROTATION);
   }

   private boolean onlyLookingVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.ROTATION);
   }

   private boolean stepsVisibility(Double value) {
      return this.isPageSelected(ModuleOption.ROTATION);
   }

   private boolean fallFlyingVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.ROTATION);
   }

   private boolean yawStepVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.ROTATION);
   }

   private boolean syncVisibility(Double value) {
      return this.isPageSelected(ModuleOption.ROTATION);
   }

   private boolean doubleStartRotateVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.ROTATION);
   }

   private boolean doubleEndRotateVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.ROTATION);
   }

   private boolean endRotateVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.ROTATION);
   }

   private boolean startRotateVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.ROTATION);
   }

   private boolean pauseVisibility(Keybind keybind) {
      return this.isPageSelected(ModuleOption.CHECK);
   }

   private boolean bypassTimeVisibility(Double value) {
      return this.isPageSelected(ModuleOption.CHECK);
   }

   private boolean bypassGroundVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.CHECK);
   }

   private boolean allowOffhandVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.CHECK);
   }

   private boolean usingPauseVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.CHECK);
   }

   private boolean smartVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.CHECK);
   }

   private boolean checkGroundVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.CHECK);
   }

   private boolean checkWebVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.CHECK);
   }

   private boolean noWebVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.CHECK);
   }

   private boolean webBypassVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.CHECK);
   }

   private boolean onlyGroundVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.CHECK);
   }

   private boolean farCancelVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.CHECK);
   }

   private boolean preferHeadVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.CHECK);
   }

   private boolean preferWebVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.CHECK);
   }

   private boolean switchResetVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.CHECK);
   }

   private boolean unbreakableCancelVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.CHECK);
   }

   private boolean swingSideVisibility(Side side) {
      return this.isPageSelected(ModuleOption.GENERAL);
   }

   private boolean endSwingVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.GENERAL);
   }

   private boolean swingVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.GENERAL);
   }

   private boolean setAirVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.GENERAL);
   }

   private boolean timeOutVisibility(Double value) {
      return this.isPageSelected(ModuleOption.GENERAL);
   }

   private boolean startVisibility(Double value) {
      return this.isPageSelected(ModuleOption.GENERAL);
   }

   private boolean doubleDelayVisibility(Double value) {
      return this.isPageSelected(ModuleOption.GENERAL);
   }

   private boolean switchModeVisibility(SwitchMode2 switchMode2) {
      return this.isPageSelected(ModuleOption.GENERAL);
   }

   private boolean keepTimeVisibility(Double value) {
      return this.isPageSelected(ModuleOption.GENERAL) && (Boolean)this.doubleMineSwitcher.getValue();
   }

   private boolean doubleMineSwitcherVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.GENERAL);
   }

   private boolean doubleBreakVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.GENERAL);
   }

   private boolean mineAirVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.GENERAL) && (Boolean)this.wait.getValue() && !(Boolean)this.instant.getValue();
   }

   private boolean waitVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.GENERAL) && !(Boolean)this.instant.getValue();
   }

   private boolean instantVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.GENERAL);
   }

   private boolean grimDisablerVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.GENERAL);
   }

   private boolean timingVisibility(EventTiming3 eventTiming3) {
      return this.isPageSelected(ModuleOption.GENERAL);
   }

   private boolean maxBreakVisibility(Integer integer) {
      return this.isPageSelected(ModuleOption.GENERAL);
   }

   private boolean damageVisibility(Double value) {
      return this.isPageSelected(ModuleOption.GENERAL);
   }

   private boolean startDelayVisibility(Double value) {
      return this.isPageSelected(ModuleOption.GENERAL);
   }

   private boolean stopDelayVisibility(Double value) {
      return this.isPageSelected(ModuleOption.GENERAL);
   }

   private boolean rangeVisibility(Double value) {
      return this.isPageSelected(ModuleOption.GENERAL);
   }

   private boolean noCollideVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.GENERAL);
   }

   private boolean deferBreakActionsVisibility(Boolean value) {
      return this.isPageSelected(ModuleOption.GENERAL);
   }
}
