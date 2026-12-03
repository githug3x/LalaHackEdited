package lalahack.mod.modules.combat;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.AmbientEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.entity.EntityPose;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.Tameable;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.lifecycle.EntityAddedEvent;
import lalahack.api.events.render.Render3DEvent;
import lalahack.api.events.world.EntityRemoveEvent;
import lalahack.api.events.world.PacketSendEvent;
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.mod.modules.player.SpeedMineModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.placement.CrystalPlacementCandidate;
import lalahack.mod.settings.enums.combat.placement.OffhandItem;
import lalahack.mod.settings.enums.combat.rotation.swing.SwingMode8;
import lalahack.mod.settings.enums.combat.rotation.switching.general.SwitchMode11;
import lalahack.mod.settings.enums.general.PoseKind;
import lalahack.mod.settings.enums.player.SortMetric;
import lalahack.mod.settings.enums.player.SortMetric_0623;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.mod.settings.enums.ui.ModuleOption4;
import lalahack.util.domain.common.game_state.MiningState;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.domain.movement.RotationMode;
import lalahack.util.domain.world.BlockUtil;
import lalahack.util.entity.combat.AttackPacketFactory;
import lalahack.util.entity.combat.CrystalDamageResult;
import lalahack.util.entity.combat.CrystalPlacementInfo;
import lalahack.util.entity.combat.CrystalTarget;
import lalahack.util.entity.combat.EntityHitboxSnapshot;
import lalahack.util.entity.combat.HitboxPredictionUtil;
import lalahack.util.entity.player.EntityInventorySnapshot;
import lalahack.util.misc.game.MotionPrediction;
import lalahack.util.misc.game.SimulatedCrystal;
import lalahack.util.render.effects.EspMode;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.enums.SwitchResult;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public final class AutoCrystalModule extends Module {
   public static AutoCrystalModule autoCrystalModule;
   public final Setting<ModuleOption4> pageSetting = this.addEnum("Page", ModuleOption4.MAIN);
   public final Setting<RotateMode> rotateModeSetting = this.addEnum("RotateMode", RotateMode.DEFAULT);
   public final Setting<Boolean> relaxedRotationSetting = this.addBoolean("RelaxedRotation", false);
   public final Setting<Boolean> feetLevelPrioritySetting = this.addBoolean("FeetLevelPriority", true);
   public final Setting<Boolean> ignoreYSetting = this.addBoolean("IgnoreY", false);
   public final Setting<Double> ignoreYYSetting = this.addNumber("IgnoreYY", 61.0, -64.0, 330.0, 1.0);
   public final Setting<Boolean> terrainSetting = this.addBoolean("Terrain", false);
   public final Setting<SortMetric_0623> calculationSetting = this.addEnum("Calculation", SortMetric_0623.DAMAGE);
   public final Setting<SortMetric> evaluationSetting = this.addEnum("Evaluation", SortMetric.DAMAGE);
   public final Setting<Double> minDamageSetting = this.addNumber("MinDamage", 6.0, 0.1, 36.0, 0.1);
   public final Setting<Double> maxSelfDamageSetting = this.addNumber("MaxSelfDamage", 12.0, 0.1, 36.0, 0.1);
   public final Setting<Float> balanceSetting = this.addNumber("Balance", 2.0F, 0.1F, 10.0F, 0.1F);
   public final Setting<Float> factorSetting = this.addNumber("Factor", 2.0F, 0.1F, 10.0F, 0.1F);
   public final Setting<Boolean> suicideSetting = this.addBoolean("Suicide", false);
   public final Setting<Integer> placeAttemptsSetting = this.addNumber("PlaceAttempts", 1, 1, 20);
   public final Setting<PoseKind> placeTypeSetting = this.addEnum("PlaceType", PoseKind.STANDING);
   public final Setting<Double> placeRangeSetting = this.addNumber("PlaceRange", 4.2, 0.0, 6.0, 0.01);
   public final Setting<Double> placeWallRangeSetting = this.addNumber("PlaceWallRange", 4.2, 0.0, 6.0, 0.01);
   public final Setting<Long> placeDelaySetting = this.addNumber("PlaceDelay", 0L, 0L, 500L, 1L);
   public final Setting<Integer> placeMultipointSetting = this.addNumber("PlaceMultipoint", 0, 0, 16);
   public final Setting<SwingMode8> placeSwingSetting = this.addEnum("PlaceSwing", SwingMode8.AUTO);
   public final Setting<Integer> breakAttempts;
   public final Setting<PoseKind> breakType;
   public final Setting<Double> breakRange;
   public final Setting<Double> breakWallRange;
   public final Setting<Long> breakDelay;
   public final Setting<Integer> breakMultipoint;
   public final Setting<SwingMode8> breakSwing;
   public final Setting<Boolean> setDead;
   public final Setting<Long> setDeadTime;
   public final Setting<EspMode> setDeadType;
   public final Setting<Long> attack;
   public final Setting<Long> stuck;
   public final Setting<Long> replace;
   public final Setting<Boolean> friendProtect;
   public final Setting<Float> friendProtectDamage;
   public final Setting<RotationMode> antiWeaknessMode;
   public final Setting<Integer> ticks;
   public final Setting<Boolean> inhibit;
   public final Setting<MiningState> addons;
   public final Setting<Boolean> outplace;
   public final Setting<Float> outplaceDamage;
   public final Setting<Boolean> outplaceFriends;
   public final Setting<Boolean> items;
   public final Setting<Integer> itemsQuantity;
   public final Setting<Double> itemsRange;
   public final Setting<Boolean> deflector;
   public final Setting<Float> deflectorDamage;
   public final Setting<Float> deflectorReduction;
   public final Setting<Boolean> multiTask;
   public final Setting<Boolean> macePause;
   public final Setting<Boolean> pushPause;
   public final Setting<Double> pushPauseHealth;
   public final Setting<Boolean> regearPause;
   public final Setting<Boolean> basePlace;
   public final Setting<Double> basePlaceRange;
   public final Setting<Long> baseDelay;
   public final Setting<Double> baseMin;
   public final Setting<Double> baseMax;
   public final Setting<Double> overrideMax;
   public final Setting<Boolean> baseBalance;
   public final Setting<Boolean> onlyBelow;
   public final Setting<Boolean> detectMining;
   public final Setting<SwitchMode11> swapModeSetting;
   public final Setting<OffhandItem> itemSpoof;
   public final Setting<Boolean> spoofOnlyWorking;
   public final Setting<Boolean> simulate;
   public final Setting<Integer> simulateTicks;
   public final Setting<Integer> simulateSteps;
   public final Setting<Boolean> sound;
   public final Setting<Boolean> faceplace;
   public final Setting<Double> faceplaceHealth;
   public final Setting<Double> armor;
   public final Setting<Boolean> idle;
   public final Setting<Boolean> collide;
   public final Setting<Boolean> prediction;
   public final Setting<Integer> predictionPlace;
   public final Setting<Integer> predictionBreak;
   public final Setting<Boolean> predictionSelf;
   public final Setting<Boolean> extend;
   public final Setting<Boolean> dynamic;
   public final Setting<Long> max;
   public final Setting<Integer> packets;
   public final Setting<Integer> offset;
   public final Setting<Boolean> invisibles;
   public final Setting<Boolean> players;
   public final Setting<Boolean> hostiles;
   public final Setting<Boolean> animals;
   public final Setting<Boolean> neutral;
   public final Setting<Double> mineProgress;
   public final Setting<Boolean> ignoreDrops;
   public final Setting<Boolean> render;
   public final Setting<Color> renderBox;
   public final Setting<Color> renderLine;
   public final Setting<Float> renderWidth;
   public final Setting<Boolean> fade;
   public final Setting<Boolean> fadeAll;
   public final Setting<Long> fadeTime;
   public final Setting<Boolean> renderDamage;
   public final Setting<Color> damageColor;
   public final Setting<Boolean> font;
   public final Setting<Float> scale;
   private final StopwatchTimer stopwatch;
   private final StopwatchTimer breakTimer;
   private final StopwatchTimer replaceTimer;
   private final StopwatchTimer basePlaceTimer;
   private final StopwatchTimer recalcTimer;
   private final StopwatchTimer fadeTimer;
   private final DecimalFormat decimalFormat;
   private final Set<Integer> setValue;
   private final Set<Integer> attackedCrystalIds;
   private final Map<Integer, Long> mapValue;
   private final Map<Integer, Long> crystalExpiryTimes;
   private final Map<Integer, Long> crystalAttackTimes;
   private int countValue;
   private final List<SimulatedCrystal> listValue;
   private static final List<BlockPos> nearbyBasePositions = collectNearbyPositions();
   private boolean flagValue;
   private CrystalPlacementCandidate crystalPlacementCandidate;
   private CrystalPlacementCandidate existingCrystalFaceplaceCandidate;
   private CrystalPlacementCandidate existingCrystalCandidate;
   private CrystalPlacementCandidate newCrystalFaceplaceCandidate;
   private EndCrystalEntity endCrystalEntity;
   private LivingEntity livingEntity;
   private float amount;
   private float selfDamage;
   private BlockPos blockPos;
   private boolean ignoreBaseDelay;
   private Vec3d vec;
   private Vec3d renderPos;
   private double ratio;
   private boolean placementPaused;
   private boolean attackedThisTick;

   public AutoCrystalModule() {
      super("AutoCrystal", "Forever & EarthHack hybrid high-performance AutoCrystal.", Category.COMBAT);
      this.breakAttempts = this.addNumber("BreakAttempts", 1, 1, 20);
      this.breakType = this.addEnum("BreakType", PoseKind.STANDING);
      this.breakRange = this.addNumber("BreakRange", 3.0, 0.0, 6.0, 0.01);
      this.breakWallRange = this.addNumber("BreakWallRange", 3.0, 0.0, 6.0, 0.01);
      this.breakDelay = this.addNumber("BreakDelay", 0L, 0L, 500L, 1L);
      this.breakMultipoint = this.addNumber("BreakMultipoint", 0, 0, 16);
      this.breakSwing = this.addEnum("BreakSwing", SwingMode8.AUTO);
      this.setDead = this.addBoolean("SetDead", false);
      this.setDeadTime = this.addNumber("SetDeadTime", 50L, 0L, 1000L, 1L);
      this.setDeadType = this.addEnum("SetDeadType", EspMode.VISIBILITY);
      this.attack = this.addNumber("Attack", 100L, 0L, 500L, 1L);
      this.stuck = this.addNumber("Stuck", 1500L, 0L, 5000L, 1L);
      this.replace = this.addNumber("Replace", 25L, -1L, 250L, 1L);
      this.friendProtect = this.addBoolean("FriendProtect", false);
      this.friendProtectDamage = this.addNumber("FriendProtectDamage", 10.0F, 0.1F, 36.0F, 0.1F);
      this.antiWeaknessMode = this.addEnum("AntiWeaknessMode", RotationMode.OFF);
      this.ticks = this.addNumber("Ticks", 0, 0, 10);
      this.inhibit = this.addBoolean("Inhibit", false);
      this.addons = this.addEnum("Addons", MiningState.NONE);
      this.outplace = this.addBoolean("Outplace", false);
      this.outplaceDamage = this.addNumber("OutplaceDamage", 6.0F, 1.0F, 12.0F, 0.1F);
      this.outplaceFriends = this.addBoolean("OutplaceFriends", false);
      this.items = this.addBoolean("Items", false);
      this.itemsQuantity = this.addNumber("ItemsQuantity", 8, 1, 64);
      this.itemsRange = this.addNumber("ItemsRange", 4.0, 0.1, 6.0, 0.01);
      this.deflector = this.addBoolean("Deflector", false);
      this.deflectorDamage = this.addNumber("DeflectorDamage", 8.0F, 0.1F, 16.0F, 0.1F);
      this.deflectorReduction = this.addNumber("DeflectorReduction", 2.0F, 1.0F, 10.0F, 0.1F);
      this.multiTask = this.addBoolean("MultiTask", false);
      this.macePause = this.addBoolean("MacePause", false, "Pauses AutoCrystal while MaceGod is enabled.");
      this.pushPause = this.addBoolean("PushPause", true, "Pauses AutoCrystal while HoleKick is pushing.");
      this.pushPauseHealth = this.addNumber("PushPauseHealth", -1.0, -1.0, 36.0, 0.5);
      this.regearPause = this.addBoolean("RegearPause", true, "Pauses AutoCrystal while AutoRegear is enabled.");
      this.basePlace = this.addBoolean("BasePlace", true);
      this.basePlaceRange = this.addNumber("BasePlaceRange", 5.0, 0.0, 6.0, 0.01);
      this.baseDelay = this.addNumber("BaseDelay", 500L, 0L, 5000L, 10L);
      this.baseMin = this.addNumber("BaseMin", 6.0, 0.0, 36.0, 0.1);
      this.baseMax = this.addNumber("BaseMax", 12.0, 0.0, 36.0, 0.1);
      this.overrideMax = this.addNumber("OverrideMax", 8.0, 0.0, 36.0, 0.1);
      this.baseBalance = this.addBoolean("BaseBalance", true);
      this.onlyBelow = this.addBoolean("OnlyBelow", true);
      this.detectMining = this.addBoolean("DetectMining", true);
      this.swapModeSetting = this.addEnum("SwitchMode", SwitchMode11.DEFAULT);
      this.itemSpoof = this.addEnum("ItemSpoof", OffhandItem.OFF);
      this.spoofOnlyWorking = this.addBoolean("SpoofOnlyWorking", true);
      this.simulate = this.addBoolean("Simulate", false);
      this.simulateTicks = this.addNumber("SimulateTicks", 0, 0, 100);
      this.simulateSteps = this.addNumber("Steps", 0, 0, 100);
      this.sound = this.addBoolean("Sound", false);
      this.faceplace = this.addBoolean("Faceplace", true);
      this.faceplaceHealth = this.addNumber("FaceplaceHealth", 10.0, 0.0, 36.0, 0.1);
      this.armor = this.addNumber("Armor", 7.5, 0.0, 100.0, 0.1);
      this.idle = this.addBoolean("Idle", false);
      this.collide = this.addBoolean("Collide", false);
      this.prediction = this.addBoolean("Prediction", false);
      this.predictionPlace = this.addNumber("PredictionPlace", 2, 0, 7);
      this.predictionBreak = this.addNumber("PredictionBreak", 0, 0, 7);
      this.predictionSelf = this.addBoolean("PredictionSelf", false);
      this.extend = this.addBoolean("Extend", false);
      this.dynamic = this.addBoolean("Dynamic", false);
      this.max = this.addNumber("Max", 500L, 50L, 3000L, 1L);
      this.packets = this.addNumber("Packets", 1, 1, 40);
      this.offset = this.addNumber("Offset", 0, 0, 20);
      this.invisibles = this.addBoolean("Invisibles", true);
      this.players = this.addBoolean("Players", true);
      this.hostiles = this.addBoolean("Hostiles", false);
      this.animals = this.addBoolean("Animals", false);
      this.neutral = this.addBoolean("Neutral", false);
      this.mineProgress = this.addNumber("MineProgress", 90.0, 0.0, 100.0, 1.0);
      this.ignoreDrops = this.addBoolean("IgnoreDrops", true);
      this.render = this.addBoolean("Render", true);
      this.renderBox = this.addColor("RenderBox", 255, 255, 255, 100);
      this.renderLine = this.addColor("RenderLine", 255, 255, 255, 255);
      this.renderWidth = this.addNumber("RenderWidth", 1.0F, 0.0F, 2.0F, 0.01F);
      this.fade = this.addBoolean("Fade", false);
      this.fadeAll = this.addBoolean("FadeAll", false);
      this.fadeTime = this.addNumber("FadeTime", 250L, 0L, 1000L, 1L);
      this.renderDamage = this.addBoolean("Damage", true);
      this.damageColor = this.addColor("DamageColor", Color.WHITE);
      this.font = this.addBoolean("Font", false);
      this.scale = this.addNumber("Scale", 1.0F, 0.1F, 3.0F, 0.1F);
      this.stopwatch = new StopwatchTimer();
      this.breakTimer = new StopwatchTimer();
      this.replaceTimer = new StopwatchTimer();
      this.basePlaceTimer = new StopwatchTimer();
      this.recalcTimer = new StopwatchTimer();
      this.fadeTimer = new StopwatchTimer();
      this.decimalFormat = new DecimalFormat("0.0");
      this.setValue = new HashSet<>();
      this.attackedCrystalIds = new HashSet<>();
      this.mapValue = new HashMap<>();
      this.crystalExpiryTimes = new HashMap<>();
      this.crystalAttackTimes = new HashMap<>();
      this.listValue = new ArrayList<>();
      this.flagValue = true;
      this.ignoreBaseDelay = true;
      autoCrystalModule = this;
      this.buildSettings();
   }

   private void buildSettings() {
      Setting[] value = new Setting[]{
         this.rotateModeSetting,
         this.relaxedRotationSetting,
         this.feetLevelPrioritySetting,
         this.ignoreYSetting,
         this.ignoreYYSetting,
         this.terrainSetting,
         this.calculationSetting,
         this.evaluationSetting,
         this.minDamageSetting,
         this.maxSelfDamageSetting,
         this.balanceSetting,
         this.factorSetting,
         this.suicideSetting,
         this.placeAttemptsSetting,
         this.placeTypeSetting,
         this.placeRangeSetting,
         this.placeWallRangeSetting,
         this.placeDelaySetting,
         this.placeMultipointSetting,
         this.placeSwingSetting,
         this.breakAttempts,
         this.breakType,
         this.breakRange,
         this.breakWallRange,
         this.breakDelay,
         this.breakMultipoint,
         this.breakSwing,
         this.setDead,
         this.setDeadTime,
         this.setDeadType,
         this.attack,
         this.stuck,
         this.replace,
         this.friendProtect,
         this.friendProtectDamage,
         this.antiWeaknessMode,
         this.ticks,
         this.inhibit,
         this.addons,
         this.outplace,
         this.outplaceDamage,
         this.outplaceFriends,
         this.items,
         this.itemsQuantity,
         this.itemsRange,
         this.deflector,
         this.deflectorDamage,
         this.deflectorReduction,
         this.multiTask,
         this.macePause,
         this.pushPause,
         this.pushPauseHealth,
         this.regearPause,
         this.swapModeSetting,
         this.itemSpoof,
         this.spoofOnlyWorking,
         this.simulate,
         this.simulateTicks,
         this.simulateSteps,
         this.sound,
         this.faceplace,
         this.faceplaceHealth,
         this.armor,
         this.idle,
         this.collide,
         this.basePlace,
         this.basePlaceRange,
         this.baseDelay,
         this.baseMin,
         this.baseMax,
         this.overrideMax,
         this.baseBalance,
         this.onlyBelow,
         this.detectMining,
         this.prediction,
         this.predictionPlace,
         this.predictionBreak,
         this.predictionSelf,
         this.extend,
         this.dynamic,
         this.max,
         this.packets,
         this.offset,
         this.invisibles,
         this.players,
         this.hostiles,
         this.animals,
         this.neutral,
         this.mineProgress,
         this.ignoreDrops
      };

      for (Setting setting : value) {
         setting.setVisibility(this::mainPageVisible);
      }

      this.rotateModeSetting.setVisibility(this::rotateModeVisible);
      this.relaxedRotationSetting.setVisibility(this::relaxedRotationVisible);
      this.feetLevelPrioritySetting.setVisibility(this::feetLevelPriorityVisible);
      this.ignoreYSetting.setVisibility(this::ignoreYVisible);
      this.ignoreYYSetting.setVisibility(this::ignoreYYVisible);
      this.terrainSetting.setVisibility(this::terrainVisible);
      this.calculationSetting.setVisibility(this::calculationVisible);
      this.evaluationSetting.setVisibility(this::evaluationVisible);
      this.minDamageSetting.setVisibility(this::minDamageVisible);
      this.maxSelfDamageSetting.setVisibility(this::maxSelfDamageVisible);
      this.balanceSetting.setVisibility(this::balanceVisible);
      this.factorSetting.setVisibility(this::factorVisible);
      this.suicideSetting.setVisibility(this::suicideVisible);

      for (Setting setting2 : new Setting[]{
         this.placeAttemptsSetting,
         this.placeTypeSetting,
         this.placeRangeSetting,
         this.placeWallRangeSetting,
         this.placeDelaySetting,
         this.placeMultipointSetting,
         this.placeSwingSetting,
         this.breakAttempts,
         this.breakType,
         this.breakRange,
         this.breakWallRange,
         this.breakDelay,
         this.breakMultipoint,
         this.breakSwing
      }) {
         setting2.setVisibility(this::placeBreakVisible);
      }

      for (Setting setting3 : new Setting[]{
         this.setDead,
         this.setDeadTime,
         this.setDeadType,
         this.attack,
         this.stuck,
         this.replace,
         this.friendProtect,
         this.friendProtectDamage,
         this.antiWeaknessMode,
         this.ticks,
         this.inhibit,
         this.addons,
         this.outplace,
         this.outplaceDamage,
         this.outplaceFriends,
         this.items,
         this.itemsQuantity,
         this.itemsRange,
         this.deflector,
         this.deflectorDamage,
         this.deflectorReduction,
         this.multiTask,
         this.macePause,
         this.pushPause,
         this.pushPauseHealth,
         this.regearPause,
         this.swapModeSetting,
         this.itemSpoof,
         this.spoofOnlyWorking,
         this.simulate,
         this.simulateTicks,
         this.simulateSteps,
         this.sound,
         this.invisibles,
         this.players,
         this.hostiles,
         this.animals,
         this.neutral,
         this.mineProgress,
         this.ignoreDrops
      }) {
         setting3.setVisibility(this::breakMiscVisible);
      }

      this.itemSpoof.setVisibility(this::itemSpoofVisible);
      this.spoofOnlyWorking.setVisibility(this::spoofOnlyWorkingVisible);

      for (Setting setting4 : new Setting[]{
         this.faceplace,
         this.faceplaceHealth,
         this.armor,
         this.idle,
         this.collide,
         this.basePlace,
         this.basePlaceRange,
         this.baseDelay,
         this.baseMin,
         this.baseMax,
         this.overrideMax,
         this.baseBalance,
         this.onlyBelow,
         this.detectMining
      }) {
         setting4.setVisibility(this::basePlaceVisible);
      }

      for (Setting setting5 : new Setting[]{
         this.prediction, this.predictionPlace, this.predictionBreak, this.predictionSelf, this.extend, this.dynamic, this.max, this.packets, this.offset
      }) {
         setting5.setVisibility(this::predictionVisible);
      }

      this.render.setVisibility(this::renderVisible);

      for (Setting setting6 : new Setting[]{
         this.renderBox,
         this.renderLine,
         this.renderWidth,
         this.fade,
         this.fadeAll,
         this.fadeTime,
         this.renderDamage,
         this.damageColor,
         this.font,
         this.scale
      }) {
         setting6.setVisibility(this::renderStyleVisible);
      }

      this.basePlaceRange.setParent(this.basePlace);
      this.baseDelay.setParent(this.basePlace);
      this.baseMin.setParent(this.basePlace);
      this.baseMax.setParent(this.basePlace);
      this.overrideMax.setParent(this.basePlace);
      this.baseBalance.setParent(this.basePlace);
      this.onlyBelow.setParent(this.basePlace);
      this.detectMining.setParent(this.basePlace);
      this.pushPauseHealth.setParent(this.pushPause);
      this.placeWallRangeSetting.setParent(this.placeRangeSetting);
      this.breakWallRange.setParent(this.breakRange);
      this.ignoreYYSetting.setParent(this.ignoreYSetting);
      this.factorSetting.setParent(this.calculationSetting);
      this.balanceSetting.setParent(this.calculationSetting);
      this.setDeadTime.setParent(this.setDead);
      this.setDeadType.setParent(this.setDead);
      this.friendProtectDamage.setParent(this.friendProtect);
      this.outplaceDamage.setParent(this.outplace);
      this.outplaceFriends.setParent(this.outplace);
      this.itemsQuantity.setParent(this.items);
      this.itemsRange.setParent(this.items);
      this.deflectorDamage.setParent(this.deflector);
      this.deflectorReduction.setParent(this.deflector);
      this.simulateTicks.setParent(this.simulate);
      this.simulateSteps.setParent(this.simulate);
      this.sound.setParent(this.simulate);
      this.faceplaceHealth.setParent(this.faceplace);
      this.armor.setParent(this.faceplace);
      this.idle.setParent(this.faceplace);
      this.collide.setParent(this.faceplace);
      this.predictionPlace.setParent(this.prediction);
      this.predictionBreak.setParent(this.prediction);
      this.predictionSelf.setParent(this.prediction);
      this.max.setParent(this.dynamic);
   }

   @Override
   public int getEventPriority(Class type) {
      return type == ClientTickEvent.class ? 600 : 0;
   }

   @Override
   public void onEnable() {
      this.clearCandidates();
   }

   @Override
   public void onDisable() {
      this.clearCandidates();
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.revertOwned(this);
      }
   }

   public static ItemStack getOffhandItem() {
      if (autoCrystalModule == null || !autoCrystalModule.isEnabled()) return null;
      OffhandItem item = autoCrystalModule.itemSpoof.getValue();
      if (item == OffhandItem.OFF || mc.player != null && mc.player.isUsingItem()) return null;
      if (autoCrystalModule.spoofOnlyWorking.getValue() && !autoCrystalModule.hasTarget()) return null;
      return switch (item.ordinal()) {
         case 1 -> ItemStack.EMPTY;
         case 2 -> new ItemStack(Items.END_CRYSTAL);
         case 3 -> new ItemStack(Items.TOTEM_OF_UNDYING);
         case 0 -> null;
         default -> throw new MatchException(null, null);
      };
   }

   private boolean hasTarget() {
      return this.livingEntity != null
         && (
            this.crystalPlacementCandidate != null
               || this.existingCrystalFaceplaceCandidate != null
               || this.existingCrystalCandidate != null
               || this.newCrystalFaceplaceCandidate != null
               || this.blockPos != null
               || this.endCrystalEntity != null
         );
   }

   private void clearCandidates() {
      this.crystalPlacementCandidate = null;
      this.flagValue = true;
      this.existingCrystalFaceplaceCandidate = null;
      this.existingCrystalCandidate = null;
      this.newCrystalFaceplaceCandidate = null;
      this.endCrystalEntity = null;
      this.livingEntity = null;
      this.amount = 0.0F;
      this.selfDamage = 0.0F;
      this.blockPos = null;
      this.ignoreBaseDelay = true;
      this.vec = null;
      this.renderPos = null;
      this.ratio = 0.0;
      this.placementPaused = false;
      this.attackedThisTick = false;
      this.setValue.clear();
      this.attackedCrystalIds.clear();
      this.mapValue.clear();
      this.crystalExpiryTimes.clear();
      this.crystalAttackTimes.clear();
      this.countValue = 0;
      this.listValue.clear();
      this.stopwatch.reset();
      this.breakTimer.reset();
      this.replaceTimer.setElapsedMillis(0L);
      this.basePlaceTimer.reset();
      this.recalcTimer.reset();
      this.fadeTimer.reset();
   }

   private void simulatePlacement(BlockPos pos) {
      if (pos != null && (Boolean)this.simulate.getValue() && (Integer)this.simulateTicks.getValue() > 0) {
         this.listValue.removeIf(crystal -> isSimulatedCrystalAt(pos, crystal));
         this.listValue.add(new SimulatedCrystal(pos.toImmutable(), 0));
      }
   }

   private void tickSimulation() {
      if (!(Boolean)this.simulate.getValue()) {
         this.listValue.clear();
      } else {
         for (int i = this.listValue.size() - 1; i >= 0; i--) {
            SimulatedCrystal simulatedCrystal = (SimulatedCrystal)this.listValue.get(i);
            if ((Boolean)this.sound.getValue() && mc.world != null) {
               Vec3d vec3 = createVec3d(simulatedCrystal.getBlockPos());
               mc.world
                  .playSoundClient(
                     vec3.x,
                     vec3.y,
                     vec3.z,
                     mc.player != null && mc.player.age % 15 == 0 ? SoundEvents.ENTITY_PLAYER_ATTACK_STRONG : SoundEvents.ENTITY_PLAYER_ATTACK_WEAK,
                     SoundCategory.PLAYERS,
                     1.0F,
                     (mc.world.random.nextFloat() - mc.world.random.nextFloat()) * 0.2F + 1.0F,
                     false
                  );
               mc.world
                  .playSoundClient(
                     vec3.x,
                     vec3.y,
                     vec3.z,
                     (SoundEvent)SoundEvents.ENTITY_GENERIC_EXPLODE.value(),
                     SoundCategory.BLOCKS,
                     4.0F,
                     (1.0F + (mc.world.random.nextFloat() - mc.world.random.nextFloat()) * 0.2F) * 0.7F,
                     false
                  );
            }

            if (simulatedCrystal.getCountValue() + 1 >= (Integer)this.simulateTicks.getValue()) {
               this.listValue.remove(i);
            } else {
               this.listValue.set(i, new SimulatedCrystal(simulatedCrystal.getBlockPos(), simulatedCrystal.getCountValue() + 1));
            }
         }
      }
   }

   @Override
   public String getDisplayInfo() {
      return this.livingEntity != null && !(this.amount <= 0.0F) ? this.decimalFormat.format((double)this.amount) : null;
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (!isNotInGame()) {
         if (this.shouldPause()) {
            this.resetPlacement();
         } else {
            this.attackedThisTick = false;
            this.tickCrystalCount();
            this.tickSimulation();
            this.pruneExpired();
            this.tickStuckTimer();
            this.attackedCrystalIds.removeIf(AutoCrystalModule::isCrystalRemoved);
            long time = this.stopwatch.hasElapsed(100L) && this.breakTimer.hasElapsed(100L) ? 50L : 100L;
            if (this.flagValue || this.recalcTimer.hasElapsed(time)) {
               this.recalcTimer.reset();
               this.clearAndReset();
               this.flagValue = false;
            }

            this.tickAutoPlace();
         }
      }
   }

   @Subscribe
   public void onEntityAdded(EntityAddedEvent event) {
      if (event.getEntity2() != null) {
         this.crystalAttackTimes.putIfAbsent(event.getEntity2().getId(), 0L);
         this.countValue = Math.max(this.countValue, event.getEntity2().getId());
      }

      if (!isNotInGame() && !this.shouldPause() && event.getEntity2() instanceof EndCrystalEntity crystal) {
         if (this.breakTimer.hasElapsed((Long)this.breakDelay.getValue()) && this.canBreakCrystal(crystal) && this.isValidCrystal(crystal) && this.calcResultFor(crystal)) {
            this.rotateThenRun(this.getBreakVecRelaxed(crystal, null), () -> this.attackNewCrystal(crystal));
         }
      }
   }

   @Subscribe
   public void onPacketSend(PacketSendEvent event) {
      if (!isNotInGame() && event.getPacket() instanceof PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket && playerInteractEntityC2SPacket.type.getType() == net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType.ATTACK) {
         int index = playerInteractEntityC2SPacket.entityId;
         Entity entity = mc.world.getEntityById(index);
         if (entity instanceof EndCrystalEntity) {
            if ((Integer)this.ticks.getValue() > 0 && entity.age < (Integer)this.ticks.getValue()) {
               event.cancel();
            } else if ((Boolean)this.inhibit.getValue()) {
               if (!this.attackedCrystalIds.add(index)) {
                  this.attackedCrystalIds.remove(index);
                  event.cancel();
               }
            }
         }
      }
   }

   @Subscribe
   public void onEntityRemove(EntityRemoveEvent event) {
      Entity entity = event.getEntity2();
      if (entity != null) {
         int index = entity.getId();
         this.attackedCrystalIds.remove(index);
         this.mapValue.remove(index);
         this.crystalExpiryTimes.remove(index);
         this.setValue.remove(index);
         this.crystalAttackTimes.remove(index);
      }
   }

   private boolean calcResultFor(EndCrystalEntity crystal) {
      return this.calcDamage(crystal, this.getTargetCandidates()).isFlagValue();
   }

   private CrystalDamageResult calcDamage(EndCrystalEntity crystal, List<LivingEntity> list) {
      return this.calcDamageDetailed(crystal, list, 0.0F, false);
   }

   private CrystalDamageResult calcDamageDetailed(EndCrystalEntity crystal, List<LivingEntity> list, float value, boolean flag) {
      if (crystal != null && this.getAttackCooldown(crystal) >= (Long)this.attack.getValue()) {
         EntityHitboxSnapshot entityHitboxSnapshot = this.snapshotHitbox(
            mc.player, this.prediction.getValue() && this.predictionSelf.getValue() ? (Integer)this.predictionBreak.getValue() : 0
         );
         float value2 = this.calcCrystalDamage(entityHitboxSnapshot, crystal.getEntityPos(), null);
         if (!(Boolean)this.suicideSetting.getValue() && value2 >= this.getTotalHealth(mc.player)) {
            return CrystalDamageResult.constantValue;
         } else {
            float value3 = value;
            LivingEntity entity = null;
            boolean flag2 = flag;
            boolean flag3 = false;

            for (LivingEntity entity2 : list) {
               if (!this.isFriendEntity(entity2) && !(entity2.squaredDistanceTo(crystal.getEntityPos()) > 144.0)) {
                  float value4 = this.calcCrystalDamage(
                     this.snapshotHitbox(entity2, this.prediction.getValue() ? (Integer)this.predictionBreak.getValue() : 0), crystal.getEntityPos(), null
                  );
                  boolean flag4 = value4 >= this.getTotalHealth(entity2);
                  if (!(value4 <= value3) && (flag4 || !(value4 < 0.5F)) && (!flag2 || flag4)) {
                     value3 = value4;
                     entity = entity2;
                     flag2 = flag4;
                     flag3 = true;
                  }
               }
            }

            CrystalTarget crystalTarget = this.findBestTarget(crystal.getEntityPos(), list);
            if (crystalTarget != null && crystalTarget.getAmount() > value3) {
               value3 = crystalTarget.getAmount();
               entity = crystalTarget.getLivingEntity();
               flag2 = true;
               flag3 = true;
            }

            return flag3 ? new CrystalDamageResult(true, entity, value3, value2, flag2) : CrystalDamageResult.constantValue;
         }
      } else {
         return CrystalDamageResult.constantValue;
      }
   }

   private void clearAndReset() {
      this.resetState(true);
   }

   private void resetState(boolean flag) {
      this.crystalPlacementCandidate = null;
      this.existingCrystalFaceplaceCandidate = null;
      this.existingCrystalCandidate = null;
      this.newCrystalFaceplaceCandidate = null;
      this.endCrystalEntity = null;
      this.livingEntity = null;
      this.amount = 0.0F;
      this.selfDamage = 0.0F;
      this.blockPos = null;
      List<LivingEntity> list = this.getTargetCandidates();
      EntityHitboxSnapshot entityHitboxSnapshot = this.snapshotHitbox(
         mc.player, this.prediction.getValue() && this.predictionSelf.getValue() ? (Integer)this.predictionPlace.getValue() : 0
      );
      if (!list.isEmpty()) {
         if (flag && !this.attackedThisTick) {
            this.tryBreakCrystal(list, entityHitboxSnapshot);
         }

         if (this.endCrystalEntity == null || this.attackedThisTick) {
            if (this.stopwatch.hasElapsed((Long)this.placeDelaySetting.getValue())) {
               ArrayList<CrystalPlacementCandidate> list2 = new ArrayList<>(nearbyBasePositions.size());
               BlockPos pos = BlockPos.ofFloored(
                  mc.player.getX(), mc.player.getEyeY(), mc.player.getZ()
               );
               double value = list.stream().mapToDouble(AutoCrystalModule::entityTopY).max().orElse(0.0);

               for (BlockPos pos5 : nearbyBasePositions) {
                  BlockPos pos2 = pos.add(pos5);
                  if (!((double)pos5.getY() + mc.player.getEyeY() > value)) {
                     CrystalPlacementCandidate crystalPlacementCandidate5 = this.buildPlacementCandidate(pos2, list, entityHitboxSnapshot, false);
                     if (crystalPlacementCandidate5 != null) {
                        list2.add(crystalPlacementCandidate5);
                     }
                  }
               }

               double value2 = list2.stream().mapToDouble(CrystalPlacementCandidate::getAmount2).max().orElse(0.0);
               double value3 = this.outplaceFriends.getValue() ? list2.stream().mapToDouble(this::friendDamageAt).max().orElse(0.0) : 0.0;
               boolean flag2 = (Boolean)this.outplace.getValue()
                  && (
                     value2 > (double)((Float)this.outplaceDamage.getValue()).floatValue()
                        || (Boolean)this.outplaceFriends.getValue() && value3 > (double)((Float)this.friendProtectDamage.getValue()).floatValue()
                  );
               CrystalPlacementCandidate crystalPlacementCandidate6 = null;
               CrystalPlacementCandidate crystalPlacementCandidate7 = null;
               CrystalPlacementCandidate crystalPlacementCandidate8 = null;
               CrystalPlacementCandidate crystalPlacementCandidate9 = null;

               for (CrystalPlacementCandidate crystalPlacementCandidate11 : list2) {
                  if (crystalPlacementCandidate11.getEndCrystalEntity() != null && !this.attackedThisTick) {
                     if (!crystalPlacementCandidate11.isFlagValue() && !((double)crystalPlacementCandidate11.getAmount() >= (Double)this.minDamageSetting.getValue())) {
                        if ((Boolean)this.faceplace.getValue() && this.isBetterCandidate(crystalPlacementCandidate11, crystalPlacementCandidate9)) {
                           crystalPlacementCandidate9 = crystalPlacementCandidate11;
                        }
                     } else if (this.isBetterCandidate(crystalPlacementCandidate11, crystalPlacementCandidate8)) {
                        crystalPlacementCandidate8 = crystalPlacementCandidate11;
                     }
                  } else if (!crystalPlacementCandidate11.isFlagValue() && !((double)crystalPlacementCandidate11.getAmount() >= (Double)this.minDamageSetting.getValue())) {
                     if ((Boolean)this.faceplace.getValue() && this.isBetterCandidate(crystalPlacementCandidate11, crystalPlacementCandidate7)) {
                        crystalPlacementCandidate7 = crystalPlacementCandidate11;
                     }
                  } else if (this.isBetterCandidate(crystalPlacementCandidate11, crystalPlacementCandidate6)) {
                     crystalPlacementCandidate6 = crystalPlacementCandidate11;
                  }
               }

               if (crystalPlacementCandidate7 != null && !this.canPlaceCandidate(crystalPlacementCandidate7, flag2)) {
                  crystalPlacementCandidate7 = null;
               }

               if (crystalPlacementCandidate9 != null && !this.canPlaceCandidate(crystalPlacementCandidate9, flag2)) {
                  crystalPlacementCandidate9 = null;
               }

               this.crystalPlacementCandidate = crystalPlacementCandidate6;
               this.existingCrystalFaceplaceCandidate = crystalPlacementCandidate7;
               this.existingCrystalCandidate = crystalPlacementCandidate8;
               this.newCrystalFaceplaceCandidate = crystalPlacementCandidate9;
               CrystalPlacementCandidate crystalPlacementCandidate10 = crystalPlacementCandidate6 != null ? crystalPlacementCandidate6 : crystalPlacementCandidate7;
               if (crystalPlacementCandidate10 == null && crystalPlacementCandidate8 != null && !this.attackedThisTick) {
                  crystalPlacementCandidate10 = crystalPlacementCandidate8;
               }

               if (crystalPlacementCandidate10 == null && crystalPlacementCandidate9 != null && !this.attackedThisTick) {
                  crystalPlacementCandidate10 = crystalPlacementCandidate9;
               }

               if (crystalPlacementCandidate10 != null) {
                  this.livingEntity = crystalPlacementCandidate10.getLivingEntity();
                  this.amount = crystalPlacementCandidate10.getAmount();
                  this.selfDamage = crystalPlacementCandidate10.getAmount2();
                  this.vec = centerOf(crystalPlacementCandidate10.getBlockPos());
                  this.fadeTimer.reset();
               }

               if ((Boolean)this.basePlace.getValue()
                  && this.hasObsidianInHand()
                  && (crystalPlacementCandidate10 == null || (double)this.amount <= (Double)this.overrideMax.getValue())
                  && (this.ignoreBaseDelay || this.basePlaceTimer.hasElapsed((Long)this.baseDelay.getValue()))) {
                  float value4 = this.amount;
                  BlockPos pos3 = null;
                  LivingEntity entity = null;
                  float amount3 = 0.0F;

                  for (BlockPos pos6 : this.findCrystalPositions((Double)this.basePlaceRange.getValue())) {
                     BlockPos pos4 = pos6.down();
                     if (this.canPlaceAt(pos4)
                        && this.isPlaceVisible(pos4, (Double)this.basePlaceRange.getValue())
                        && (!(Boolean)this.detectMining.getValue() || !this.isMiningAt(pos4))) {
                        Vec3d vec3 = this.getPlaceVec(pos4);
                        if (vec3 != null && !this.isVisible(vec3, (Double)this.placeWallRangeSetting.getValue())) {
                           Vec3d vec4 = createVec3d(pos4);
                           float value5 = this.calcCrystalDamage(entityHitboxSnapshot, vec4, pos4);
                           if (!((double)value5 > (Double)this.baseMax.getValue())
                              && ((Boolean)this.suicideSetting.getValue() || !(value5 >= this.getTotalHealth(mc.player)))) {
                              for (LivingEntity entity2 : list) {
                                 if (!this.isFriendEntity(entity2)
                                    && (!(Boolean)this.onlyBelow.getValue() || !((double)pos6.getY() - 0.5 > entity2.getY()))
                                    && !(entity2.squaredDistanceTo(vec4) > 144.0)) {
                                    EntityHitboxSnapshot entityHitboxSnapshot2 = this.snapshotHitbox(entity2, this.prediction.getValue() ? (Integer)this.predictionPlace.getValue() : 0);
                                    float value6 = this.calcCrystalDamage(entityHitboxSnapshot2, vec4, pos4);
                                    if (value6 > value4
                                       && (double)value6 >= (Double)this.baseMin.getValue()
                                       && (!(Boolean)this.baseBalance.getValue() || value6 >= value5)
                                       && (value6 >= this.getTotalHealth(entity2) || (double)value6 >= (Double)this.baseMin.getValue())) {
                                       value4 = value6;
                                       pos3 = pos4;
                                       entity = entity2;
                                       amount3 = value5;
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }

                  if (pos3 != null && value4 > this.amount) {
                     this.blockPos = pos3;
                     this.crystalPlacementCandidate = null;
                     this.existingCrystalFaceplaceCandidate = null;
                     this.livingEntity = entity;
                     this.amount = value4;
                     this.selfDamage = amount3;
                     this.vec = centerOf(pos3);
                     this.fadeTimer.reset();
                  }
               }
            }
         }
      }
   }

   private CrystalPlacementCandidate buildPlacementCandidate(BlockPos pos, List<LivingEntity> list, EntityHitboxSnapshot entityHitboxSnapshot, boolean flag) {
      CrystalPlacementInfo crystalPlacementInfo = this.getPlacementInfo(pos, flag);
      if (crystalPlacementInfo == null) {
         return null;
      } else {
         EndCrystalEntity crystal = crystalPlacementInfo.getEndCrystalEntity();
         Vec3d vec3 = createVec3d(pos);
         float value = this.calcDamageForTarget(entityHitboxSnapshot, vec3, crystalPlacementInfo.isFlagValue() ? pos : null, crystalPlacementInfo.getSetValue());
         if (!(Boolean)this.suicideSetting.getValue() && value >= this.getTotalHealth(mc.player)) {
            return null;
         } else if ((Boolean)this.friendProtect.getValue()
            && this.calcFriendDamage(pos, crystalPlacementInfo.isFlagValue() ? crystalPlacementInfo.getSetValue() : Set.of()) > (Float)this.friendProtectDamage.getValue()) {
            return null;
         } else {
            LivingEntity entity = null;
            float amount3 = 0.0F;
            boolean flag2 = false;
            boolean flag3 = false;
            boolean flag4 = false;
            boolean flag5 = false;

            for (LivingEntity entity2 : list) {
               if (!this.isFriendEntity(entity2) && !(entity2.squaredDistanceTo(vec3) > 144.0)) {
                  EntityHitboxSnapshot entityHitboxSnapshot2 = this.snapshotHitbox(entity2, this.prediction.getValue() ? (Integer)this.predictionPlace.getValue() : 0);
                  float value2 = this.calcDamageForTarget(entityHitboxSnapshot2, vec3, crystalPlacementInfo.isFlagValue() ? pos : null, crystalPlacementInfo.getSetValue());
                  if ((!(Boolean)this.ignoreYSetting.getValue() || !(entity2.getY() >= (Double)this.ignoreYYSetting.getValue())) && value2 > amount3) {
                     amount3 = value2;
                     entity = entity2;
                     flag2 = value2 >= this.getTotalHealth(entity2);
                     if (!(entity2 instanceof PlayerEntity)) {
                        flag3 = false;
                        flag4 = false;
                        flag5 = false;
                     } else {
                        flag3 = (double)this.getTotalHealth(entity2) <= (Double)this.faceplaceHealth.getValue() || this.hasLowArmor(entity2);
                        flag4 = (Boolean)this.collide.getValue() && this.isPredictedPlace((PlayerEntity)entity2, pos);
                        flag5 = entity2.getEyePos().distanceTo(Vec3d.ofCenter(pos)) < (Double)this.placeRangeSetting.getValue();
                     }
                  }
               }
            }

            CrystalTarget crystalTarget = this.findBestTarget(createVec3d(pos), list);
            if (crystalTarget != null && crystalTarget.getAmount() > amount3) {
               amount3 = crystalTarget.getAmount();
               entity = crystalTarget.getLivingEntity();
               flag2 = true;
               flag3 = false;
            }

            if (entity == null || amount3 < 1.0F) {
               return null;
            } else if (!this.isBetterScore(amount3, value)) {
               return null;
            } else {
               boolean flag6 = (Boolean)this.collide.getValue() && (flag4 || createBox(pos).intersects(entity.getBoundingBox()));
               return new CrystalPlacementCandidate(pos.toImmutable(), entity, amount3, value, flag2, flag3, flag4, flag6, flag5, crystal, crystalPlacementInfo.isFlagValue());
            }
         }
      }
   }

   private boolean canPlaceCandidate(CrystalPlacementCandidate crystalPlacementCandidate5, boolean flag) {
      boolean flag2 = flag && crystalPlacementCandidate5.isFlagValue5();
      boolean flag3 = crystalPlacementCandidate5.isFlagValue4();
      if (!this.stopwatch.hasElapsed(500L) && !flag3 && !flag2) {
         return false;
      } else if (crystalPlacementCandidate5.isFlagValue2()) {
         return true;
      } else {
         return flag2 ? crystalPlacementCandidate5.getAmount2() <= 1.0F : crystalPlacementCandidate5.getAmount() > 1.0F && ((Boolean)this.idle.getValue() || flag3);
      }
   }

   private void tryBreakCrystal(List<LivingEntity> list, EntityHitboxSnapshot entityHitboxSnapshot) {
      if (this.breakTimer.hasElapsed((Long)this.breakDelay.getValue())) {
         EndCrystalEntity crystal = null;
         CrystalDamageResult crystalDamageResult = CrystalDamageResult.constantValue;
         Box box = mc.player.getBoundingBox().expand(6.0);
         float amount3 = 0.0F;
         boolean flag = false;

         for (EndCrystalEntity crystal2 : mc.world.getEntitiesByClass(EndCrystalEntity.class, box, Entity::isAlive)) {
            if (this.isValidCrystal(crystal2) && this.canBreakCrystal(crystal2)) {
               CrystalDamageResult crystalDamageResult2 = this.calcDamageDetailed(crystal2, list, amount3, flag);
               if (crystalDamageResult2.isFlagValue()) {
                  crystal = crystal2;
                  crystalDamageResult = crystalDamageResult2;
                  amount3 = crystalDamageResult2.getAmount();
                  flag = crystalDamageResult2.isFlagValue2();
               }
            }
         }

         this.endCrystalEntity = crystal;
         if (crystal != null) {
            this.livingEntity = crystalDamageResult.getLivingEntity();
            this.amount = crystalDamageResult.getAmount();
            this.selfDamage = crystalDamageResult.getAmount2();
         }
      }
   }

   private boolean canBreakCrystal(EndCrystalEntity crystal) {
      return crystal != null && ((Integer)this.ticks.getValue() <= 0 || crystal.age >= (Integer)this.ticks.getValue());
   }

   private boolean isBetterCandidate(CrystalPlacementCandidate crystalPlacementCandidate5, CrystalPlacementCandidate crystalPlacementCandidate6) {
      if (crystalPlacementCandidate6 == null) {
         return true;
      } else if (!crystalPlacementCandidate5.isFlagValue6() && crystalPlacementCandidate6.isFlagValue6()) {
         return true;
      } else if (crystalPlacementCandidate5.isFlagValue6() && !crystalPlacementCandidate6.isFlagValue6()) {
         return false;
      } else if (crystalPlacementCandidate5.isFlagValue6() == crystalPlacementCandidate6.isFlagValue6() && crystalPlacementCandidate5.getEndCrystalEntity() == null != (crystalPlacementCandidate6.getEndCrystalEntity() == null)) {
         return crystalPlacementCandidate5.getEndCrystalEntity() == null;
      } else {
         if ((Boolean)this.feetLevelPrioritySetting.getValue()) {
            boolean flag = this.isValidCandidate(crystalPlacementCandidate5);
            boolean flag2 = this.isValidCandidate(crystalPlacementCandidate6);
            if (flag != flag2) {
               return flag;
            }
         }

         return this.evaluationSetting.getValue() == SortMetric.RATIO
            ? this.calcBalanceScore(crystalPlacementCandidate5.getAmount(), crystalPlacementCandidate5.getAmount2()) > this.calcBalanceScore(crystalPlacementCandidate6.getAmount(), crystalPlacementCandidate6.getAmount2())
            : crystalPlacementCandidate5.getAmount() > crystalPlacementCandidate6.getAmount();
      }
   }

   private boolean isValidCandidate(CrystalPlacementCandidate crystalPlacementCandidate5) {
      return crystalPlacementCandidate5 != null
         && crystalPlacementCandidate5.getLivingEntity() != null
         && crystalPlacementCandidate5.getBlockPos() != null
         && crystalPlacementCandidate5.getBlockPos().getY() + 1 == (int)Math.floor(crystalPlacementCandidate5.getLivingEntity().getY());
   }

   private boolean isBetterScore(float value, float value2) {
      return this.calculationSetting.getValue() == SortMetric_0623.BALANCE
         ? this.calcBalanceScore(value, value2) > (Float)this.factorSetting.getValue()
         : (double)value2 <= (Double)this.maxSelfDamageSetting.getValue();
   }

   private float calcBalanceScore(float value, float value2) {
      float value3 = Math.max(value2, 0.1F);
      float value4 = (Float)this.balanceSetting.getValue();
      return value * value4 / (value3 * (1.0F / value4));
   }

   private void tickAutoPlace() {
      if (!this.placementPaused) {
         if (this.blockPos != null && (this.ignoreBaseDelay || this.basePlaceTimer.hasElapsed((Long)this.baseDelay.getValue()))) {
            BlockPos pos = this.blockPos.toImmutable();
            Direction dir = BlockUtil.findDirection(pos, (Double)this.basePlaceRange.getValue());
            Vec3d vec3 = dir == null ? null : BlockUtil.getPlacementVec(pos, dir);
            if (vec3 != null) {
               this.rotateThenRun(vec3, () -> this.placeOnPosWithRotation(pos));
               return;
            }
         }

         if (this.endCrystalEntity != null && this.endCrystalEntity.isAlive() && this.breakTimer.hasElapsed((Long)this.breakDelay.getValue())) {
            EndCrystalEntity crystal = this.endCrystalEntity;
            this.rotateThenRun(this.getBreakVecRelaxed(crystal, null), () -> this.attackCrystalAndReplace(crystal));
         } else {
            this.tickPlace();
         }
      }
   }

   private void tickPlace() {
      if (this.stopwatch.hasElapsed((Long)this.placeDelaySetting.getValue()) && this.canReplaceNow()) {
         CrystalPlacementCandidate crystalPlacementCandidate5 = this.crystalPlacementCandidate != null ? this.crystalPlacementCandidate : this.existingCrystalFaceplaceCandidate;
         if (crystalPlacementCandidate5 != null) {
            BlockPos pos = crystalPlacementCandidate5.getBlockPos().toImmutable();
            Vec3d vec3 = this.getPlaceVec(pos);
            if (vec3 != null) {
               this.rotateThenRun(vec3, () -> this.placeCrystalAtWithRotation(pos));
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

   private void placeCrystalAt(BlockPos pos) {
      if (this.isSolidBase(mc.world.getBlockState(pos))
         && this.isAirOrMining(pos.up())
         && (!this.isMoveFixActive() || this.isAirOrMining(pos.up(2)))) {
         EndCrystalEntity crystal = this.getCrystalAt(pos);
         if (crystal == null || !crystal.isAlive() || this.isStuckCrystal(crystal)) {
            BlockHitResult hit = new BlockHitResult(
               new Vec3d((double)pos.getX() + 0.5, (double)pos.getY(), (double)pos.getZ() + 0.5),
               Direction.DOWN,
               pos,
               false
            );
            this.withItem(Items.END_CRYSTAL, hand -> this.performCrystalPlace(hit, pos, hand));
         }
      }
   }

   private void placeOnPos(BlockPos pos) {
      if (this.canPlaceAt(pos)) {
         if (!(Boolean)this.detectMining.getValue() || !this.isMiningAt(pos)) {
            Direction dir = BlockUtil.findDirection(pos, (Double)this.basePlaceRange.getValue());
            if (dir != null && lalahack.LaLaHack.itemSwitchManager != null) {
               SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(AutoCrystalModule::isBaseBlockItem, this.getSwitchMode(), this);
               if (switchResult.isSuccess()) {
                  try {
                     if (BlockUtil.tryPlaceBlock(pos, false, Hand.MAIN_HAND, true, dir)) {
                        this.ignoreBaseDelay = false;
                        this.basePlaceTimer.reset();
                        this.blockPos = null;
                     }
                  } finally {
                     lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
                  }
               }
            }
         }
      }
   }

   private boolean canPlaceAt(BlockPos pos) {
      if (pos != null && mc.world.getBlockState(pos).isReplaceable()) {
         if (BlockUtil.findDirection(pos, (Double)this.basePlaceRange.getValue()) == null) {
            return false;
         } else {
            for (Entity entity : mc.world.getEntitiesByClass(Entity.class, new Box(pos), Entity::isAlive)) {
               if (!(entity instanceof ItemEntity)) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private boolean isMiningAt(BlockPos pos) {
      return SpeedMineModule.INSTANCE != null && SpeedMineModule.INSTANCE.isEnabled() && pos.equals(SpeedMineModule.getTargetBlockPos());
   }

   private boolean hasObsidianInHand() {
      if (!mc.player.getOffHandStack().isOf(Items.OBSIDIAN) && !mc.player.getMainHandStack().isOf(Items.OBSIDIAN)) {
         int index = this.getSwitchMode() == SwitchMode.INVENTORY ? 36 : 9;

         for (int i = 0; i < index; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.OBSIDIAN)) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private List<BlockPos> findCrystalPositions(double value) {
      Vec3d vec3 = mc.player.getEyePos();
      int index = (int)Math.ceil(value);
      BlockPos pos = BlockPos.ofFloored(vec3);
      ArrayList<BlockPos> list = new ArrayList<>();
      double value2 = value * value;

      for (int i = -index; i <= index; i++) {
         for (int j = -index; j <= index; j++) {
            for (int k = -index; k <= index; k++) {
               BlockPos pos2 = pos.add(i, j, k);
               if (Vec3d.ofCenter(pos2).squaredDistanceTo(vec3) <= value2) {
                  list.add(pos2);
               }
            }
         }
      }

      return list;
   }

   private void attackCrystal(EndCrystalEntity crystal) {
      if (crystal != null && crystal.isAlive() && this.isValidCrystal(crystal)) {
         boolean[] value = new boolean[]{false};
         Runnable action = () -> this.performCrystalAttack(crystal, value);
         if (mc.player.hasStatusEffect(StatusEffects.WEAKNESS) && this.antiWeaknessMode.getValue() != RotationMode.OFF) {
            this.switchToItem(AutoCrystalModule::isAntiWeaknessItem, this.getAntiWeaknessSwitchMode(), hand -> runBreakAction(action, hand));
         } else {
            action.run();
         }

         if (value[0]) {
            this.breakTimer.reset();
            this.attackedThisTick = true;
            long now = System.nanoTime() / 1000000L;
            this.mapValue.put(crystal.getId(), now);
            this.crystalAttackTimes.put(crystal.getId(), now);
            this.replaceTimer.reset();
            if ((Boolean)this.setDead.getValue()) {
               this.crystalExpiryTimes.put(crystal.getId(), System.currentTimeMillis() + Math.max(0L, (Long)this.setDeadTime.getValue()));
            }

            this.endCrystalEntity = null;
         }
      }
   }

   private void tickExtend() {
      if ((Boolean)this.extend.getValue() && mc.player != null && mc.world != null && this.hasNearbyTarget()) {
         if ((Boolean)this.dynamic.getValue()) {
            if (this.livingEntity == null || !(this.livingEntity instanceof PlayerEntity player)) {
               return;
            }

            long time = lalahack.LaLaHack.combatStats == null ? 0L : lalahack.LaLaHack.combatStats.getTotemCount(player);
            long now = time == 0L ? 9223372036854775807L : System.nanoTime() / 1000000L - time;
            if (now <= 50L || now > 50L + (Long)this.max.getValue()) {
               return;
            }
         }

         Hand hand = mc.player.getOffHandStack().isOf(Items.END_CRYSTAL) ? Hand.OFF_HAND : Hand.MAIN_HAND;

         for (int i = 0; i < this.packets.getValue(); i++) {
            int index = this.countValue + (Integer)this.offset.getValue() + i;
            Entity entity = mc.world.getEntityById(index);
            if (entity == null || entity instanceof EndCrystalEntity) {
               mc.player.networkHandler.sendPacket(AttackPacketFactory.lalahack$create(index, mc.player.isSneaking()));
               this.handleSwing(hand, (SwingMode8)this.breakSwing.getValue(), null);
            }
         }
      }
   }

   private boolean hasNearbyTarget() {

      for (PlayerEntity player : mc.world.getPlayers()) {
         if (player != mc.player && player.isAlive() && this.isHoldingCrystalItem(player)) {
            return false;
         }
      }

      return true;
   }

   private boolean isHoldingCrystalItem(PlayerEntity player) {
      ItemStack stack = player.getMainHandStack();
      return stack.isOf(Items.BOW)
         || stack.isOf(Items.EXPERIENCE_BOTTLE)
         || stack.isIn(ItemTags.PICKAXES)
         || stack.isIn(ItemTags.SHOVELS);
   }

   private void tickCrystalCount() {
      if (mc.world != null) {
         for (Entity entity : mc.world.getEntities()) {
            this.countValue = Math.max(this.countValue, entity.getId());
         }
      }
   }

   private void withItem(Item item, Consumer<Hand> consumer) {
      this.withItemPredicate(stack -> isStackOfItem(item, stack), consumer);
   }

   private void withItemPredicate(Predicate<ItemStack> predicate, Consumer<Hand> predicate2) {
      this.switchToItem(predicate, this.getSwitchMode(), predicate2);
   }

   private void switchToItem(Predicate<ItemStack> predicate, SwitchMode switchMode, Consumer<Hand> predicate2) {
      if (mc.player != null && predicate != null && predicate2 != null) {
         if (predicate.test(mc.player.getMainHandStack())) {
            predicate2.accept(Hand.MAIN_HAND);
         } else if (predicate.test(mc.player.getOffHandStack())) {
            predicate2.accept(Hand.OFF_HAND);
         } else if (lalahack.LaLaHack.itemSwitchManager != null) {
            SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(predicate, switchMode, this);
            if (switchResult.isSuccess()) {
               try {
                  predicate2.accept(Hand.MAIN_HAND);
               } finally {
                  lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
               }
            }
         }
      }
   }

   private SwitchMode getAntiWeaknessSwitchMode() {
      if (this.antiWeaknessMode.getValue() == RotationMode.NORMAL) {
         SwitchMode switchMode = this.getSwitchMode();
         return switchMode == SwitchMode.NONE ? SwitchMode.NORMAL : switchMode;
      } else {
         SwitchMode switchMode2 = this.getSwitchMode();
         return switchMode2 == SwitchMode.NONE ? SwitchMode.SILENT : switchMode2;
      }
   }

   private void handleSwing(Hand param1, SwingMode8 param2, ActionResult param3) {
      switch (param2.ordinal()) {
         case 0 -> mc.player.swingHand(param1);
         case 1 -> mc.player.swingHand(Hand.MAIN_HAND);
         case 2 -> mc.player.swingHand(Hand.OFF_HAND);
         case 3 -> mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.HandSwingC2SPacket(param1));
         default -> {}
      }
   }

   private float calcCrystalDamage(EntityHitboxSnapshot entityHitboxSnapshot, Vec3d vec3, BlockPos pos) {
      return this.calcDamageForTarget(entityHitboxSnapshot, vec3, pos, pos == null ? Set.of() : Set.of(pos));
   }

   private float calcDamageForTarget(EntityHitboxSnapshot entityHitboxSnapshot, Vec3d vec3, BlockPos pos, Set set) {
      if (entityHitboxSnapshot != null && entityHitboxSnapshot.getLivingEntity() != null) {
         return this.ignoreYSetting.getValue() && entityHitboxSnapshot.getLivingEntity().getY() >= this.ignoreYYSetting.getValue()
            ? 0.0F
            : EntityInventorySnapshot.calcExplosionDamageFull(
               mc.world,
               entityHitboxSnapshot.getLivingEntity(),
               entityHitboxSnapshot.getBox(),
               vec3,
               pos,
               false,
               true,
               this.getMiningBlocks(),
               (Boolean)this.terrainSetting.getValue(),
               set == null ? Set.of() : set
            );
      } else {
         return 0.0F;
      }
   }

   private EntityHitboxSnapshot snapshotHitbox(LivingEntity entity, int index) {
      if (entity == null || !(Boolean)this.prediction.getValue() || index <= 0) {
         return new EntityHitboxSnapshot(entity, entity.getBoundingBox());
      } else if (entity instanceof PlayerEntity player) {
         int index2 = index >= 7 ? 7 : Math.max(0, index);
         Box box = HitboxPredictionUtil.predictHitbox(mc.world, player, index2, new MotionPrediction(true, 1.0, 1.0, 1.0));
         return new EntityHitboxSnapshot(entity, box);
      } else {
         return new EntityHitboxSnapshot(entity, entity.getBoundingBox());
      }
   }

   private Set getMiningBlocks() {
      if (this.addons.getValue() == MiningState.MINING
         && SpeedMineModule.INSTANCE != null
         && SpeedMineModule.INSTANCE.isEnabled()
         && !(SpeedMineModule.ratio < (Double)this.mineProgress.getValue() / 100.0)) {
         HashSet set = new HashSet<>();
         BlockPos pos = SpeedMineModule.INSTANCE.getBlockPos3();
         BlockPos pos2 = SpeedMineModule.INSTANCE.getBlockPos();
         if (pos != null) {
            set.add(pos.toImmutable());
         }

         if (pos2 != null) {
            set.add(pos2.toImmutable());
         }

         return set;
      } else {
         return Set.of();
      }
   }

   private CrystalTarget findBestTarget(Vec3d vec3, List<LivingEntity> list) {
      CrystalTarget crystalTarget = null;
      List<LivingEntity> list2 = list != null && !list.isEmpty() ? list : this.getTargetCandidates();
      if ((Boolean)this.items.getValue()) {
         for (ItemEntity itemEntity : mc.world
            .getEntitiesByClass(ItemEntity.class, new Box(vec3, vec3).expand((Double)this.itemsRange.getValue() + 1.0), Entity::isAlive)) {
            ItemStack stack = itemEntity.getStack();
            if (!stack.isEmpty() && (this.shouldKeepItem(stack) || stack.getCount() >= (Integer)this.itemsQuantity.getValue())) {
               LivingEntity entity = this.findClosestTarget(itemEntity.getEntityPos(), list2, (Double)this.itemsRange.getValue());
               if (entity != null) {
                  float value = this.calcExplosionDamageAt(itemEntity, vec3);
                  if (value > 5.0F && (crystalTarget == null || value > crystalTarget.getAmount())) {
                     crystalTarget = new CrystalTarget(entity, value);
                  }
               }
            }
         }
      }

      if ((Boolean)this.deflector.getValue()) {
         for (Entity entity3 : mc.world.getEntitiesByClass(Entity.class, new Box(vec3, vec3).expand(12.0), Entity::isAlive)) {
            if (entity3 instanceof EnderPearlEntity || entity3 instanceof PersistentProjectileEntity) {
               if (entity3 instanceof PersistentProjectileEntity) {
                  PersistentProjectileEntity persistentProjectileEntity = (PersistentProjectileEntity)entity3;
                  if (persistentProjectileEntity.isInGround()) {
                     continue;
                  }
               }

               if (entity3 instanceof Tameable) {
                  Tameable tameable = (Tameable)entity3;
                  LivingEntity entity2 = tameable.getOwner();
                  if (entity2 instanceof LivingEntity && entity2 != mc.player && !this.isFriendEntity(entity2) && list2.contains(entity2)) {
                     float value2 = this.calcExplosionDamageAt(entity3, vec3) / Math.max(1.0F, (Float)this.deflectorReduction.getValue());
                     if (value2 >= (Float)this.deflectorDamage.getValue() && (crystalTarget == null || value2 > crystalTarget.getAmount())) {
                        crystalTarget = new CrystalTarget(entity2, value2);
                     }
                  }
               }
            }
         }
      }

      return crystalTarget;
   }

   private boolean shouldKeepItem(ItemStack stack) {
      if (stack.isOf(Items.TOTEM_OF_UNDYING) || stack.getMaxCount() == 1) {
         return true;
      } else {
         if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock) {
            return true;
         }

         return false;
      }
   }

   private LivingEntity findClosestTarget(Vec3d vec3, List<LivingEntity> list, double value) {
      double value2 = value * value;

      for (LivingEntity entity : list) {
         if (!this.isFriendEntity(entity) && entity.getEyePos().squaredDistanceTo(vec3) <= value2) {
            return entity;
         }
      }

      return null;
   }

   private float calcExplosionDamageAt(Entity entity, Vec3d vec3) {
      return entity != null && vec3 != null
         ? EntityInventorySnapshot.calcExplosionDamageFor(mc.world, entity, vec3, this.getMiningBlocks(), (Boolean)this.terrainSetting.getValue())
         : 0.0F;
   }

   private float calcFriendDamageAt(BlockPos pos) {
      return this.calcFriendDamage(pos, Set.of());
   }

   private float calcFriendDamage(BlockPos pos, Set set) {
      if (lalahack.LaLaHack.friendManager == null) {
         return 0.0F;
      } else {
         float amount3 = 0.0F;

         for (PlayerEntity player : mc.world.getPlayers()) {
            if (player != mc.player && player.isAlive() && this.isFriendEntity(player)) {
               EntityHitboxSnapshot entityHitboxSnapshot = this.snapshotHitbox(player, this.prediction.getValue() ? (Integer)this.predictionPlace.getValue() : 0);
               amount3 += this.calcDamageForTarget(entityHitboxSnapshot, createVec3d(pos), set.isEmpty() ? null : pos, set);
            }
         }

         return amount3;
      }
   }

   private boolean hasLowArmor(LivingEntity entity) {
      if ((Double)this.armor.getValue() <= 0.0) {
         return false;
      } else {
         for (EquipmentSlot slotType : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = entity.getEquippedStack(slotType);
            if (!stack.isEmpty() && stack.getMaxDamage() > 0) {
               double value = (double)(stack.getMaxDamage() - stack.getDamage()) * 100.0 / (double)stack.getMaxDamage();
               if (value < (Double)this.armor.getValue()) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   private boolean isPredictedPlace(PlayerEntity player, BlockPos pos) {
      if (AntiCheatModule.isPredictionEnabled() && player != null && pos != null) {
         Box box = new Box(pos);
         Vec3d vec3 = player.getEntityPos();

         for (int i = 1; i <= 2; i++) {
            Box box2 = HitboxPredictionUtil.predictHitbox(mc.world, player, i, new MotionPrediction(true, 1.0, 1.0, 1.0));
            if (box2 != null) {
               Vec3d vec4 = new Vec3d((box2.minX + box2.maxX) * 0.5, box2.minY, (box2.minZ + box2.maxZ) * 0.5);
               if (!(vec3.squaredDistanceTo(vec4) <= 3.4899284E-4) && box2.expand(0.03409882741414, 0.0, 0.03409882741414).intersects(box)) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static Box createBox(BlockPos pos) {
      return new Box(
         (double)pos.getX(),
         (double)pos.getY() + 1.0,
         (double)pos.getZ(),
         (double)pos.getX() + 1.0,
         (double)pos.getY() + 3.0,
         (double)pos.getZ() + 1.0
      );
   }

   private boolean isPlaceVisible(BlockPos pos, double value) {
      if (pos != null && mc.world != null && mc.player != null) {
         Direction dir = BlockUtil.findDirection(pos, value);
         return dir != null && mc.player.getEyePos().distanceTo(BlockUtil.getPlacementVec(pos, dir)) <= value;
      } else {
         return false;
      }
   }

   private Vec3d getPlaceVec(BlockPos pos) {
      return pos == null ? null : new Vec3d((double)pos.getX() + 0.5, (double)pos.getY(), (double)pos.getZ() + 0.5);
   }

   private boolean isVisible(Vec3d vec3, double value) {
      return vec3 != null && !this.isOccluded(vec3) && mc.player.getEyePos().distanceTo(vec3) > value;
   }

   private EndCrystalEntity getCrystalAt(BlockPos pos) {
      return pos != null && mc.world != null
         ? mc.world
            .getEntitiesByClass(EndCrystalEntity.class, createBox(pos), Entity::isAlive)
            .stream()
            .filter(this::isCrystalStuck)
            .min(Comparator.comparingDouble(this::breakPriorityScore))
            .orElse(null)
         : null;
   }

   private CrystalPlacementInfo getPlacementInfo(BlockPos pos, boolean flag) {
      if (pos != null && mc.world != null && mc.player != null && mc.world.getWorldBorder().contains(pos)) {
         BlockState state = mc.world.getBlockState(pos);
         if (!this.isSolidBase(state)) {
            return null;
         } else {
            Vec3d vec3 = Vec3d.ofCenter(pos);
            double value = this.hasLineOfSight(pos) ? (Double)this.placeRangeSetting.getValue() : (Double)this.placeWallRangeSetting.getValue();
            if (!this.isPoseVisible((PoseKind)this.placeTypeSetting.getValue(), vec3, value)) {
               return null;
            } else {
               BlockPos pos2 = pos.up();
               if (this.isAirOrMining(pos2) && (!this.isMoveFixActive() || this.isAirOrMining(pos2.up()))) {
                  Box box = new Box(
                        (double)pos.getX() + 0.5,
                        (double)pos.getY() + 1.5,
                        (double)pos.getZ() + 0.5,
                        (double)pos.getX() + 0.5,
                        (double)pos.getY() + 1.5,
                        (double)pos.getZ() + 0.5
                     )
                     .expand(1.0);
                  double value2 = this.isBoxVisible(box, AntiCheatModule.isSplitterEnabled())
                     ? (Double)this.breakRange.getValue()
                     : (Double)this.breakWallRange.getValue();
                  if (!this.isPoseBoxVisible((PoseKind)this.breakType.getValue(), box, value2)) {
                     return null;
                  } else {
                     ArrayList<EndCrystalEntity> list = new ArrayList<>(4);
                     Box box2 = createBox(pos);

                     for (Entity entity : mc.world.getEntitiesByClass(Entity.class, box2, Entity::isAlive)) {
                        if (entity.getBoundingBox().intersects(box2)) {
                           if (!(entity instanceof EndCrystalEntity crystal)) {
                              if (!(entity instanceof ItemEntity itemEntity) || !this.isObsidianDrop(itemEntity)) {
                                 return null;
                              }
                              continue;
                           }

                           if (this.getAttackCooldown(crystal) >= (Long)this.stuck.getValue() && list.size() < 4) {
                              list.add(crystal);
                           }
                        }
                     }

                     EndCrystalEntity crystal2 = list.stream().min(Comparator.comparingDouble(this::selfDamageOfCrystal)).orElse(null);
                     return new CrystalPlacementInfo(false, crystal2, Set.of());
                  }
               } else {
                  return null;
               }
            }
         }
      } else {
         return null;
      }
   }

   private boolean isObsidianDrop(ItemEntity itemEntity) {
      ItemStack stack = itemEntity.getStack();
      boolean flag = stack.isOf(Items.OBSIDIAN);
      return (Boolean)this.ignoreDrops.getValue() && flag || !AntiCheatModule.isAccurateEnabled() && this.getAttackCooldown(itemEntity) < (Long)this.stuck.getValue();
   }

   private boolean isOccluded(Vec3d vec3) {
      if (vec3 != null && mc.world != null && mc.player != null) {
         BlockHitResult hit = mc.world
            .raycast(new RaycastContext(mc.player.getEyePos(), vec3, net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, mc.player));
         return hit.getType() == net.minecraft.util.hit.HitResult.Type.MISS;
      } else {
         return false;
      }
   }

   private boolean isBoxVisible(Box box, boolean flag) {
      if (box != null && mc.world != null && mc.player != null) {
         Vec3d vec3 = mc.player.getEyePos();
         if (!flag) {
            BlockHitResult hit = mc.world
               .raycast(new RaycastContext(vec3, box.getCenter(), net.minecraft.world.RaycastContext.ShapeType.OUTLINE, net.minecraft.world.RaycastContext.FluidHandling.NONE, mc.player));
            return hit.getType() != net.minecraft.util.hit.HitResult.Type.BLOCK;
         } else {
            Vec3d[] value = new Vec3d[]{
               new Vec3d(box.minX, box.minY, box.minZ),
               new Vec3d(box.maxX, box.minY, box.minZ),
               new Vec3d(box.minX, box.minY, box.maxZ),
               new Vec3d(box.maxX, box.minY, box.maxZ),
               new Vec3d(box.minX, box.maxY, box.minZ),
               new Vec3d(box.maxX, box.maxY, box.minZ),
               new Vec3d(box.minX, box.maxY, box.maxZ),
               new Vec3d(box.maxX, box.maxY, box.maxZ),
               box.getCenter()
            };

            for (Vec3d vec4 : value) {
               BlockHitResult hit2 = mc.world
                  .raycast(new RaycastContext(vec3, vec4, net.minecraft.world.RaycastContext.ShapeType.OUTLINE, net.minecraft.world.RaycastContext.FluidHandling.NONE, mc.player));
               if (hit2.getType() != net.minecraft.util.hit.HitResult.Type.BLOCK) {
                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   private boolean hasLineOfSight(BlockPos pos) {
      if (pos != null && mc.world != null && mc.player != null) {
         if (mc.world
               .raycast(
                  new RaycastContext(
                     mc.player.getEyePos(), Vec3d.ofCenter(pos), net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, mc.player
                  )
               ) instanceof BlockHitResult hit
            && hit.getBlockPos().equals(pos)) {
            return true;
         }

         return false;
      } else {
         return false;
      }
   }

   private boolean isPoseVisible(PoseKind poseKind, Vec3d vec3, double value) {
      if (vec3 != null && !(value < 0.0)) {
         for (PoseKind poseKind2 : PoseKind.values()) {
            if (poseKind2.isSinglePose() && poseKind.containsPose(poseKind2) && this.getPosePos(poseKind2).squaredDistanceTo(vec3) <= value * value) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private boolean isPoseBoxVisible(PoseKind poseKind, Box box, double value) {
      if (box != null && !(value < 0.0)) {
         for (PoseKind poseKind2 : PoseKind.values()) {
            if (poseKind2.isSinglePose() && poseKind.containsPose(poseKind2)) {
               Vec3d vec3 = this.getPosePos(poseKind2);
               double value2 = Math.max(box.minX - vec3.x, Math.max(0.0, vec3.x - box.maxX));
               double value3 = Math.max(box.minY - vec3.y, Math.max(0.0, vec3.y - box.maxY));
               double value4 = Math.max(box.minZ - vec3.z, Math.max(0.0, vec3.z - box.maxZ));
               if (value2 * value2 + value3 * value3 + value4 * value4 <= value * value) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private boolean isValidCrystal(EndCrystalEntity crystal) {
      if (crystal != null && crystal.isAlive()) {
         if (!mc.world.getWorldBorder().contains(crystal.getBlockPos())) {
            return false;
         } else {
            Box box = crystal.getBoundingBox();
            Vec3d vec3 = this.getBreakVec(crystal);
            if (vec3 == null) {
               return false;
            } else {
               double value = this.canAttackCrystal(crystal) ? (Double)this.breakRange.getValue() : (Double)this.breakWallRange.getValue();
               return this.isPoseBoxVisible((PoseKind)this.breakType.getValue(), box, value);
            }
         }
      } else {
         return false;
      }
   }

   private boolean canAttackCrystal(EndCrystalEntity crystal) {
      if (crystal != null && mc.player != null && mc.world != null) {
         Vec3d vec3 = mc.player.getEyePos();
         Vec3d vec4 = crystal.getBoundingBox().getCenter();
         BlockHitResult hit = mc.world.raycast(new RaycastContext(vec3, vec4, net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, mc.player));
         return hit.getType() == net.minecraft.util.hit.HitResult.Type.MISS;
      } else {
         return false;
      }
   }

   private Vec3d getPosePos(PoseKind poseKind) {
      if (poseKind == PoseKind.BASE) {
         return mc.player.getEntityPos();
      } else {
         return poseKind == PoseKind.SNEAKING
            ? mc.player.getEntityPos().add(0.0, (double)mc.player.getEyeHeight(EntityPose.CROUCHING), 0.0)
            : mc.player.getEyePos();
      }
   }

   private boolean isStuckCrystal(EndCrystalEntity crystal) {
      Long value = (Long)this.mapValue.get(crystal.getId());
      return value != null && (Long)this.stuck.getValue() > 0L && System.nanoTime() / 1000000L - value < (Long)this.stuck.getValue();
   }

   private boolean canReplaceNow() {
      long time = (Long)this.replace.getValue();
      return time < 0L || this.replaceTimer.hasElapsed(time);
   }

   private long getAttackCooldown(Entity entity) {
      if (entity == null) {
         return 9223372036854775807L;
      } else {
         long time = this.crystalAttackTimes.getOrDefault(entity.getId(), 0L);
         return Math.max(0L, System.nanoTime() / 1000000L - time);
      }
   }

   private Vec3d getBreakVec(EndCrystalEntity crystal) {
      Box box = crystal.getBoundingBox();
      Vec3d vec3 = this.pickMultipoint(box, (Integer)this.breakMultipoint.getValue());
      return vec3 != null
         ? vec3
         : new Vec3d(crystal.getX(), crystal.getY() + (double)crystal.getEyeHeight(crystal.getPose()) * 0.5, crystal.getZ());
   }

   private Vec3d getBreakVecRelaxed(EndCrystalEntity crystal, BlockPos pos) {
      if (crystal == null) {
         return null;
      } else if (!(Boolean)this.relaxedRotationSetting.getValue()) {
         return this.getBreakVec(crystal);
      } else {
         BlockPos pos2 = pos == null ? crystal.getBlockPos().down() : pos;
         return this.getPlaceVec(pos2);
      }
   }

   private Vec3d pickMultipoint(Box box, int index) {
      if (box != null && index > 0 && mc.player != null && mc.world != null) {
         Vec3d vec3 = mc.player.getEyePos();
         Vec3d vec4 = null;
         double value = 1.7976931348623157E308;
         int index2 = Math.max(1, Math.min(16, index));

         for (int i = 0; i <= index2; i++) {
            for (int j = 0; j <= index2; j++) {
               for (int k = 0; k <= index2; k++) {
                  Vec3d vec5 = new Vec3d(
                     box.minX + (box.maxX - box.minX) * (double)i / (double)index2,
                     box.minY + (box.maxY - box.minY) * (double)j / (double)index2,
                     box.minZ + (box.maxZ - box.minZ) * (double)k / (double)index2
                  );
                  double value2 = vec3.squaredDistanceTo(vec5);
                  if (value2 < value) {
                     value = value2;
                     vec4 = vec5;
                  }
               }
            }
         }

         return vec4;
      } else {
         return null;
      }
   }

   private boolean isSolidBase(BlockState state) {
      return state.isOf(Blocks.OBSIDIAN) || state.isOf(Blocks.BEDROCK);
   }

   private boolean isReplaceableAt(BlockPos pos) {
      return mc.world.getBlockState(pos).isReplaceable();
   }

   private boolean isAirOrMining(BlockPos pos) {
      return mc.world.getBlockState(pos).isAir() || this.getMiningBlocks().contains(pos);
   }

   private boolean isSolidBaseAt(BlockPos pos) {
      return this.isSolidBase(mc.world.getBlockState(pos));
   }

   private boolean isMoveFixActive() {
      return AntiCheatModule.isS112Enabled();
   }

   private List<LivingEntity> getTargetCandidates() {
      ArrayList<LivingEntity> list = new ArrayList<>();
      double value = 324.0;

      for (LivingEntity entity : mc.world.getEntitiesByClass(LivingEntity.class, mc.player.getBoundingBox().expand(18.0), Entity::isAlive)) {
         if (this.isValidTarget(entity, null) && !(mc.player.squaredDistanceTo(entity) > value)) {
            list.add(entity);
         }
      }

      return list;
   }

   private boolean isValidTarget(LivingEntity entity, Vec3d vec3) {
      if (entity != null && entity != mc.player && entity.isAlive()) {
         if (entity instanceof PlayerEntity player && (player.isCreative() || player.isSpectator())) {
            return false;
         }

         if (!(Boolean)this.invisibles.getValue() && entity.isInvisible()) {
            return false;
         } else {
            boolean flag;
            if (entity instanceof PlayerEntity) {
               flag = (Boolean)this.players.getValue();
            } else if (entity instanceof HostileEntity) {
               flag = (Boolean)this.hostiles.getValue();
            } else if (entity instanceof AnimalEntity
               || entity instanceof AmbientEntity
               || entity.getType() == EntityType.SQUID
               || entity.getType() == EntityType.GLOW_SQUID) {
               flag = (Boolean)this.animals.getValue();
            } else if (entity instanceof Angerable) {
               flag = (Boolean)this.neutral.getValue() && !((Angerable)entity).hasAngerTime();
            } else {
               flag = false;
            }

            return !flag ? false : vec3 == null || entity.squaredDistanceTo(vec3) <= 144.0;
         }
      } else {
         return false;
      }
   }

   private boolean isFriendEntity(LivingEntity entity) {
      if (entity instanceof PlayerEntity player2 && lalahack.LaLaHack.friendManager != null && lalahack.LaLaHack.friendManager.isFriend(player2)) {
         return true;
      }

      return false;
   }

   private boolean shouldPause() {
      if (!(Boolean)this.multiTask.getValue() && mc.player.isUsingItem()) {
         return true;
      } else if ((Boolean)this.macePause.getValue() && MaceGodModule.INSTANCE != null && MaceGodModule.INSTANCE.isEnabled()) {
         return true;
      } else {
         if ((Boolean)this.pushPause.getValue() && BlockOuterModule.INSTANCE != null && BlockOuterModule.INSTANCE.isBusy()) {
            double value = (Double)this.pushPauseHealth.getValue();
            if (value <= -1.0) {
               return true;
            }

            LivingEntity entity = this.livingEntity;
            if (entity == null) {
               List<LivingEntity> list = this.getTargetCandidates();
               if (!list.isEmpty()) {
                  entity = (LivingEntity)list.get(0);
               }
            }

            if (entity == null || !((double)this.getTotalHealth(entity) < value)) {
               return true;
            }
         }

         return this.regearPause.getValue() && AutoRegearModule.INSTANCE != null && AutoRegearModule.INSTANCE.isEnabled()
            ? true
            : mc.currentScreen instanceof HandledScreen;
      }
   }

   private void resetPlacement() {
      this.crystalPlacementCandidate = null;
      this.existingCrystalFaceplaceCandidate = null;
      this.existingCrystalCandidate = null;
      this.newCrystalFaceplaceCandidate = null;
      this.endCrystalEntity = null;
      this.blockPos = null;
      this.livingEntity = null;
      this.amount = 0.0F;
      this.selfDamage = 0.0F;
      this.placementPaused = false;
      this.attackedThisTick = false;
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.revertOwned(this);
      }
   }

   private void tickStuckTimer() {
      long now = System.nanoTime() / 1000000L;
      long time = Math.max(0L, (Long)this.stuck.getValue());
      this.mapValue.entrySet().removeIf(entry -> this.isExpiredStuckEntry(now, time, entry));
   }

   private void pruneExpired() {
      if (!this.crystalExpiryTimes.isEmpty()) {
         long now = System.currentTimeMillis();
         ArrayList<Integer> list = new ArrayList<>();

         for (Entry entry : this.crystalExpiryTimes.entrySet()) {
            if (now >= (Long)entry.getValue()) {
               list.add((Integer)entry.getKey());
            }
         }

         for (int index : list) {
            this.crystalExpiryTimes.remove(index);
            Entity entity = mc.world.getEntityById(index);
            if (entity != null) {
               if (this.setDeadType.getValue() == EspMode.KILL || this.setDeadType.getValue() == EspMode.FULL) {
                  mc.world.removeEntity(index, net.minecraft.entity.Entity.RemovalReason.KILLED);
               }

               if (this.setDeadType.getValue() == EspMode.VISIBILITY || this.setDeadType.getValue() == EspMode.FULL) {
                  this.setValue.add(index);
               }
            }
         }
      }
   }

   private float getTotalHealth(LivingEntity entity) {
      return entity.getHealth() + entity.getAbsorptionAmount();
   }

   private RotateMode getRotateMode() {
      RotateMode rotateMode = (RotateMode)this.rotateModeSetting.getValue();
      if (rotateMode != RotateMode.DEFAULT) {
         return rotateMode.toRotateMode();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         return antiCheatModule == null ? RotateMode.NONE : (RotateMode)antiCheatModule.rotateModeSetting.getValue();
      }
   }

   private SwitchMode getSwitchMode() {
      SwitchMode11 switchMode11 = (SwitchMode11)this.swapModeSetting.getValue();
      if (switchMode11 != SwitchMode11.DEFAULT) {
         return switchMode11.toSwitchMode();
      } else {
         AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
         return antiCheatModule == null ? SwitchMode.NONE : (SwitchMode)antiCheatModule.switchModeSetting.getValue();
      }
   }

   @Subscribe
   @Override
   public void onRender3D(Render3DEvent event) {
      if (!isNotInGame()) {
         if (this.vec != null) {
            boolean flag = !this.fadeTimer.hasElapsed((Long)this.fadeTime.getValue());
            this.ratio = this.fade.getValue() ? lerp(this.ratio, flag ? 1.0 : 0.0, 0.2) : (flag ? 1.0 : 0.0);
            if (this.ratio <= 0.001) {
               this.renderPos = null;
            } else {
               this.renderPos = this.renderPos == null
                  ? this.vec
                  : new Vec3d(
                     lerp(this.renderPos.x, this.vec.x, 0.35),
                     lerp(this.renderPos.y, this.vec.y, 0.35),
                     lerp(this.renderPos.z, this.vec.z, 0.35)
                  );
               if ((Boolean)this.render.getValue()) {
                  Box box = new Box(
                     this.renderPos.x - 0.5,
                     this.renderPos.y,
                     this.renderPos.z - 0.5,
                     this.renderPos.x + 0.5,
                     this.renderPos.y + 1.0,
                     this.renderPos.z + 0.5
                  );
                  Color color = createColor((Color)this.renderBox.getValue(), this.ratio);
                  Color color2 = createColor((Color)this.renderLine.getValue(), this.ratio);
                  if (color.getAlpha() > 0) {
                     Render2DUtil.drawBoxOutline(event.getMatrices(), box, color);
                  }

                  if (color2.getAlpha() > 0) {
                     Render2DUtil.drawBoxOutlineWithWidth(event.getMatrices(), box, color2, (Float)this.renderWidth.getValue());
                  }

                  if ((Boolean)this.renderDamage.getValue() && this.amount > 0.0F) {
                     this.drawLabel(this.renderPos, this.decimalFormat.format((double)this.amount));
                  }
               }
            }
         }
      }
   }

   private void drawLabel(Vec3d vec3, String text) {
      Render2DUtil.drawText3D(
         vec3.add(0.0, 1.2, 0.0), text, (Float)this.scale.getValue(), 7.0F, ((Color)this.damageColor.getValue()).getRGB(), true
      );
   }

   public BlockPos getPlacePos() {
      CrystalPlacementCandidate crystalPlacementCandidate5 = this.crystalPlacementCandidate != null ? this.crystalPlacementCandidate : this.existingCrystalFaceplaceCandidate;
      return crystalPlacementCandidate5 == null ? null : crystalPlacementCandidate5.getBlockPos();
   }

   public float getAmount() {
      return this.amount;
   }

   public static AutoCrystalModule getAutoCrystalModule() {
      return autoCrystalModule;
   }

   public Setting getFriendProtectDamage() {
      return this.friendProtectDamage;
   }

   public void attackCrystalSoon(EndCrystalEntity crystal) {
      if (crystal != null && !isNotInGame() && this.isEnabled() && this.isValidCrystal(crystal)) {
         this.rotateThenRun(this.getBreakVecRelaxed(crystal, null), () -> this.attackCrystalWithRotation(crystal));
      }
   }

   public void resetBreakTimer() {
      this.breakTimer.reset();
   }

   public static boolean isReadyFor(int index) {
      return autoCrystalModule != null && autoCrystalModule.isEnabled() && autoCrystalModule.setValue.contains(index);
   }

   public static BlockPos getRegistryPos() {
      return autoCrystalModule != null && autoCrystalModule.isEnabled() && autoCrystalModule.vec != null ? BlockPos.ofFloored(autoCrystalModule.vec) : null;
   }

   private static List<BlockPos> collectNearbyPositions() {
      ArrayList<BlockPos> list = new ArrayList<>();

      for (int i = -7; i <= 7; i++) {
         for (int j = -7; j <= 7; j++) {
            for (int k = -7; k <= 7; k++) {
               if (i * i + j * j + k * k < 49) {
                  list.add(new BlockPos(i, j, k));
               }
            }
         }
      }

      return List.copyOf(list);
   }

   private static Vec3d createVec3d(BlockPos pos) {
      return new Vec3d((double)pos.getX() + 0.5, (double)pos.getY() + 1.0, (double)pos.getZ() + 0.5);
   }

   private static Vec3d centerOf(BlockPos pos) {
      return new Vec3d((double)pos.getX() + 0.5, (double)pos.getY(), (double)pos.getZ() + 0.5);
   }

   private static double lerp(double value, double value2, double value3) {
      return value + (value2 - value) * Math.max(0.0, Math.min(1.0, value3));
   }

   private static Color createColor(Color color, double value) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0, Math.min(255, (int)Math.round((double)color.getAlpha() * value))));
   }

   private void attackCrystalWithRotation(EndCrystalEntity crystal) {
      this.attackCrystal(crystal);
   }

   private boolean isExpiredStuckEntry(long time, long time2, Entry entry) {
      int index = (Integer)entry.getKey();
      Entity entity = mc.world.getEntityById(index);
      boolean flag = time == 0L || time2 - (Long)entry.getValue() >= time;
      if (entity != null && !flag) {
         return false;
      } else {
         this.attackedCrystalIds.remove(index);
         if (entity == null) {
            this.setValue.remove(index);
         }

         return true;
      }
   }

   private double selfDamageOfCrystal(EndCrystalEntity crystal) {
      return (double)this.calcCrystalDamage(
         this.snapshotHitbox(mc.player, this.prediction.getValue() && this.predictionSelf.getValue() ? (Integer)this.predictionBreak.getValue() : 0),
         crystal.getEntityPos(),
         null
      );
   }

   private double breakPriorityScore(EndCrystalEntity crystal) {
      float value = this.calcCrystalDamage(
         this.snapshotHitbox(mc.player, this.prediction.getValue() && this.predictionSelf.getValue() ? (Integer)this.predictionBreak.getValue() : 0),
         crystal.getEntityPos(),
         null
      );
      return (double)value + mc.player.getEyePos().squaredDistanceTo(this.getBreakVec(crystal)) * 0.001;
   }

   private boolean isCrystalStuck(EndCrystalEntity crystal) {
      return this.getAttackCooldown(crystal) >= (Long)this.stuck.getValue();
   }

   private static boolean isStackOfItem(Item item, ItemStack stack) {
      return stack.isOf(item);
   }

   private static void runBreakAction(Runnable action, Hand hand) {
      action.run();
   }

   private static boolean isAntiWeaknessItem(ItemStack stack) {
      return stack.isIn(ItemTags.SWORDS) || stack.isIn(ItemTags.AXES);
   }

   private void performCrystalAttack(EndCrystalEntity crystal, boolean[] value) {
      Hand hand = mc.player.getOffHandStack().isOf(Items.END_CRYSTAL) ? Hand.OFF_HAND : Hand.MAIN_HAND;

      for (int i = 0; i < this.breakAttempts.getValue(); i++) {
         mc.interactionManager.attackEntity(mc.player, crystal);
         this.handleSwing(hand, (SwingMode8)this.breakSwing.getValue(), null);
         value[0] = true;
      }
   }

   private static boolean isBaseBlockItem(ItemStack stack) {
      return stack.isOf(Items.OBSIDIAN) || stack.isOf(Items.CRYING_OBSIDIAN);
   }

   private void performCrystalPlace(BlockHitResult hit, BlockPos pos, Hand hand) {
      for (int i = 0; i < this.placeAttemptsSetting.getValue(); i++) {
         ActionResult actionResult = mc.interactionManager.interactBlock(mc.player, hand, hit);
         this.handleSwing(hand, (SwingMode8)this.placeSwingSetting.getValue(), actionResult);
      }

      if ((Boolean)this.simulate.getValue()) {
         this.simulatePlacement(pos);
      }

      this.tickExtend();
      this.stopwatch.reset();
      this.vec = centerOf(pos);
      this.fadeTimer.reset();
   }

   private void placeCrystalAtWithRotation(BlockPos pos) {
      this.placeCrystalAt(pos);
   }

   private void attackCrystalAndReplace(EndCrystalEntity crystal) {
      this.attackCrystal(crystal);
      if (this.attackedThisTick) {
         if (this.canReplaceNow()) {
            this.resetState(false);
            this.tickPlace();
         }
      }
   }

   private void placeOnPosWithRotation(BlockPos pos) {
      this.placeOnPos(pos);
   }

   private double friendDamageAt(CrystalPlacementCandidate crystalPlacementCandidate5) {
      return (double)this.calcFriendDamageAt(crystalPlacementCandidate5.getBlockPos());
   }

   private static double entityTopY(LivingEntity entity) {
      return entity.getY() + 1.0;
   }

   private void attackNewCrystal(EndCrystalEntity crystal) {
      this.attackCrystal(crystal);
   }

   private static boolean isCrystalRemoved(Integer integer) {
      return mc.world.getEntityById(integer) == null;
   }

   private static boolean isSimulatedCrystalAt(BlockPos pos, SimulatedCrystal simulatedCrystal) {
      return simulatedCrystal.getBlockPos().equals(pos);
   }

   private boolean renderStyleVisible(Object object) {
      return this.pageSetting.getValue() == ModuleOption4.RENDER;
   }

   private boolean renderVisible(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption4.RENDER;
   }

   private boolean predictionVisible(Object object) {
      return this.pageSetting.getValue() == ModuleOption4.PREDICTION;
   }

   private boolean basePlaceVisible(Object object) {
      return this.pageSetting.getValue() == ModuleOption4.BASE;
   }

   private boolean spoofOnlyWorkingVisible(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption4.MAIN && this.itemSpoof.getValue() != OffhandItem.OFF;
   }

   private boolean itemSpoofVisible(OffhandItem offhandItem) {
      return this.pageSetting.getValue() == ModuleOption4.MAIN;
   }

   private boolean breakMiscVisible(Object object) {
      return this.pageSetting.getValue() == ModuleOption4.MAIN;
   }

   private boolean placeBreakVisible(Object object) {
      return this.pageSetting.getValue() == ModuleOption4.MAIN;
   }

   private boolean suicideVisible(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption4.CALCULATIONS;
   }

   private boolean factorVisible(Float value) {
      return this.pageSetting.getValue() == ModuleOption4.CALCULATIONS && this.calculationSetting.getValue() == SortMetric_0623.BALANCE;
   }

   private boolean balanceVisible(Float value) {
      return this.pageSetting.getValue() == ModuleOption4.CALCULATIONS && this.calculationSetting.getValue() == SortMetric_0623.BALANCE;
   }

   private boolean maxSelfDamageVisible(Double value) {
      return this.pageSetting.getValue() == ModuleOption4.CALCULATIONS;
   }

   private boolean minDamageVisible(Double value) {
      return this.pageSetting.getValue() == ModuleOption4.CALCULATIONS;
   }

   private boolean evaluationVisible(SortMetric sortMetric) {
      return this.pageSetting.getValue() == ModuleOption4.CALCULATIONS;
   }

   private boolean calculationVisible(SortMetric_0623 sortMetric_0623) {
      return this.pageSetting.getValue() == ModuleOption4.CALCULATIONS;
   }

   private boolean terrainVisible(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption4.CALCULATIONS;
   }

   private boolean ignoreYYVisible(Double value) {
      return this.pageSetting.getValue() == ModuleOption4.CALCULATIONS && (Boolean)this.ignoreYSetting.getValue();
   }

   private boolean ignoreYVisible(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption4.CALCULATIONS;
   }

   private boolean feetLevelPriorityVisible(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption4.INTERACTION;
   }

   private boolean relaxedRotationVisible(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption4.INTERACTION;
   }

   private boolean rotateModeVisible(RotateMode rotateMode) {
      return this.pageSetting.getValue() == ModuleOption4.INTERACTION;
   }

   private boolean mainPageVisible(Object object) {
      return this.pageSetting.getValue() != ModuleOption4.RENDER;
   }
}
