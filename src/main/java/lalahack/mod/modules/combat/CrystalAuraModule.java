package lalahack.mod.modules.combat;

import bichi.event.system.Subscribe;
import it.unimi.dsi.fastutil.ints.IntListIterator;
import java.awt.Color;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.s2c.play.EntitiesDestroyS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.sound.SoundEvents;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.registry.Registries;
import lalahack.api.events.base.UpdateClock2;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.lifecycle.EntityAddedEvent;
import lalahack.api.events.lifecycle.PreTickEvent;
import lalahack.api.events.render.Render3DEvent;
import lalahack.api.events.world.PacketInboundEvent;
import lalahack.api.network.HashedMessageKey;
import lalahack.api.runtime.IgnoredEntitySet;
import lalahack.mod.gui.hud.TpsTracker;
import lalahack.mod.gui.support.ClickRateCounter;
import lalahack.mod.gui.support.RollingAverage;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.placement.OffhandItem2;
import lalahack.mod.settings.enums.combat.rotation.direction_policy.RotationStrictness;
import lalahack.mod.settings.enums.combat.rotation.rotation_mode.RotateMode2;
import lalahack.mod.settings.enums.combat.rotation.swing.SwingMode10;
import lalahack.mod.settings.enums.combat.rotation.switching.general.SwitchMode4;
import lalahack.mod.settings.enums.general.FeatureToggle;
import lalahack.mod.settings.enums.render.EspMode2;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.domain.ui.ChatUtil;
import lalahack.util.entity.combat.AttackPacketFactory;
import lalahack.util.entity.combat.HitboxPredictionUtil;
import lalahack.util.entity.player.EntityInventorySnapshot;
import lalahack.util.misc.game.CrystalAuraCalculator;
import lalahack.util.misc.game.MotionPrediction;
import lalahack.util.misc.support.LhDamageRecord;
import lalahack.util.misc.support.SwingMode;
import lalahack.util.misc.support.SwingType;
import lalahack.util.network.RemotePredictionAccess;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.enums.ClickMode;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.enums.SwitchResult;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public class CrystalAuraModule extends Module {
   public static CrystalAuraModule INSTANCE;
   public final Setting<FeatureToggle> pageSetting = this.addEnum("Page", FeatureToggle.PAUSE);
   public final Setting<Double> targetRangeSetting = this.addNumber("TargetRange", 15.0, 1.0, 15.0, 0.5);
   public final Setting<Boolean> predictionSetting = this.addBoolean("Prediction", true);
   public final Setting<Integer> predictionPlaceSetting = this.addNumber("PredictionPlace", 3, 0, 7);
   public final Setting<Integer> predictionBreakSetting = this.addNumber("PredictionBreak", 2, 0, 7);
   public final Setting<Boolean> predictionSelfSetting = this.addBoolean("PredictionSelf", true);
   public final Setting<Boolean> multitaskSetting = this.addBoolean("Multitask", false);
   public final Setting<Double> minDamageSetting = this.addNumber("MinDamage", 4.0, 1.0, 36.0, 0.5);
   public final Setting<Double> maxSelfDamageSetting = this.addNumber("MaxSelfDamage", 36.0, 2.0, 36.0, 0.5);
   public final Setting<RotateMode2> rotateModeSetting = this.addEnum("RotateMode", RotateMode2.NONE);
   public final Setting<Boolean> relaxedRotationSetting = this.addBoolean("RelaxedRotation", false);
   public final Setting<SwingType> explodeModeSetting = this.addEnum("ExplodeMode", SwingType.PACKET);
   public final Setting<Double> breakRangeSetting = this.addNumber("BreakRange", 6.0, 1.0, 6.0, 0.1);
   public final Setting<Long> breakDelaySetting = this.addNumber("BreakDelay", 0L, 0L, 1000L, 5L);
   public final Setting<Integer> attackPacketsSetting = this.addNumber("AttackPackets", 1, 1, 3);
   public final Setting<Boolean> setDeadSetting = this.addBoolean("SetDead", true);
   public final Setting<Long> setDeadDelaySetting = this.addNumber("SetDeadDelay", 0L, 0L, 500L, 5L);
   public final Setting<EspMode2> setDeadTypeSetting = this.addEnum("SetDeadType", EspMode2.BOTH);
   public final Setting<Boolean> tpsSyncSetting = this.addBoolean("TpsSync", false);
   public final Setting<RotationStrictness> sequentialSetting = this.addEnum("Sequential", RotationStrictness.STRICT);
   public final Setting<ClickMode> posModeSetting = this.addEnum("PosMode", ClickMode.SINGLE);
   public final Setting<Integer> smartMinCPSSetting = this.addNumber("SmartMinCPS", 15, 1, 40);
   public final Setting<Integer> smartMaxCPSSetting = this.addNumber("SmartMaxCPS", 25, 5, 60);
   public final Setting<Long> smartDelaySetting = this.addNumber("SmartDelay", 50L, 0L, 2000L, 10L);
   public final Setting<Double> placeRangeSetting = this.addNumber("PlaceRange", 6.0, 1.0, 6.0, 0.1);
   public final Setting<Integer> placeLimitSetting = this.addNumber("PlaceLimit", 10, 1, 10);
   public final Setting<Boolean> protocol;
   public final Setting<Boolean> iDPredict;
   public final Setting<Integer> predictPackets;
   public final Setting<Integer> predictOffset;
   public final Setting<Boolean> breakBlockingCrystal;
   public final Setting<Boolean> itemBlocking;
   public final Setting<UpdateClock2> calcMode;
   public final Setting<Boolean> facePlace;
   public final Setting<Double> minFaceDamage;
   public final Setting<Double> health;
   public final Setting<Long> normalFaceDelay;
   public final Setting<Long> lowHealthDelay;
   public final Setting<Boolean> faceDebug;
   public final Setting<OffhandItem2> offhandSpoof;
   public final Setting<Boolean> spoofOnlyWhenWorking;
   public final Setting<SwitchMode4> itemSwitchMode;
   public final Setting<SwingMode10> swingMode;
   public final Setting<Boolean> antiWeakness;
   public final Setting<Boolean> pauseDuringMaceGod;
   public final Setting<Boolean> pauseWhenPushed;
   public final Setting<Double> pushPauseHealthLimit;
   public final Setting<Boolean> pauseDuringRegear;
   public final Setting<Boolean> renderEnabled;
   public final Setting<Color> fill;
   public final Setting<Color> boxColor;
   public final Setting<Long> damageTextFadeTime;
   public final Setting<Boolean> damageText;
   public final Setting<Color> textColor;
   public final Setting<Double> damageTextScale;
   private final ExecutorService executorService;
   private final AtomicBoolean atomicBoolean;
   public final IgnoredEntitySet ignoredEntitySet;
   public final CrystalAuraCalculator crystalAuraCalculator;
   private final StopwatchTimer stopwatch;
   private final StopwatchTimer facePlaceStopwatch;
   private volatile boolean flagValue;
   private volatile boolean targetLowHealth;
   private volatile EndCrystalEntity endCrystalEntity;
   private volatile BlockPos blockPos;
   private volatile double ratio;
   private volatile BlockPos secondaryPlacePos;
   private volatile double secondaryPlaceDamage;
   private int countValue;
   private boolean clickDutyActive;
   private final StopwatchTimer clickOnTimer;
   private final StopwatchTimer clickOffTimer;
   private final Map<Integer, Long> mapValue;
   private final Map<Integer, Long> setDeadExpireTimes;
   private final Set<Integer> setValue;
   private final Map<BlockPos, LhDamageRecord> damageFadeRecords;
   private final RollingAverage rollingAverage;
   private final ClickRateCounter clickRateCounter;
   private static final DecimalFormat constantValue = new DecimalFormat("0.00");
   private int highestEntityId;
   private final Set<Integer> attackedCrystalIds;
   private long timeValue;
   private long lastDebugLogTime;
   private int debugPlaceScanCount;
   private int debugNoBaseCount;
   private int debugEntityBlockedCount;
   private int debugPlaceSelfDamageSkips;
   private int debugMinDamageMatches;
   private int debugFacePlaceMatches;
   private int debugWeakDamagePositions;
   private int debugZeroDamagePositions;
   private int debugBreakCandidates;
   private int debugBreakSelfDamageSkips;
   private int debugAttacksSent;
   private double debugMaxSeenDamage;
   private double debugBestMinDamage;
   private double debugBestFacePlaceDamage;
   private double debugBestBreakDamage;
   private BlockPos debugBestDamagePos;
   private Vec3d vec;
   private BlockPos debugFirstCandidatePos;
   private Vec3d debugFirstCandidateHitVec;
   private int debugPlaceExecuteCalls;
   private int debugBlockedByCrystalCount;
   private int debugNoSideCount;
   private int debugItemSwitchFailures;
   private int debugCrystalsSent;
   private static final MotionPrediction defaultMotionPrediction = new MotionPrediction(true, 1.0, 1.0, 1.0);

   public CrystalAuraModule() {
      super("CrystalAura", "Adaptive Crystal Aura with Burst ID Prediction.", Category.COMBAT);
      this.protocol = this.addBoolean("Protocol", false);
      this.iDPredict = this.addBoolean("IDPredict", true);
      this.predictPackets = this.addNumber("PredictPackets", 3, 1, 10);
      this.predictOffset = this.addNumber("PredictOffset", 0, 0, 10);
      this.breakBlockingCrystal = this.addBoolean("BreakBlockingCrystal", true);
      this.itemBlocking = this.addBoolean("ItemBlocking", true);
      this.calcMode = this.addEnum("CalcMode", UpdateClock2.FRAME);
      this.facePlace = this.addBoolean("FacePlace", true);
      this.minFaceDamage = this.addNumber("MinFaceDamage", 0.5, 0.5, 10.0, 0.1);
      this.health = this.addNumber("Health", 6.0, 1.0, 36.0, 0.5);
      this.normalFaceDelay = this.addNumber("NormalFaceDelay", 150L, 0L, 1000L, 10L);
      this.lowHealthDelay = this.addNumber("LowHealthDelay", 50L, 0L, 1000L, 10L);
      this.faceDebug = this.addBoolean("FaceDebug", false);
      this.offhandSpoof = this.addEnum("ItemSpoof", OffhandItem2.TOTEM);
      this.spoofOnlyWhenWorking = this.addBoolean("SpoofOnlyWorking", false);
      this.itemSwitchMode = this.addEnum("SwitchMode", SwitchMode4.INVENTORY);
      this.swingMode = this.addEnum("SwingMode", SwingMode10.PACKET);
      this.antiWeakness = this.addBoolean("AntiWeakness", false);
      this.pauseDuringMaceGod = this.addBoolean("MacePause", true);
      this.pauseWhenPushed = this.addBoolean("PushPause", true);
      this.pushPauseHealthLimit = this.addNumber("PushPauseHealth", -1.0, -1.0, 36.0, 0.5);
      this.pauseDuringRegear = this.addBoolean("RegearPause", true);
      this.renderEnabled = this.addBoolean("Render", true);
      this.fill = this.addColor("Fill", 98, 207, 216, 21);
      this.boxColor = this.addColor("Box", 105, 216, 216, 255);
      this.damageTextFadeTime = this.addNumber("FadeTime", 500L, 0L, 2000L, 50L);
      this.damageText = this.addBoolean("DamageText", true);
      this.textColor = this.addColor("TextColor", 255, 255, 255, 255);
      this.damageTextScale = this.addNumber("TextScale", 1.0, 0.1, 5.0, 0.1);
      this.executorService = Executors.newSingleThreadExecutor(CrystalAuraModule::calcThreadFactory);
      this.atomicBoolean = new AtomicBoolean(false);
      this.ignoredEntitySet = new IgnoredEntitySet();
      this.crystalAuraCalculator = new CrystalAuraCalculator(this);
      this.stopwatch = new StopwatchTimer();
      this.facePlaceStopwatch = new StopwatchTimer();
      this.flagValue = false;
      this.targetLowHealth = false;
      this.countValue = 0;
      this.clickDutyActive = false;
      this.clickOnTimer = new StopwatchTimer();
      this.clickOffTimer = new StopwatchTimer();
      this.mapValue = new ConcurrentHashMap();
      this.setDeadExpireTimes = new ConcurrentHashMap();
      this.setValue = ConcurrentHashMap.newKeySet();
      this.damageFadeRecords = new ConcurrentHashMap();
      this.rollingAverage = new RollingAverage(20);
      this.clickRateCounter = new ClickRateCounter();
      this.highestEntityId = 0;
      this.attackedCrystalIds = ConcurrentHashMap.newKeySet();
      this.timeValue = 0L;
      this.lastDebugLogTime = 0L;
      INSTANCE = this;
      this.configureVisibility();
   }

   private void configureVisibility() {
      this.targetRangeSetting.setVisibility(this::targetRangeVisibility);
      this.predictionSetting.setVisibility(this::predictionVisibility);
      this.predictionPlaceSetting.setVisibility(this::predictionPlaceVisibility);
      this.predictionBreakSetting.setVisibility(this::predictionBreakVisibility);
      this.predictionSelfSetting.setVisibility(this::predictionSelfVisibility);
      this.multitaskSetting.setVisibility(this::multitaskVisibility);
      this.minDamageSetting.setVisibility(this::minDamageVisibility);
      this.maxSelfDamageSetting.setVisibility(this::maxSelfDamageVisibility);
      this.rotateModeSetting.setVisibility(this::rotateModeVisibility);
      this.relaxedRotationSetting.setVisibility(this::relaxedRotationVisibility);
      this.explodeModeSetting.setVisibility(this::explodeModeVisibility);
      this.breakRangeSetting.setVisibility(this::breakRangeVisibility);
      this.breakDelaySetting.setVisibility(this::breakDelayVisibility);
      this.attackPacketsSetting.setVisibility(this::attackPacketsVisibility);
      this.setDeadSetting.setVisibility(this::setDeadVisibility);
      this.setDeadDelaySetting.setVisibility(this::setDeadDelayVisibility);
      this.setDeadTypeSetting.setVisibility(this::setDeadTypeVisibility);
      this.tpsSyncSetting.setVisibility(this::tpsSyncVisibility);
      this.sequentialSetting.setVisibility(this::sequentialVisibility);
      this.posModeSetting.setVisibility(this::posModeVisibility);
      this.smartMinCPSSetting.setVisibility(this::smartMinCpsVisibility);
      this.smartMaxCPSSetting.setVisibility(this::smartMaxCpsVisibility);
      this.smartDelaySetting.setVisibility(this::smartDelayVisibility);
      this.placeRangeSetting.setVisibility(this::placeRangeVisibility);
      this.placeLimitSetting.setVisibility(this::placeLimitVisibility);
      this.protocol.setVisibility(this::protocolVisibility);
      this.iDPredict.setVisibility(this::idPredictVisibility);
      this.predictPackets.setVisibility(this::predictPacketsVisibility);
      this.predictOffset.setVisibility(this::predictOffsetVisibility);
      this.breakBlockingCrystal.setVisibility(this::breakBlockingCrystalVisibility);
      this.itemBlocking.setVisibility(this::itemBlockingVisibility);
      this.calcMode.setVisibility(this::calcModeVisibility);
      this.facePlace.setVisibility(this::facePlaceVisibility);
      this.minFaceDamage.setVisibility(this::minFaceDamageVisibility);
      this.health.setVisibility(this::faceHealthVisibility);
      this.normalFaceDelay.setVisibility(this::normalFaceDelayVisibility);
      this.lowHealthDelay.setVisibility(this::lowHealthDelayVisibility);
      this.faceDebug.setVisibility(this::faceDebugVisibility);
      this.offhandSpoof.setVisibility(this::itemSpoofVisibility);
      this.spoofOnlyWhenWorking.setVisibility(this::spoofOnlyWorkingVisibility);
      this.itemSwitchMode.setVisibility(this::switchModeVisibility);
      this.swingMode.setVisibility(this::swingModeVisibility);
      this.antiWeakness.setVisibility(this::antiWeaknessVisibility);
      this.pauseDuringMaceGod.setVisibility(this::macePauseVisibility);
      this.pauseWhenPushed.setVisibility(this::pushPauseVisibility);
      this.pushPauseHealthLimit.setVisibility(this::pushPauseHealthVisibility);
      this.pauseDuringRegear.setVisibility(this::regearPauseVisibility);
      this.renderEnabled.setVisibility(this::renderVisibility);
      this.fill.setVisibility(this::fillVisibility);
      this.boxColor.setVisibility(this::boxVisibility);
      this.damageTextFadeTime.setVisibility(this::fadeTimeVisibility);
      this.damageText.setVisibility(this::damageTextVisibility);
      this.textColor.setVisibility(this::textColorVisibility);
      this.damageTextScale.setVisibility(this::textScaleVisibility);
   }

   public static ItemStack getOffhandItem() {
      if (INSTANCE == null || !INSTANCE.isEnabled()) return null;
      OffhandItem2 item = INSTANCE.offhandSpoof.getValue();
      if (item == OffhandItem2.OFF || mc.player != null && mc.player.isUsingItem()) return null;
      if (INSTANCE.spoofOnlyWhenWorking.getValue() && INSTANCE.blockPos == null && INSTANCE.secondaryPlacePos == null) return null;
      return switch (item.ordinal()) {
         case 1 -> ItemStack.EMPTY;
         case 2 -> new ItemStack(Items.END_CRYSTAL);
         case 3 -> new ItemStack(Items.TOTEM_OF_UNDYING);
         case 0 -> null;
         default -> throw new MatchException(null, null);
      };
   }

   private boolean isPaused() {
      if (!(Boolean)this.multitaskSetting.getValue() && mc.player.isUsingItem()) {
         return true;
      } else if ((Boolean)this.pauseDuringMaceGod.getValue() && MaceGodModule.INSTANCE != null && MaceGodModule.INSTANCE.isEnabled()) {
         return true;
      } else {
         if ((Boolean)this.pauseWhenPushed.getValue() && BlockOuterModule.INSTANCE != null && BlockOuterModule.INSTANCE.isBusy()) {
            double value = (Double)this.pushPauseHealthLimit.getValue();
            if (value <= -1.0) {
               return true;
            }

            PlayerEntity player = null;
            List<PlayerEntity> list = this.findNearbyPlayers();
            if (!list.isEmpty()) {
               player = (PlayerEntity)list.get(0);
            }

            if (player == null || (double)this.getTotalHealth(player) >= value) {
               return true;
            }
         }

         return this.pauseDuringRegear.getValue() && AutoRegearModule.INSTANCE != null && AutoRegearModule.INSTANCE.isEnabled()
            ? true
            : mc.currentScreen instanceof HandledScreen;
      }
   }

   private long applyTpsSync(long time) {
      if (!(Boolean)this.tpsSyncSetting.getValue()) {
         return time;
      } else {
         float value = Math.max(1.0F, Math.min(20.0F, TpsTracker.amount));
         return (long)((float)time * (20.0F / value));
      }
   }

   @Override
   public void onEnable() {
      this.atomicBoolean.set(false);
      this.endCrystalEntity = null;
      this.blockPos = null;
      this.secondaryPlacePos = null;
      this.ratio = 0.0;
      this.secondaryPlaceDamage = 0.0;
      this.flagValue = false;
      this.clickDutyActive = false;
      this.clickOnTimer.reset();
      this.clickOffTimer.reset();
      this.mapValue.clear();
      this.setDeadExpireTimes.clear();
      this.setValue.clear();
      this.damageFadeRecords.clear();
      this.attackedCrystalIds.clear();
      this.stopwatch.reset();
      this.facePlaceStopwatch.reset();
      this.rollingAverage.reset();
      this.highestEntityId = 0;
      this.timeValue = 0L;
      this.tickQueuedAttacks();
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

   @Override
   public String getDisplayInfo() {
      return !this.isEnabled() ? null : constantValue.format(this.rollingAverage.getAverage()) + "ms, " + this.clickRateCounter.getClickCount() + "cps";
   }

   private void tickQueuedAttacks() {
      if (mc.world != null) {
         for (Entity entity : mc.world.getEntities()) {
            if (entity.getId() > this.highestEntityId) {
               this.highestEntityId = entity.getId();
            }
         }
      }
   }

   private boolean isMultiClick() {
      ClickMode clickMode = (ClickMode)this.posModeSetting.getValue();
      if (clickMode == ClickMode.DOUBLE) {
         return true;
      } else {
         return clickMode == ClickMode.SINGLE ? false : this.clickDutyActive;
      }
   }

   private void tickSmartMode() {
      if (this.posModeSetting.getValue() == ClickMode.SMART) {
         int index = this.clickRateCounter.getClickCount();
         long time = Math.max(0L, (Long)this.smartDelaySetting.getValue());
         if (!this.clickDutyActive) {
            if (this.endCrystalEntity == null && this.blockPos == null) {
               this.clickOnTimer.reset();
            } else if (index < (Integer)this.smartMinCPSSetting.getValue()) {
               if (time == 0L || this.clickOnTimer.hasElapsed(time)) {
                  this.clickDutyActive = true;
                  this.clickOffTimer.reset();
               }
            } else {
               this.clickOnTimer.reset();
            }
         } else if (index >= (Integer)this.smartMaxCPSSetting.getValue()) {
            if (time == 0L || this.clickOffTimer.hasElapsed(time)) {
               this.clickDutyActive = false;
               this.clickOnTimer.reset();
            }
         } else {
            this.clickOffTimer.reset();
         }
      }
   }

   private void submitAsync() {
      if (this.atomicBoolean.compareAndSet(false, true)) {
         this.executorService.execute(this::runTargetSearchAsync);
      }
   }

   @Subscribe
   public void onPreTick(PreTickEvent now) {
      if (this.calcMode.getValue() == UpdateClock2.FRAME) {
         if (!isNotInGame() && !mc.player.isSpectator() && !this.isPaused()) {
            long now2 = System.currentTimeMillis();
            if (now2 - this.timeValue >= 10L) {
               this.timeValue = now2;
               this.tickSmartMode();
               this.submitAsync();
            }
         }
      }
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (!isNotInGame() && !mc.player.isSpectator() && !this.isPaused()) {
         if ((Boolean)this.setDeadSetting.getValue()) {
            this.pruneExpired();
         }

         this.countValue = 0;
         this.tickSmartMode();
         if (this.calcMode.getValue() == UpdateClock2.TICK) {
            this.submitAsync();
         }

         long time = this.applyTpsSync((Long)this.breakDelaySetting.getValue());
         if (this.endCrystalEntity != null && (time == 0L || this.stopwatch.hasElapsed(time))) {
            EndCrystalEntity crystal = this.endCrystalEntity;
            this.attackCrystal(crystal.getId(), this.getAttackVec(crystal), this::placeTickIfSequential);
            this.stopwatch.reset();
         }

         this.tickPlace();
      } else {
         this.endCrystalEntity = null;
         this.blockPos = null;
         this.secondaryPlacePos = null;
      }
   }

   private void tickPlace() {
      if (this.blockPos != null && this.countValue < (Integer)this.placeLimitSetting.getValue()) {
         if (this.flagValue) {
            long time = this.targetLowHealth ? (Long)this.lowHealthDelay.getValue() : (Long)this.normalFaceDelay.getValue();
            if (this.facePlaceStopwatch.hasElapsed(time)) {
               this.placeCrystalAt(this.blockPos);
               if (this.isMultiClick() && this.secondaryPlacePos != null && this.countValue < (Integer)this.placeLimitSetting.getValue()) {
                  this.placeCrystalAt(this.secondaryPlacePos);
               }

               this.facePlaceStopwatch.reset();
            }
         } else {
            this.placeCrystalAt(this.blockPos);
            if (this.isMultiClick() && this.secondaryPlacePos != null && this.countValue < (Integer)this.placeLimitSetting.getValue()) {
               this.placeCrystalAt(this.secondaryPlacePos);
            }
         }
      }
   }

   @Subscribe
   public void onPacketInbound(PacketInboundEvent event) {
      if (event.getPacket() instanceof PlaySoundS2CPacket playSoundS2CPacket && playSoundS2CPacket.getSound().value() == SoundEvents.ENTITY_GENERIC_EXPLODE.value()) {
         BlockPos pos = this.blockPos;
         BlockPos pos2 = this.isMultiClick() ? this.secondaryPlacePos : null;
         boolean flag = false;
         if (pos != null) {
            double value = ((double)pos.getX() + 0.5 - playSoundS2CPacket.getX()) * ((double)pos.getX() + 0.5 - playSoundS2CPacket.getX())
               + ((double)pos.getY() + 1.0 - playSoundS2CPacket.getY()) * ((double)pos.getY() + 1.0 - playSoundS2CPacket.getY())
               + ((double)pos.getZ() + 0.5 - playSoundS2CPacket.getZ()) * ((double)pos.getZ() + 0.5 - playSoundS2CPacket.getZ());
            if (value <= 144.0) {
               flag = true;
            }
         }

         if (!flag && pos2 != null) {
            double value2 = ((double)pos2.getX() + 0.5 - playSoundS2CPacket.getX()) * ((double)pos2.getX() + 0.5 - playSoundS2CPacket.getX())
               + ((double)pos2.getY() + 1.0 - playSoundS2CPacket.getY()) * ((double)pos2.getY() + 1.0 - playSoundS2CPacket.getY())
               + ((double)pos2.getZ() + 0.5 - playSoundS2CPacket.getZ()) * ((double)pos2.getZ() + 0.5 - playSoundS2CPacket.getZ());
            if (value2 <= 144.0) {
               flag = true;
            }
         }

         if (flag && mc.player != null) {
            mc.execute(this::placeTickAfterAttack);
            this.mapValue.clear();
         }
      }

      if (event.getPacket() instanceof EntitySpawnS2CPacket entitySpawnS2CPacket) {
         int index = entitySpawnS2CPacket.getEntityId();
         if (index > this.highestEntityId) {
            this.highestEntityId = index;
         }

         if (this.explodeModeSetting.getValue() == SwingType.PACKET && entitySpawnS2CPacket.getEntityType() == EntityType.END_CRYSTAL) {
            Vec3d vec3 = new Vec3d(entitySpawnS2CPacket.getX(), entitySpawnS2CPacket.getY(), entitySpawnS2CPacket.getZ());
            if (mc.player != null
               && mc.player.squaredDistanceTo(vec3) <= (Double)this.breakRangeSetting.getValue() * (Double)this.breakRangeSetting.getValue()) {
               boolean flag2 = false;
               if (this.blockPos != null) {
                  Vec3d vec4 = new Vec3d(
                     (double)this.blockPos.getX() + 0.5, (double)this.blockPos.getY() + 1.0, (double)this.blockPos.getZ() + 0.5
                  );
                  if (vec3.squaredDistanceTo(vec4) <= 1.44) {
                     flag2 = true;
                  }
               }

               if (!flag2 && this.isMultiClick() && this.secondaryPlacePos != null) {
                  Vec3d vec5 = new Vec3d(
                     (double)this.secondaryPlacePos.getX() + 0.5, (double)this.secondaryPlacePos.getY() + 1.0, (double)this.secondaryPlacePos.getZ() + 0.5
                  );
                  if (vec3.squaredDistanceTo(vec5) <= 1.44) {
                     flag2 = true;
                  }
               }

               if (this.blockPos != null && !flag2) {
                  return;
               }

               Vec3d vec6 = this.relaxedRotationSetting.getValue()
                  ? new Vec3d(Math.floor(entitySpawnS2CPacket.getX()) + 0.5, Math.floor(entitySpawnS2CPacket.getY()) - 1.0 + 1.0, Math.floor(entitySpawnS2CPacket.getZ()) + 0.5)
                  : vec3;
               this.attackCrystal(index, vec6, this::placeTickAfterAttackIfSequential);
               if ((Boolean)this.setDeadSetting.getValue()) {
                  this.setDeadExpireTimes.put(index, System.currentTimeMillis() + Math.max(0L, (Long)this.setDeadDelaySetting.getValue()));
               }
            }
         }
      }

      if (event.getPacket() instanceof EntitiesDestroyS2CPacket entitiesDestroyS2CPacket) {
         IntListIterator intListIterator = entitiesDestroyS2CPacket.getEntityIds().iterator();

         while (intListIterator.hasNext()) {
            int index2 = (Integer)intListIterator.next();
            Long value3 = (Long)this.mapValue.remove(index2);
            if (value3 != null) {
               this.clickRateCounter.recordClick();
               this.rollingAverage.addValue((double)(System.currentTimeMillis() - value3));
            }

            this.attackedCrystalIds.remove(index2);
            this.setValue.remove(index2);
            this.setDeadExpireTimes.remove(index2);
         }
      }
   }

   @Subscribe
   public void onEntityAdded(EntityAddedEvent event) {
      if (!isNotInGame() && event.getEntity2() instanceof EndCrystalEntity crystal) {
         boolean flag = this.blockPos != null
            && (crystal.getBlockPos().down().equals(this.blockPos) || crystal.getBoundingBox().intersects(new Box(this.blockPos.up())));
         boolean flag2 = this.isMultiClick()
            && this.secondaryPlacePos != null
            && (crystal.getBlockPos().down().equals(this.secondaryPlacePos) || crystal.getBoundingBox().intersects(new Box(this.secondaryPlacePos.up())));
         if (flag || flag2) {
            this.attackCrystal(crystal.getId(), this.getAttackVec(crystal), this::placeTickAfterCrystalAttackDeferred);
            this.stopwatch.reset();
         }
      }
   }

   private void pruneExpired() {
      if (!this.setDeadExpireTimes.isEmpty() && mc.world != null) {
         long now = System.currentTimeMillis();
         ArrayList<Integer> list = new ArrayList<>();

         for (Entry entry : this.setDeadExpireTimes.entrySet()) {
            if (now >= (Long)entry.getValue()) {
               int index = (Integer)entry.getKey();
               list.add(index);
               Entity entity = mc.world.getEntityById(index);
               if (entity != null) {
                  if (this.setDeadTypeSetting.getValue() == EspMode2.KILL || this.setDeadTypeSetting.getValue() == EspMode2.BOTH) {
                     mc.world.removeEntity(index, net.minecraft.entity.Entity.RemovalReason.KILLED);
                  }

                  if (this.setDeadTypeSetting.getValue() == EspMode2.VISIBILITY || this.setDeadTypeSetting.getValue() == EspMode2.BOTH) {
                     this.setValue.add(index);
                  }
               }
            }
         }

         list.forEach(this.setDeadExpireTimes::remove);
      }
   }

   private void findTargets() {
      if (mc.world != null && mc.player != null) {
         List<PlayerEntity> list = this.findNearbyPlayers();
         if (list.isEmpty()) {
            this.endCrystalEntity = null;
            this.blockPos = null;
            this.secondaryPlacePos = null;
            this.ratio = 0.0;
            this.secondaryPlaceDamage = 0.0;
            this.flagValue = false;
         } else {
            PlayerEntity player = (PlayerEntity)list.get(0);
            float value = this.getTotalHealth(player);
            boolean flag = (double)value <= (Double)this.health.getValue();
            this.targetLowHealth = flag;
            boolean flag2 = (Boolean)this.faceDebug.getValue();
            if (flag2) {
               this.debugPlaceScanCount = 0;
               this.debugNoBaseCount = 0;
               this.debugEntityBlockedCount = 0;
               this.debugPlaceSelfDamageSkips = 0;
               this.debugMinDamageMatches = 0;
               this.debugFacePlaceMatches = 0;
               this.debugWeakDamagePositions = 0;
               this.debugZeroDamagePositions = 0;
               this.debugBreakCandidates = 0;
               this.debugBreakSelfDamageSkips = 0;
               this.debugAttacksSent = 0;
               this.debugMaxSeenDamage = 0.0;
               this.debugBestMinDamage = 0.0;
               this.debugBestFacePlaceDamage = 0.0;
               this.debugBestBreakDamage = 0.0;
               this.debugBestDamagePos = null;
               this.vec = null;
               this.debugFirstCandidatePos = null;
               this.debugFirstCandidateHitVec = null;
            }

            EndCrystalEntity crystal = null;
            double value2 = 0.0;

            try {
               for (Entity entity : mc.world
                  .getEntitiesByClass(EndCrystalEntity.class, mc.player.getBoundingBox().expand((Double)this.breakRangeSetting.getValue()), Entity::isAlive)) {
                  if (!this.attackedCrystalIds.contains(entity.getId())
                     && !this.setValue.contains(entity.getId())
                     && !(mc.player.squaredDistanceTo(entity) > (Double)this.breakRangeSetting.getValue() * (Double)this.breakRangeSetting.getValue())) {
                     Box box = this.predictHitbox(mc.player, this.applyPredictionSelf((Integer)this.predictionBreakSetting.getValue()));
                     float value3 = EntityInventorySnapshot.calcExplosionDamage(mc.world, mc.player, box, entity.getEntityPos(), null, false);
                     if ((double)value3 > (Double)this.maxSelfDamageSetting.getValue()) {
                        if (flag2) {
                           this.debugBreakSelfDamageSkips++;
                        }
                     } else {
                        if (flag2) {
                           this.debugBreakCandidates++;
                        }

                        for (PlayerEntity player2 : list) {
                           Box box3 = this.predictHitbox(player2, (Integer)this.predictionBreakSetting.getValue());
                           float value4 = EntityInventorySnapshot.calcExplosionDamage(mc.world, player2, box3, entity.getEntityPos(), null, false);
                           if (flag2 && (double)value4 > this.debugBestBreakDamage) {
                              this.debugBestBreakDamage = (double)value4;
                           }

                           double value5 = (Double)this.minDamageSetting.getValue();
                           if ((Boolean)this.facePlace.getValue()) {
                              value5 = (Double)this.minFaceDamage.getValue();
                           }

                           if ((double)value4 >= value5 && (double)value4 > value2) {
                              value2 = (double)value4;
                              crystal = (EndCrystalEntity)entity;
                           }
                        }
                     }
                  }
               }
            } catch (Exception cause) {
            }

            BlockPos pos = null;
            double value6 = -9999.0;
            double value7 = 0.0;
            BlockPos pos2 = null;
            double value8 = -9999.0;
            double value9 = 0.0;
            BlockPos pos3 = null;
            double value10 = 0.0;
            BlockPos pos4 = null;
            double value11 = 0.0;

            try {
               BlockPos pos5 = mc.player.getBlockPos();
               int index = (int)Math.ceil((Double)this.placeRangeSetting.getValue());
               double value12 = (Double)this.placeRangeSetting.getValue() * (Double)this.placeRangeSetting.getValue();
               Vec3d vec3 = mc.player.getEyePos();

               for (int i = -index; i <= index; i++) {
                  for (int j = -index; j <= index; j++) {
                     for (int k = -index; k <= index; k++) {
                        BlockPos pos6 = pos5.add(i, j, k);
                        if (!(vec3.squaredDistanceTo(Vec3d.ofCenter(pos6)) > value12)) {
                           if (flag2) {
                              this.debugPlaceScanCount++;
                           }

                           if (!this.canPlaceAt(pos6)) {
                              if (flag2) {
                                 BlockState state = mc.world.getBlockState(pos6);
                                 if (!state.isOf(Blocks.OBSIDIAN) && !state.isOf(Blocks.BEDROCK)) {
                                    this.debugNoBaseCount++;
                                 } else {
                                    this.debugEntityBlockedCount++;
                                 }
                              }
                           } else {
                              Vec3d vec4 = new Vec3d(
                                 (double)pos6.getX() + 0.5, (double)pos6.getY() + 1.0, (double)pos6.getZ() + 0.5
                              );
                              Box box4 = this.predictHitbox(mc.player, this.applyPredictionSelf((Integer)this.predictionPlaceSetting.getValue()));
                              float value13 = EntityInventorySnapshot.calcExplosionDamage(mc.world, mc.player, box4, vec4, null, false);
                              if ((double)value13 > (Double)this.maxSelfDamageSetting.getValue()) {
                                 if (flag2) {
                                    this.debugPlaceSelfDamageSkips++;
                                 }
                              } else {
                                 for (PlayerEntity player3 : list) {
                                    Box box5 = this.predictHitbox(player3, (Integer)this.predictionPlaceSetting.getValue());
                                    float value14 = EntityInventorySnapshot.calcExplosionDamage(mc.world, player3, box5, vec4, null, false);
                                    if (flag2) {
                                       if (this.debugFirstCandidatePos == null) {
                                          this.debugFirstCandidatePos = pos6;
                                          this.debugFirstCandidateHitVec = vec4;
                                       }

                                       if ((double)value14 > this.debugMaxSeenDamage) {
                                          this.debugMaxSeenDamage = (double)value14;
                                          this.debugBestDamagePos = pos6;
                                          this.vec = vec4;
                                       }

                                       if ((double)value14 >= (Double)this.minDamageSetting.getValue()) {
                                          this.debugMinDamageMatches++;
                                          if ((double)value14 > this.debugBestMinDamage) {
                                             this.debugBestMinDamage = (double)value14;
                                          }
                                       } else if ((Boolean)this.facePlace.getValue() && (double)value14 >= (Double)this.minFaceDamage.getValue()) {
                                          this.debugFacePlaceMatches++;
                                          if ((double)value14 > this.debugBestFacePlaceDamage) {
                                             this.debugBestFacePlaceDamage = (double)value14;
                                          }
                                       } else if (value14 > 0.0F) {
                                          this.debugWeakDamagePositions++;
                                       } else {
                                          this.debugZeroDamagePositions++;
                                       }
                                    }

                                    if ((double)value14 >= (Double)this.minDamageSetting.getValue()) {
                                       double value15 = (double)value14;
                                       if (value15 > value6) {
                                          if (pos != null && this.isSamePos(pos6, pos)) {
                                             value8 = value6;
                                             pos2 = pos;
                                             value9 = value7;
                                          }

                                          value6 = value15;
                                          pos = pos6;
                                          value7 = (double)value14;
                                       } else if (value15 > value8 && (pos == null || this.isSamePos(pos, pos6))) {
                                          value8 = value15;
                                          pos2 = pos6;
                                          value9 = (double)value14;
                                       }
                                    }

                                    if ((Boolean)this.facePlace.getValue()
                                       && (double)value14 >= (Double)this.minFaceDamage.getValue()
                                       && (double)value14 < (Double)this.minDamageSetting.getValue()) {
                                       if ((double)value14 > value10) {
                                          if (pos3 != null && this.isSamePos(pos6, pos3)) {
                                             value11 = value10;
                                             pos4 = pos3;
                                          }

                                          value10 = (double)value14;
                                          pos3 = pos6;
                                       } else if ((double)value14 > value11 && (pos3 == null || this.isSamePos(pos3, pos6))) {
                                          value11 = (double)value14;
                                          pos4 = pos6;
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            } catch (Exception caught) {
            }

            boolean flag3 = this.isMultiClick();
            if (pos != null) {
               this.blockPos = pos;
               this.ratio = value7;
               if (flag3 && pos2 != null) {
                  this.secondaryPlacePos = pos2;
                  this.secondaryPlaceDamage = value9;
               } else {
                  this.secondaryPlacePos = null;
                  this.secondaryPlaceDamage = 0.0;
               }

               this.flagValue = false;
            } else if ((Boolean)this.facePlace.getValue() && pos3 != null) {
               this.blockPos = pos3;
               this.ratio = value10;
               if (flag3 && pos4 != null) {
                  this.secondaryPlacePos = pos4;
                  this.secondaryPlaceDamage = value11;
               } else {
                  this.secondaryPlacePos = null;
                  this.secondaryPlaceDamage = 0.0;
               }

               this.flagValue = true;
            } else {
               this.blockPos = null;
               this.ratio = 0.0;
               this.secondaryPlacePos = null;
               this.secondaryPlaceDamage = 0.0;
               this.flagValue = false;
            }

            this.endCrystalEntity = crystal;
            if (flag2) {
               this.logDebug(player, pos, value7, pos3, value10);
            }
         }
      }
   }

   private void logDebug(PlayerEntity now, BlockPos now2, double now3, BlockPos now4, double now5) {
      long now6 = System.currentTimeMillis();
      if (now6 - this.lastDebugLogTime >= 500L) {
         this.lastDebugLogTime = now6;
         String text;
         String text2;
         if (now2 != null) {
            text = "NORMAL";
            text2 = now2.toShortString() + " dmg=" + constantValue.format(now3);
         } else if (now4 != null) {
            text = "FACEPLACE";
            text2 = now4.toShortString() + " dmg=" + constantValue.format(now5);
         } else {
            text = "NONE";
            String text3;
            if (this.debugPlaceScanCount == 0) {
               text3 = "no pos in range";
            } else if (this.debugNoBaseCount + this.debugEntityBlockedCount >= this.debugPlaceScanCount) {
               text3 = "all pos unusable (noBase/entBlk)";
            } else if (this.debugPlaceSelfDamageSkips > 0 && this.debugNoBaseCount + this.debugEntityBlockedCount + this.debugPlaceSelfDamageSkips >= this.debugPlaceScanCount) {
               text3 = "usable pos all self-blocked";
            } else if (this.debugMaxSeenDamage <= 0.0) {
               text3 = "all dmg=0 (exposure/wrong box)";
            } else if (!(Boolean)this.facePlace.getValue()) {
               text3 = "facePlace off";
            } else if (this.debugMaxSeenDamage < (Double)this.minFaceDamage.getValue()) {
               text3 = "max dmg < minFace (" + constantValue.format(this.debugMaxSeenDamage) + ")";
            } else {
               text3 = "no pos passed gates";
            }

            text2 = "(" + text3 + ")";
         }

         String text4;
         if ((Boolean)this.predictionSetting.getValue()) {
            String text5 = String.valueOf(this.predictionPlaceSetting.getValue());
            String text6 = String.valueOf(this.predictionBreakSetting.getValue());
            String text7 = HitboxPredictionUtil.hasRemotePrediction(now, (Integer)this.predictionPlaceSetting.getValue()) ? "Y" : "N";
            String text8 = text6;
            String text9 = text5;
            text4 = "on(p" + text9 + "/b" + text8 + ",snap=" + text7 + ")";
         } else {
            text4 = "off";
         }

         String text10 = text4;
         String text11 = "";
         if ((Boolean)this.predictionSetting.getValue()) {
            Box box = RemotePredictionAccess.getBacktrackBox(now, (Integer)this.predictionPlaceSetting.getValue());
            if (box == null) {
               text11 = " snapBox=none";
            } else {
               double value = (box.minX + box.maxX) * 0.5;
               double value2 = (box.minZ + box.maxZ) * 0.5;
               double value3 = value - now.getX();
               double value4 = box.minY - now.getY();
               double value5 = value2 - now.getZ();
               boolean flag = mc.world != null
                  && mc.world.getBlockState(BlockPos.ofFloored(value, box.minY + 0.1, value2)).blocksMovement();
               String text12 = constantValue.format(value3);
               String text13 = constantValue.format(value4);
               String text14 = constantValue.format(value5);
               int index = flag ? 1 : 0;
               String text15 = text14;
               String text16 = text13;
               String text17 = text12;
               text11 = " snapBox off=(" + text17 + "," + text16 + "," + text15 + ") inBlock=" + index;
            }
         }

         String text18 = "";
         BlockPos pos = this.debugBestDamagePos != null ? this.debugBestDamagePos : this.debugFirstCandidatePos;
         Vec3d vec3 = this.vec != null ? this.vec : this.debugFirstCandidateHitVec;
         if (pos != null && vec3 != null) {
            Box box3 = this.predictionSetting.getValue() ? RemotePredictionAccess.getBacktrackBox(now, (Integer)this.predictionPlaceSetting.getValue()) : null;
            float value6 = EntityInventorySnapshot.calcExplosionDamage(mc.world, now, now.getBoundingBox(), vec3, null, false);
            String text19 = pos.toShortString();
            String text20 = constantValue.format(this.debugMaxSeenDamage);
            String text21 = constantValue.format((double)value6);
            String text22 = box3 != null ? " snapBB=" + formatBox(box3) : "";
            String text23 = formatBox(now.getBoundingBox());
            String text24 = text22;
            String text25 = text21;
            String text26 = text20;
            String text27 = text19;
            text18 = " | cmp pos=" + text27 + " snapDmg=" + text26 + " realDmg=" + text25 + text24 + " realBB=" + text23;
         }

         String text28 = "";
         if (mc.world != null) {
            text28 = " feet="
               + getBlockName(mc.world.getBlockState(now.getBlockPos()))
               + " floor="
               + getBlockName(mc.world.getBlockState(now.getBlockPos().down()));
         }

         StatusEffectInstance statusEffectInstance = now.getStatusEffect(StatusEffects.RESISTANCE);
         String text29 = " diff="
            + (mc.world == null ? "?" : mc.world.getDifficulty().name())
            + " res="
            + (statusEffectInstance == null ? -1 : statusEffectInstance.getAmplifier());
         long time = this.targetLowHealth ? (Long)this.lowHealthDelay.getValue() : (Long)this.normalFaceDelay.getValue();
         long time2 = Math.max(0L, time - this.facePlaceStopwatch.toMillis());
         String text30 = now.getName().getString();
         String text31 = constantValue.format((double)this.getTotalHealth(now));
         String text32 = constantValue.format(this.health.getValue());
         int index2 = this.targetLowHealth ? 1 : 0;
         int index3 = this.facePlace.getValue() ? 1 : 0;
         String text33 = String.valueOf(this.minDamageSetting.getValue());
         String text34 = String.valueOf(this.minFaceDamage.getValue());
         int index4 = this.debugBreakCandidates;
         int index5 = this.debugBreakSelfDamageSkips;
         String text35 = constantValue.format(this.debugBestBreakDamage);
         Double value7 = this.facePlace.getValue() ? (Double)this.minFaceDamage.getValue() : (Double)this.minDamageSetting.getValue();
         int index6 = this.debugAttacksSent;
         int index7 = this.debugPlaceScanCount;
         int index8 = this.debugNoBaseCount;
         int index9 = this.debugEntityBlockedCount;
         int index10 = this.debugPlaceSelfDamageSkips;
         int index11 = this.debugMinDamageMatches;
         String text36 = constantValue.format(this.debugBestMinDamage);
         int index12 = this.debugFacePlaceMatches;
         String text37 = constantValue.format(this.debugBestFacePlaceDamage);
         int index13 = this.debugWeakDamagePositions;
         int index14 = this.debugZeroDamagePositions;
         String text38 = constantValue.format(this.debugMaxSeenDamage);
         int index15 = this.debugCrystalsSent;
         int index16 = this.debugItemSwitchFailures;
         int index17 = this.debugNoSideCount;
         int index18 = this.debugBlockedByCrystalCount;
         int index19 = this.debugPlaceExecuteCalls;
         String text39 = text38;
         int index20 = index14;
         int index21 = index13;
         String text40 = text37;
         int index22 = index12;
         String text41 = text36;
         int index23 = index11;
         int index24 = index10;
         int index25 = index9;
         int index26 = index8;
         int index27 = index7;
         int index28 = index6;
         Double value8 = value7;
         String text42 = text35;
         int index29 = index5;
         int index30 = index4;
         String text43 = text34;
         String text44 = text33;
         int index31 = index3;
         int index32 = index2;
         String text45 = text32;
         String text46 = text31;
         String text47 = text30;
         String text48 = "[CA-face] tgt="
            + text47
            + " hp="
            + text46
            + "/"
            + text45
            + " lowHp="
            + index32
            + " | face="
            + index31
            + " minD="
            + text44
            + " minF="
            + text43
            + " | pred="
            + text10
            + text11
            + text28
            + text29
            + text18
            + " | brk cand="
            + index30
            + " selfSkip="
            + index29
            + " best="
            + text42
            + " need="
            + value8
            + " atk="
            + index28
            + " | place scan="
            + index27
            + " noBase="
            + index26
            + " entBlk="
            + index25
            + " selfSkip="
            + index24
            + " A="
            + index23
            + "("
            + text41
            + ") B="
            + index22
            + "("
            + text40
            + ") weak="
            + index21
            + " zero="
            + index20
            + " maxSeen="
            + text39
            + " | exe calls="
            + index19
            + " blk="
            + index18
            + " noSide="
            + index17
            + " swFail="
            + index16
            + " sent="
            + index15
            + " faceIn="
            + time2
            + "/"
            + time
            + "ms => "
            + text
            + " "
            + text2;
         ChatUtil.removeMessage(Text.literal(text48).formatted(Formatting.GRAY), HashedMessageKey.ofInt(6073835));
         this.debugPlaceExecuteCalls = 0;
         this.debugBlockedByCrystalCount = 0;
         this.debugNoSideCount = 0;
         this.debugItemSwitchFailures = 0;
         this.debugCrystalsSent = 0;
      }
   }

   private static String formatBox(Box box) {
      return constantValue.format(box.minX)
         + "/"
         + constantValue.format(box.minY)
         + "/"
         + constantValue.format(box.minZ)
         + ">"
         + constantValue.format(box.maxX)
         + "/"
         + constantValue.format(box.maxY)
         + "/"
         + constantValue.format(box.maxZ);
   }

   private static Color createColor(Color color, float value) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0, Math.min(255, Math.round((float)color.getAlpha() * value))));
   }

   private static String getBlockName(BlockState state) {
      return Registries.BLOCK.getId(state.getBlock()).toString();
   }

   private boolean isSamePos(BlockPos pos, BlockPos pos2) {
      if (pos == null || pos2 == null) {
         return false;
      } else if (pos.equals(pos2)) {
         return false;
      } else {
         int index = Math.abs(pos.getX() - pos2.getX());
         int index2 = Math.abs(pos.getZ() - pos2.getZ());
         int index3 = Math.abs(pos.getY() - pos2.getY());
         return index == 0 && index2 == 0 && index3 < 3 ? false : Math.max(index, index2) >= 2;
      }
   }

   private void attackCrystalById(int index, Vec3d vec3) {
      this.attackCrystal(index, vec3, null);
   }

   private void attackCrystal(int index, Vec3d vec3, Runnable action) {
      Runnable action2 = () -> this.attackCrystalWithAntiWeakness(index, action);
      this.rotateThenRun(vec3, action2);
   }

   private void sendAttackPackets(int count) {
      for (int i = 0; i < this.attackPacketsSetting.getValue(); i++) {
         mc.player.networkHandler.sendPacket(AttackPacketFactory.lalahack$create(count, false));
         this.swingHand(Hand.MAIN_HAND);
      }

      this.attackedCrystalIds.add(count);
      this.mapValue.put(count, System.currentTimeMillis());
      if ((Boolean)this.setDeadSetting.getValue()) {
         this.setDeadExpireTimes.put(count, System.currentTimeMillis() + Math.max(0L, (Long)this.setDeadDelaySetting.getValue()));
      }
   }

   private void placeCrystalAt(BlockPos pos) {
      if (pos != null && lalahack.LaLaHack.itemSwitchManager != null && mc.world != null) {
         if (!mc.isOnThread()) {
            mc.execute(() -> this.placeCrystalAtAsync(pos));
         } else {
            boolean flag = (Boolean)this.faceDebug.getValue();
            if (flag) {
               this.debugPlaceExecuteCalls++;
            }

            List list = mc.world.getEntitiesByClass(EndCrystalEntity.class, new Box(pos.up()), Entity::isAlive);
            if (!list.isEmpty()) {
               if (flag) {
                  this.debugBlockedByCrystalCount++;
               }

               if ((Boolean)this.breakBlockingCrystal.getValue()) {
                  EndCrystalEntity crystal = (EndCrystalEntity)list.get(0);
                  if (!this.setValue.contains(crystal.getId()) && !this.attackedCrystalIds.contains(crystal.getId())) {
                     this.attackCrystalById(crystal.getId(), this.getAttackVec(crystal));
                     this.stopwatch.reset();
                     this.setValue.add(crystal.getId());
                  }
               }
            } else {
               BlockHitResult hit = new BlockHitResult(
                  new Vec3d((double)pos.getX() + 0.5, (double)pos.getY() + 1.0, (double)pos.getZ() + 0.5),
                  Direction.UP,
                  pos,
                  false
               );
               Runnable action = () -> this.placeCrystalAtHit(hit, pos);
               Vec3d vec3 = new Vec3d((double)pos.getX() + 0.5, (double)pos.getY() + 1.0, (double)pos.getZ() + 0.5);
               this.rotateThenRun(vec3, action);
            }
         }
      }
   }

   private void tickIdPredict() {
      if ((Boolean)this.iDPredict.getValue() && mc.player != null && mc.player.networkHandler != null && this.highestEntityId > 0) {
         int index = (Integer)this.predictPackets.getValue();
         int index2 = (Integer)this.predictOffset.getValue();

         for (int i = 0; i < index; i++) {
            int index3 = this.highestEntityId + index2 + i + 1;
            Entity entity = mc.world != null ? mc.world.getEntityById(index3) : null;
            if (entity == null || entity instanceof EndCrystalEntity) {
               mc.player.networkHandler.sendPacket(AttackPacketFactory.lalahack$create(index3, false));
               this.swingHand(Hand.MAIN_HAND);
               this.attackedCrystalIds.add(index3);
               this.mapValue.put(index3, System.currentTimeMillis());
            }
         }
      }
   }

   private void rotateThenRun(Vec3d vec3, Runnable action) {
      if (action != null) {
         RotateMode rotateMode = this.getRotateMode();
         if (vec3 == null || rotateMode == RotateMode.NONE || lalahack.LaLaHack.rotationManager == null) {
            action.run();
         } else if (rotateMode == RotateMode.C06) {
            lalahack.LaLaHack.rotationManager.rotateOnTick(AimRotation.fromVec(vec3), 600, action);
         } else {
            lalahack.LaLaHack.rotationManager.requestSilentRotationWithMode(AimRotation.fromVec(vec3), action, rotateMode);
         }
      }
   }

   private Vec3d getAttackVec(EndCrystalEntity crystal) {
      if (crystal == null) {
         return null;
      } else if (!(Boolean)this.relaxedRotationSetting.getValue()) {
         return crystal.getBoundingBox().getCenter();
      } else {
         BlockPos pos = crystal.getBlockPos().down();
         return new Vec3d((double)pos.getX() + 0.5, (double)pos.getY() + 1.0, (double)pos.getZ() + 0.5);
      }
   }

   public boolean canPlaceAt(BlockPos pos) {
      return this.canPlaceOn(pos, (Boolean)this.protocol.getValue());
   }

   private boolean canPlaceOn(BlockPos pos, boolean flag) {
      BlockState state = mc.world.getBlockState(pos);
      if (!state.isOf(Blocks.OBSIDIAN) && !state.isOf(Blocks.BEDROCK)) {
         return false;
      } else {
         BlockPos pos2 = pos.up();
         BlockState state2 = mc.world.getBlockState(pos2);
         if (!state2.isAir() && !state2.isOf(Blocks.FIRE)) {
            return false;
         } else if (flag && !mc.world.getBlockState(pos.up(2)).isAir()) {
            return false;
         } else {
            double value = (double)pos.getX();
            double value2 = (double)pos.getY() + 1.0;
            double value3 = (double)pos.getZ();
            double value4 = (double)pos.getX() + 1.0;
            double value5 = (double)pos.getY() + (flag ? 3.0 : 2.0);
            double value6 = (double)pos.getZ() + 1.0;
            Box box = new Box(value, value2, value3, value4, value5, value6);

            for (Entity entity : mc.world.getEntitiesByClass(Entity.class, box, Entity::isAlive)) {
               if (!this.setValue.contains(entity.getId()) && !(entity instanceof ExperienceOrbEntity)) {
                  if (entity instanceof EndCrystalEntity) {
                     if (!(Boolean)this.breakBlockingCrystal.getValue()) {
                        return false;
                     }
                  } else if (entity instanceof ItemEntity) {
                     if ((Boolean)this.itemBlocking.getValue()) {
                        return false;
                     }
                  } else if (entity.getBoundingBox().intersects(box)) {
                     return false;
                  }
               }
            }

            return true;
         }
      }
   }

   private Box predictHitbox(PlayerEntity player, int index) {
      if (player != null && (Boolean)this.predictionSetting.getValue() && index > 0) {
         int index2 = index >= 7 ? 7 : Math.max(0, index);
         Box box = HitboxPredictionUtil.predictHitbox(mc.world, player, index2, defaultMotionPrediction);
         return box == null ? player.getBoundingBox() : box;
      } else {
         return player == null ? null : player.getBoundingBox();
      }
   }

   private int applyPredictionSelf(int index) {
      return this.predictionSelfSetting.getValue() ? index : 0;
   }

   private float getTotalHealth(LivingEntity entity) {
      return entity.getHealth() + entity.getAbsorptionAmount();
   }

   private void swingHand(Hand param1) {
      switch (this.swingMode.getValue().ordinal()) {
         case 0 -> mc.player.swingHand(param1);
         case 1 -> mc.player.swingHand(Hand.MAIN_HAND);
         case 2 -> mc.player.swingHand(Hand.OFF_HAND);
         case 3 -> mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.HandSwingC2SPacket(param1));
         default -> {}
      }
   }

   private List<PlayerEntity> findNearbyPlayers() {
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

   private RotateMode getRotateMode() {
      return switch (this.rotateModeSetting.getValue()) {
         case SMOOTH -> RotateMode.SMOOTH;
         case ONTICK -> RotateMode.ONTICK;
         case C06 -> RotateMode.C06;
         default -> RotateMode.NONE;
      };
   }

   private SwitchMode getSwitchMode() {
      return switch (this.itemSwitchMode.getValue()) {
         case NORMAL -> SwitchMode.NORMAL;
         case SILENT -> SwitchMode.SILENT;
         case INVENTORY -> SwitchMode.INVENTORY;
         default -> SwitchMode.NONE;
      };
   }

   @Subscribe
   @Override
   public void onRender3D(Render3DEvent now) {
      if ((Boolean)this.renderEnabled.getValue() && mc.world != null) {
         long now2 = System.currentTimeMillis();
         long time = (Long)this.damageTextFadeTime.getValue();
         if (time <= 0L) {
            if (this.blockPos != null) {
               this.renderBox(now, this.blockPos, this.ratio, 1.0F);
            }

            if (this.isMultiClick() && this.secondaryPlacePos != null) {
               this.renderBox(now, this.secondaryPlacePos, this.secondaryPlaceDamage, 1.0F);
            }
         } else {
            if (this.blockPos != null) {
               this.damageFadeRecords.put(this.blockPos, new LhDamageRecord(now2, this.ratio));
            }

            if (this.isMultiClick() && this.secondaryPlacePos != null) {
               this.damageFadeRecords.put(this.secondaryPlacePos, new LhDamageRecord(now2, this.secondaryPlaceDamage));
            }

            this.damageFadeRecords.entrySet().removeIf(entry -> this.renderFadingDamageBox(now2, time, now, entry));
         }
      }
   }

   private void renderBox(Render3DEvent event, BlockPos pos, double value, float value2) {
      Render2DUtil.drawBoxOutline(event.getMatrices(), new Box(pos), createColor((Color)this.fill.getValue(), value2));
      Render2DUtil.drawBoxOutlineWithWidth(event.getMatrices(), new Box(pos), createColor((Color)this.boxColor.getValue(), value2), 1.0F);
      if ((Boolean)this.damageText.getValue() && value > 0.0) {
         Color color = (Color)this.textColor.getValue();
         int index = Math.max(0, Math.min(255, Math.round((float)color.getAlpha() * value2)));
         Render2DUtil.drawText3D(
            new Vec3d((double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5),
            constantValue.format(value),
            ((Double)this.damageTextScale.getValue()).floatValue(),
            7.0F,
            index << 24 | color.getRGB() & 16777215,
            true
         );
      }
   }

   private boolean renderFadingDamageBox(long time, long time2, Render3DEvent event, Entry entry) {
      BlockPos pos = (BlockPos)entry.getKey();
      LhDamageRecord lhDamageRecord = (LhDamageRecord)entry.getValue();
      long time3 = time - lhDamageRecord.timeValue;
      if (time3 >= time2) {
         return true;
      } else {
         float value = 1.0F - (float)time3 / (float)time2;
         float value2 = (float)Math.sin((double)value * 3.141592653589793 / 2.0);
         this.renderBox(event, pos, lhDamageRecord.ratio, value2);
         return false;
      }
   }

   private void placeCrystalAtHit(BlockHitResult hit, BlockPos pos) {
      SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(CrystalAuraModule::isEndCrystalItem, this.getSwitchMode(), this);
      if (switchResult.isSuccess()) {
         try {
            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
            this.swingHand(Hand.MAIN_HAND);
            this.countValue++;
            if ((Boolean)this.faceDebug.getValue()) {
               this.debugCrystalsSent++;
            }

            double value = pos.equals(this.blockPos) ? this.ratio : this.secondaryPlaceDamage;
            this.damageFadeRecords.put(pos, new LhDamageRecord(System.currentTimeMillis(), value));
            this.tickIdPredict();
         } finally {
            lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
         }
      } else if ((Boolean)this.faceDebug.getValue()) {
         this.debugItemSwitchFailures++;
      }
   }

   private static boolean isEndCrystalItem(ItemStack stack) {
      return stack.isOf(Items.END_CRYSTAL);
   }

   private void placeCrystalAtAsync(BlockPos pos) {
      this.placeCrystalAt(pos);
   }

   private void attackCrystalWithAntiWeakness(int index, Runnable action) {
      boolean flag = (Boolean)this.antiWeakness.getValue() && mc.player.hasStatusEffect(StatusEffects.WEAKNESS);
      if (flag) {
         SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(CrystalAuraModule::isSwordItem, this.getSwitchMode(), this);
         if (switchResult.isSuccess()) {
            try {
               this.sendAttackPackets(index);
            } finally {
               lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
            }
         }
      } else {
         this.sendAttackPackets(index);
      }

      if ((Boolean)this.faceDebug.getValue()) {
         this.debugAttacksSent++;
      }

      if (action != null) {
         action.run();
      }
   }

   private static boolean isSwordItem(ItemStack stack) {
      return stack.isIn(ItemTags.SWORDS);
   }

   private void placeTickAfterCrystalAttackDeferred() {
      if (this.sequentialSetting.getValue() == RotationStrictness.STRONG) {
         mc.execute(this::placeTickAfterCrystalAttack);
      }
   }

   private void placeTickAfterCrystalAttack() {
      if (this.isEnabled() && this.countValue < (Integer)this.placeLimitSetting.getValue()) {
         this.tickPlace();
      }
   }

   private void placeTickAfterAttackIfSequential() {
      if (this.sequentialSetting.getValue() == RotationStrictness.STRONG) {
         mc.execute(this::placeTickAfterAttackDeferred);
      }
   }

   private void placeTickAfterAttackDeferred() {
      if (this.isEnabled() && this.countValue < (Integer)this.placeLimitSetting.getValue()) {
         this.tickPlace();
      }
   }

   private void placeTickAfterAttack() {
      if (this.isEnabled() && this.countValue < (Integer)this.placeLimitSetting.getValue()) {
         this.tickPlace();
      }
   }

   private void placeTickIfSequential() {
      if (this.sequentialSetting.getValue() == RotationStrictness.STRONG) {
         this.tickPlace();
      }
   }

   private void runTargetSearchAsync() {
      try {
         this.findTargets();
      } catch (Throwable cause) {
         this.atomicBoolean.set(false);
         return;
      }

      this.atomicBoolean.set(false);
   }

   private boolean textScaleVisibility(Double value) {
      return this.pageSetting.getValue() == FeatureToggle.RENDER && (Boolean)this.renderEnabled.getValue() && (Boolean)this.damageText.getValue();
   }

   private boolean textColorVisibility(Color color) {
      return this.pageSetting.getValue() == FeatureToggle.RENDER && (Boolean)this.renderEnabled.getValue() && (Boolean)this.damageText.getValue();
   }

   private boolean damageTextVisibility(Boolean value) {
      return this.pageSetting.getValue() == FeatureToggle.RENDER && (Boolean)this.renderEnabled.getValue();
   }

   private boolean fadeTimeVisibility(Long value) {
      return this.pageSetting.getValue() == FeatureToggle.RENDER && (Boolean)this.renderEnabled.getValue();
   }

   private boolean boxVisibility(Color color) {
      return this.pageSetting.getValue() == FeatureToggle.RENDER && (Boolean)this.renderEnabled.getValue();
   }

   private boolean fillVisibility(Color color) {
      return this.pageSetting.getValue() == FeatureToggle.RENDER && (Boolean)this.renderEnabled.getValue();
   }

   private boolean renderVisibility(Boolean value) {
      return this.pageSetting.getValue() == FeatureToggle.RENDER;
   }

   private boolean regearPauseVisibility(Boolean value) {
      return this.pageSetting.getValue() == FeatureToggle.PAUSE;
   }

   private boolean pushPauseHealthVisibility(Double value) {
      return this.pageSetting.getValue() == FeatureToggle.PAUSE && (Boolean)this.pauseWhenPushed.getValue();
   }

   private boolean pushPauseVisibility(Boolean value) {
      return this.pageSetting.getValue() == FeatureToggle.PAUSE;
   }

   private boolean macePauseVisibility(Boolean value) {
      return this.pageSetting.getValue() == FeatureToggle.PAUSE;
   }

   private boolean antiWeaknessVisibility(Boolean value) {
      return this.pageSetting.getValue() == FeatureToggle.PAUSE;
   }

   private boolean swingModeVisibility(SwingMode10 swingMode10) {
      return this.pageSetting.getValue() == FeatureToggle.PAUSE;
   }

   private boolean switchModeVisibility(SwitchMode4 switchMode42) {
      return this.pageSetting.getValue() == FeatureToggle.PAUSE;
   }

   private boolean spoofOnlyWorkingVisibility(Boolean value) {
      return this.pageSetting.getValue() == FeatureToggle.PAUSE && this.offhandSpoof.getValue() != OffhandItem2.OFF;
   }

   private boolean itemSpoofVisibility(OffhandItem2 offhandItem2) {
      return this.pageSetting.getValue() == FeatureToggle.PAUSE;
   }

   private boolean faceDebugVisibility(Boolean value) {
      return this.pageSetting.getValue() == FeatureToggle.FACEPLACE;
   }

   private boolean lowHealthDelayVisibility(Long value) {
      return this.pageSetting.getValue() == FeatureToggle.FACEPLACE && (Boolean)this.facePlace.getValue();
   }

   private boolean normalFaceDelayVisibility(Long value) {
      return this.pageSetting.getValue() == FeatureToggle.FACEPLACE && (Boolean)this.facePlace.getValue();
   }

   private boolean faceHealthVisibility(Double value) {
      return this.pageSetting.getValue() == FeatureToggle.FACEPLACE && (Boolean)this.facePlace.getValue();
   }

   private boolean minFaceDamageVisibility(Double value) {
      return this.pageSetting.getValue() == FeatureToggle.FACEPLACE && (Boolean)this.facePlace.getValue();
   }

   private boolean facePlaceVisibility(Boolean value) {
      return this.pageSetting.getValue() == FeatureToggle.FACEPLACE;
   }

   private boolean calcModeVisibility(UpdateClock2 updateClock2) {
      return this.pageSetting.getValue() == FeatureToggle.PLACE;
   }

   private boolean itemBlockingVisibility(Boolean value) {
      return this.pageSetting.getValue() == FeatureToggle.PLACE;
   }

   private boolean breakBlockingCrystalVisibility(Boolean value) {
      return this.pageSetting.getValue() == FeatureToggle.PLACE;
   }

   private boolean predictOffsetVisibility(Integer integer) {
      return this.pageSetting.getValue() == FeatureToggle.PLACE && (Boolean)this.iDPredict.getValue();
   }

   private boolean predictPacketsVisibility(Integer integer) {
      return this.pageSetting.getValue() == FeatureToggle.PLACE && (Boolean)this.iDPredict.getValue();
   }

   private boolean idPredictVisibility(Boolean value) {
      return this.pageSetting.getValue() == FeatureToggle.PLACE;
   }

   private boolean protocolVisibility(Boolean value) {
      return this.pageSetting.getValue() == FeatureToggle.PLACE;
   }

   private boolean placeLimitVisibility(Integer integer) {
      return this.pageSetting.getValue() == FeatureToggle.PLACE;
   }

   private boolean placeRangeVisibility(Double value) {
      return this.pageSetting.getValue() == FeatureToggle.PLACE;
   }

   private boolean smartDelayVisibility(Long value) {
      return this.pageSetting.getValue() == FeatureToggle.PLACE && this.posModeSetting.getValue() == ClickMode.SMART;
   }

   private boolean smartMaxCpsVisibility(Integer integer) {
      return this.pageSetting.getValue() == FeatureToggle.PLACE && this.posModeSetting.getValue() == ClickMode.SMART;
   }

   private boolean smartMinCpsVisibility(Integer integer) {
      return this.pageSetting.getValue() == FeatureToggle.PLACE && this.posModeSetting.getValue() == ClickMode.SMART;
   }

   private boolean posModeVisibility(ClickMode clickMode) {
      return this.pageSetting.getValue() == FeatureToggle.PLACE;
   }

   private boolean sequentialVisibility(RotationStrictness rotationStrictness) {
      return this.pageSetting.getValue() == FeatureToggle.PLACE;
   }

   private boolean tpsSyncVisibility(Boolean value) {
      return this.pageSetting.getValue() == FeatureToggle.BREAK;
   }

   private boolean setDeadTypeVisibility(EspMode2 espMode2) {
      return this.pageSetting.getValue() == FeatureToggle.BREAK && (Boolean)this.setDeadSetting.getValue();
   }

   private boolean setDeadDelayVisibility(Long value) {
      return this.pageSetting.getValue() == FeatureToggle.BREAK && (Boolean)this.setDeadSetting.getValue();
   }

   private boolean setDeadVisibility(Boolean value) {
      return this.pageSetting.getValue() == FeatureToggle.BREAK;
   }

   private boolean attackPacketsVisibility(Integer integer) {
      return this.pageSetting.getValue() == FeatureToggle.BREAK;
   }

   private boolean breakDelayVisibility(Long value) {
      return this.pageSetting.getValue() == FeatureToggle.BREAK;
   }

   private boolean breakRangeVisibility(Double value) {
      return this.pageSetting.getValue() == FeatureToggle.BREAK;
   }

   private boolean explodeModeVisibility(SwingType swingType) {
      return this.pageSetting.getValue() == FeatureToggle.BREAK;
   }

   private boolean relaxedRotationVisibility(Boolean value) {
      return this.pageSetting.getValue() == FeatureToggle.ROTATION && this.rotateModeSetting.getValue() != RotateMode2.NONE;
   }

   private boolean rotateModeVisibility(RotateMode2 rotateMode2) {
      return this.pageSetting.getValue() == FeatureToggle.ROTATION;
   }

   private boolean maxSelfDamageVisibility(Double value) {
      return this.pageSetting.getValue() == FeatureToggle.MAIN;
   }

   private boolean minDamageVisibility(Double value) {
      return this.pageSetting.getValue() == FeatureToggle.MAIN;
   }

   private boolean multitaskVisibility(Boolean value) {
      return this.pageSetting.getValue() == FeatureToggle.MAIN;
   }

   private boolean predictionSelfVisibility(Boolean value) {
      return this.pageSetting.getValue() == FeatureToggle.MAIN && (Boolean)this.predictionSetting.getValue();
   }

   private boolean predictionBreakVisibility(Integer integer) {
      return this.pageSetting.getValue() == FeatureToggle.MAIN && (Boolean)this.predictionSetting.getValue();
   }

   private boolean predictionPlaceVisibility(Integer integer) {
      return this.pageSetting.getValue() == FeatureToggle.MAIN && (Boolean)this.predictionSetting.getValue();
   }

   private boolean predictionVisibility(Boolean value) {
      return this.pageSetting.getValue() == FeatureToggle.MAIN;
   }

   private boolean targetRangeVisibility(Double value) {
      return this.pageSetting.getValue() == FeatureToggle.MAIN;
   }

   private static Thread calcThreadFactory(Runnable action) {
      Thread thread = new Thread(action, "CrystalAura-Calc-Thread");
      thread.setDaemon(true);
      return thread;
   }
}
