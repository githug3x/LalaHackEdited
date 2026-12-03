package lalahack.mod.modules.combat;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.block.RespawnAnchorBlock;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.render.Render3DEvent;
import lalahack.mod.modules.player.SpeedMineModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.rotation.rotation_mode.RotateMode5;
import lalahack.mod.settings.enums.combat.rotation.swing.SwingMode3;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.mod.settings.enums.ui.ModuleOption2;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.domain.world.BlockUtil;
import lalahack.util.entity.combat.AnchorPlacementTarget;
import lalahack.util.entity.combat.HitboxPredictionUtil;
import lalahack.util.entity.player.EntityInventorySnapshot;
import lalahack.util.misc.game.MotionPrediction;
import lalahack.util.misc.support.SwingMode;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.enums.SwitchResult;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public class AutoAnchorModule extends Module {
   public static AutoAnchorModule INSTANCE;
   private static final DecimalFormat constantValue = new DecimalFormat("0.0");
   public final Setting<ModuleOption2> pageSetting = this.addEnum("Page", ModuleOption2.GENERAL);
   public final Setting<Double> targetRangeSetting = this.addNumber("TargetRange", 10.0, 1.0, 15.0, 0.5);
   public final Setting<Double> placeRangeSetting = this.addNumber("PlaceRange", 5.0, 1.0, 6.0, 0.1);
   public final Setting<Long> delaySetting = this.addNumber("Delay", 40L, 0L, 500L, 5L);
   public final Setting<Boolean> detectMiningSetting = this.addBoolean("DetectMining", true);
   public final Setting<Boolean> breakCrystalSetting = this.addBoolean("BreakCrystal", true);
   public final Setting<SwitchMode> switchModeSetting = this.addEnum("SwitchMode", SwitchMode.INVENTORY);
   public final Setting<SwingMode3> swingModeSetting = this.addEnum("SwingMode", SwingMode3.PACKET);
   public final Setting<Boolean> asyncSetting = this.addBoolean("Async", true);
   public final Setting<Boolean> predictionSetting = this.addBoolean("Prediction", true);
   public final Setting<Integer> predictTicksSetting = this.addNumber("PredictTicks", 2, 0, 10);
   public final Setting<Boolean> predictSelfSetting = this.addBoolean("PredictSelf", true);
   public final Setting<Double> minDamageSetting = this.addNumber("MinDamage", 4.0, 1.0, 36.0, 0.5);
   public final Setting<Double> maxSelfDamageSetting = this.addNumber("MaxSelfDamage", 10.0, 1.0, 36.0, 0.5);
   public final Setting<Double> damageRatioSetting = this.addNumber("DamageRatio", 1.2, 0.1, 3.0, 0.1);
   public final Setting<Boolean> safetySetting = this.addBoolean("Safety", true);
   public final Setting<Boolean> ignoreNakedsSetting = this.addBoolean("IgnoreNakeds", false);
   public final Setting<RotateMode5> rotateModeSetting = this.addEnum("RotateMode", RotateMode5.NONE);
   public final Setting<Boolean> renderSetting = this.addBoolean("Render", true);
   public final Setting<Color> fillSetting = this.addColor("Fill", 255, 120, 0, 40);
   public final Setting<Color> boxSetting = this.addColor("Box", 255, 140, 0, 255);
   public final Setting<Boolean> renderDamageSetting = this.addBoolean("RenderDamage", true);
   private final ExecutorService executorService = Executors.newSingleThreadExecutor(AutoAnchorModule::calcThreadFactory);
   private final AtomicBoolean atomicBoolean = new AtomicBoolean(false);
   private final StopwatchTimer stopwatch = new StopwatchTimer();
   private volatile AnchorPlacementTarget anchorPlacementTarget;
   private static final MotionPrediction defaultMotionPrediction = new MotionPrediction(false, 1.0, 1.0, 1.0);

   public AutoAnchorModule() {
      super("AutoAnchor", "Automatically places, charges and explodes respawn anchors.", Category.COMBAT);
      INSTANCE = this;
      this.initSettingsVisibility();
   }

   private void initSettingsVisibility() {
      this.targetRangeSetting.setVisibility(this::targetRangeVisibility);
      this.placeRangeSetting.setVisibility(this::placeRangeVisibility);
      this.delaySetting.setVisibility(this::delayVisibility);
      this.detectMiningSetting.setVisibility(this::detectMiningVisibility);
      this.breakCrystalSetting.setVisibility(this::breakCrystalVisibility);
      this.switchModeSetting.setVisibility(this::switchModeVisibility);
      this.swingModeSetting.setVisibility(this::swingModeVisibility);
      this.asyncSetting.setVisibility(this::asyncVisibility);
      this.predictionSetting.setVisibility(this::predictionVisibility);
      this.predictTicksSetting.setVisibility(this::predictTicksVisibility);
      this.predictSelfSetting.setVisibility(this::predictSelfVisibility);
      this.minDamageSetting.setVisibility(this::minDamageVisibility);
      this.maxSelfDamageSetting.setVisibility(this::maxSelfDamageVisibility);
      this.damageRatioSetting.setVisibility(this::damageRatioVisibility);
      this.safetySetting.setVisibility(this::safetyVisibility);
      this.ignoreNakedsSetting.setVisibility(this::ignoreNakedsVisibility);
      this.rotateModeSetting.setVisibility(this::rotateModeVisibility);
      this.renderSetting.setVisibility(this::renderVisibility);
      this.fillSetting.setVisibility(this::fillVisibility);
      this.boxSetting.setVisibility(this::boxVisibility);
      this.renderDamageSetting.setVisibility(this::renderDamageVisibility);
   }

   @Override
   public void onEnable() {
      this.anchorPlacementTarget = null;
      this.atomicBoolean.set(false);
      this.stopwatch.reset();
   }

   @Override
   public void onDisable() {
      this.anchorPlacementTarget = null;
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.revertOwned(this);
      }
   }

   @Override
   public String getDisplayInfo() {
      return this.anchorPlacementTarget != null && this.anchorPlacementTarget.getPlayer2() != null
         ? this.anchorPlacementTarget.getPlayer2().getName().getString() + ", " + constantValue.format(this.anchorPlacementTarget.getRatio())
         : null;
   }

   @Subscribe
   public void onClientTickAnchor(ClientTickEvent event) {
      if (!isNotInGame() && !mc.player.isSpectator()) {
         if (mc.world.getRegistryKey() == World.NETHER) {
            this.anchorPlacementTarget = null;
         } else if (this.hasItemOrSwitch(Items.RESPAWN_ANCHOR) && this.hasItemOrSwitch(Items.GLOWSTONE)) {
            if ((Boolean)this.asyncSetting.getValue()) {
               this.submitAsyncSearch();
            } else {
               this.anchorPlacementTarget = this.findPlacementTarget();
            }

            if (this.anchorPlacementTarget != null && this.stopwatch.hasElapsed((Long)this.delaySetting.getValue())) {
               this.tryPlaceAnchor(this.anchorPlacementTarget);
               this.stopwatch.reset();
            }
         } else {
            this.anchorPlacementTarget = null;
         }
      } else {
         this.anchorPlacementTarget = null;
      }
   }

   private void tryPlaceAnchor(AnchorPlacementTarget anchorPlacementTarget2) {
      BlockPos pos = anchorPlacementTarget2.getBlockPos();
      if (pos != null) {
         if (!(Boolean)this.detectMiningSetting.getValue() || !this.isSpeedMineTarget(pos)) {
            Direction dir = BlockUtil.findDirection(pos, (Double)this.placeRangeSetting.getValue());
            if (dir != null) {
               Vec3d vec = BlockUtil.getPlacementVec(pos, dir);
               this.runWithRotation(vec, () -> this.performAnchorAction(pos, dir));
            }
         }
      }
   }

   private void placeBlockAt(BlockPos pos, Direction dir) {
      BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(pos), dir, pos, false);
      mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
      this.swingHand(Hand.MAIN_HAND);
   }

   private void breakCrystalsAround(BlockPos pos) {

      for (EndCrystalEntity crystal : mc.world.getEntitiesByClass(EndCrystalEntity.class, new Box(pos), Entity::isAlive)) {
         if (!(mc.player.squaredDistanceTo(crystal) > 36.0)) {
            mc.interactionManager.attackEntity(mc.player, crystal);
            this.swingHand(Hand.MAIN_HAND);
         }
      }
   }

   private void submitAsyncSearch() {
      if (this.atomicBoolean.compareAndSet(false, true)) {
         List<PlayerEntity> list = this.getNearbyPlayers();
         this.executorService.execute(() -> this.computeTargetAsync(list));
      }
   }

   private AnchorPlacementTarget findPlacementTarget() {
      return this.computeBestTarget(this.getNearbyPlayers());
   }

   private AnchorPlacementTarget computeBestTarget(List<PlayerEntity> list) {
      if (mc.player != null && mc.world != null && !list.isEmpty()) {
         BlockPos pos = mc.player.getBlockPos();
         int index = (int)Math.ceil((Double)this.placeRangeSetting.getValue());
         double value = (Double)this.placeRangeSetting.getValue() * (Double)this.placeRangeSetting.getValue();
         BlockPos pos2 = null;
         PlayerEntity player = null;
         double value2 = 0.0;
         double value3 = 0.0;
         int index2 = this.predictionSetting.getValue() && this.predictSelfSetting.getValue() ? (Integer)this.predictTicksSetting.getValue() : 0;
         Box box = this.getPredictedHitbox(mc.player, index2);

         for (int i = -index; i <= index; i++) {
            for (int j = -index; j <= index; j++) {
               for (int k = -index; k <= index; k++) {
                  BlockPos pos3 = pos.add(i, j, k);
                  if (!(mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos3)) > value)) {
                     BlockState state = mc.world.getBlockState(pos3);
                     boolean flag = state.getBlock() instanceof RespawnAnchorBlock;
                     if ((state.isReplaceable() || flag)
                        && (flag || !this.isBlockOccupied(pos3))
                        && BlockUtil.findDirection(pos3, (Double)this.placeRangeSetting.getValue()) != null
                        && (!(Boolean)this.detectMiningSetting.getValue() || !this.isSpeedMineTarget(pos3))) {
                        Vec3d vec = Vec3d.ofCenter(pos3);
                        float value4 = this.calcExplosionDamage(mc.player, box, vec, pos3);
                        if ((Boolean)this.safetySetting.getValue()) {
                           float value5 = mc.player.getHealth() + mc.player.getAbsorptionAmount();
                           if (value4 >= value5) {
                              continue;
                           }
                        }

                        if (!((double)value4 > (Double)this.maxSelfDamageSetting.getValue())) {
                           for (PlayerEntity player2 : list) {
                              int index3 = this.predictionSetting.getValue() ? (Integer)this.predictTicksSetting.getValue() : 0;
                              Box box2 = this.getPredictedHitbox(player2, index3);
                              float value6 = this.calcExplosionDamage(player2, box2, vec, pos3);
                              if (!((double)value6 < (Double)this.minDamageSetting.getValue())
                                 && !((double)(value6 / Math.max(1.0F, value4)) < (Double)this.damageRatioSetting.getValue())
                                 && (double)value6 > value2) {
                                 value2 = (double)value6;
                                 value3 = (double)value4;
                                 pos2 = pos3;
                                 player = player2;
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         return pos2 != null && player != null ? new AnchorPlacementTarget(player, pos2, value2, value3) : null;
      } else {
         return null;
      }
   }

   private float calcExplosionDamage(PlayerEntity player, Box box, Vec3d vec, BlockPos pos) {
      return EntityInventorySnapshot.calcExplosionDamageExcluding(mc.world, player, box, vec, null, false, true, Set.of(pos)) * 0.833F;
   }

   private boolean isBlockOccupied(BlockPos pos) {
      Box box = new Box(pos);

      for (Entity entity : mc.world.getEntitiesByClass(Entity.class, box, Entity::isAlive)) {
         if (!(entity instanceof ItemEntity)
            && !(entity instanceof ExperienceOrbEntity)
            && (!(entity instanceof EndCrystalEntity) || !(Boolean)this.breakCrystalSetting.getValue())
            && entity.getBoundingBox().intersects(box)) {
            return true;
         }
      }

      return false;
   }

   private Box getPredictedHitbox(PlayerEntity player, int index) {
      if (player == null) {
         return null;
      } else if ((Boolean)this.predictionSetting.getValue() && index > 0) {
         int index2 = Math.max(0, Math.min(10, index));
         Box box = HitboxPredictionUtil.predictHitbox(mc.world, player, index2, defaultMotionPrediction);
         return box != null ? box : player.getBoundingBox();
      } else {
         return player.getBoundingBox();
      }
   }

   private void runWithRotation(Vec3d vec, Runnable action) {
      if (action != null) {
         RotateMode rotateMode = this.getRotateMode();
         if (vec == null || rotateMode == RotateMode.NONE || lalahack.LaLaHack.rotationManager == null) {
            action.run();
         } else if (rotateMode == RotateMode.C06) {
            lalahack.LaLaHack.rotationManager.rotateOnTick(AimRotation.fromVec(vec), 750, action);
         } else {
            lalahack.LaLaHack.rotationManager.requestSilentRotationWithMode(AimRotation.fromVec(vec), action, rotateMode);
         }
      }
   }

   private void swingHand(Hand param1) {
      if (mc.player == null) return;
      switch (this.swingModeSetting.getValue()) {
         case MAIN -> mc.player.swingHand(Hand.MAIN_HAND);
         case OFF -> mc.player.swingHand(Hand.OFF_HAND);
         case PACKET -> { if (mc.player.networkHandler != null) mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.HandSwingC2SPacket(param1)); }
         case AUTO -> mc.player.swingHand(param1);
         case NONE -> {}
      }
   }

   private boolean isSpeedMineTarget(BlockPos pos) {
      return pos != null && (pos.equals(SpeedMineModule.getTargetBlockPos()) || pos.equals(SpeedMineModule.blockPos));
   }

   private boolean hasItemOrSwitch(Item item) {
      if (mc.player == null) {
         return false;
      } else if (!mc.player.getMainHandStack().isOf(item) && !mc.player.getOffHandStack().isOf(item)) {
         SwitchMode switchMode = this.resolveSwitchMode();
         if (switchMode == SwitchMode.NONE) {
            return false;
         } else {
            int index = switchMode == SwitchMode.INVENTORY ? 36 : 9;

            for (int i = 0; i < index; i++) {
               if (mc.player.getInventory().getStack(i).isOf(item)) {
                  return true;
               }
            }

            return false;
         }
      } else {
         return true;
      }
   }

   private List<PlayerEntity> getNearbyPlayers() {
      ArrayList<PlayerEntity> list = new ArrayList<>();
      double value = (Double)this.targetRangeSetting.getValue() * (Double)this.targetRangeSetting.getValue();

      for (PlayerEntity player : mc.world.getPlayers()) {
         if (player != mc.player
            && player.isAlive()
            && !player.isSpectator()
            && !player.isCreative()
            && (lalahack.LaLaHack.friendManager == null || !lalahack.LaLaHack.friendManager.isFriend(player))
            && (!(Boolean)this.ignoreNakedsSetting.getValue() || !this.hasArmorEquipped(player))
            && mc.player.squaredDistanceTo(player) <= value) {
            list.add(player);
         }
      }

      return list;
   }

   private boolean hasArmorEquipped(PlayerEntity player) {

      for (EquipmentSlot slotType : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         ItemStack stack = player.getEquippedStack(slotType);
         if (!stack.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   private RotateMode getRotateMode() {
      return switch (this.rotateModeSetting.getValue()) {
         case SMOOTH -> RotateMode.SMOOTH;
         case ONTICK -> RotateMode.ONTICK;
         case C06 -> RotateMode.C06;
         default -> RotateMode.NONE;
      };
   }

   private SwitchMode resolveSwitchMode() {
      SwitchMode mode = this.switchModeSetting.getValue();
      return mode == SwitchMode.DEFAULT ? SwitchMode.NONE : mode;
   }

   @Subscribe
   @Override
   public void onRender3D(Render3DEvent event) {
      if ((Boolean)this.renderSetting.getValue() && this.anchorPlacementTarget != null && this.anchorPlacementTarget.getBlockPos() != null) {
         BlockPos pos = this.anchorPlacementTarget.getBlockPos();
         Box box = new Box(pos);
         Render2DUtil.drawBoxOutline(event.getMatrices(), box, (Color)this.fillSetting.getValue());
         Render2DUtil.drawBoxOutlineWithWidth(event.getMatrices(), box, (Color)this.boxSetting.getValue(), 1.0F);
         if ((Boolean)this.renderDamageSetting.getValue() && this.anchorPlacementTarget.getRatio() > 0.0) {
            Render2DUtil.drawText3D(Vec3d.ofCenter(pos), constantValue.format(this.anchorPlacementTarget.getRatio()), 1.0F, 7.0F, -1, true);
         }
      }
   }

   private void computeTargetAsync(List<PlayerEntity> list) {
      try {
         this.anchorPlacementTarget = this.computeBestTarget(list);
      } catch (Throwable cause) {
         this.atomicBoolean.set(false);
         return;
      }

      this.atomicBoolean.set(false);
   }

   private void performAnchorAction(BlockPos pos, Direction dir) {
      BlockState state = mc.world.getBlockState(pos);
      if (!(state.getBlock() instanceof RespawnAnchorBlock)) {
         if (!this.isBlockOccupied(pos)) {
            if ((Boolean)this.breakCrystalSetting.getValue()) {
               this.breakCrystalsAround(pos);
            }

            SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(AutoAnchorModule::isRespawnAnchorItem, this.resolveSwitchMode(), this);
            if (switchResult.isSuccess()) {
               try {
                  BlockUtil.tryPlaceBlock(pos, false, Hand.MAIN_HAND, true, dir);
                  this.swingHand(Hand.MAIN_HAND);
               } finally {
                  lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
               }
            }
         }
      } else {
         int index = (Integer)state.get(RespawnAnchorBlock.CHARGES);
         if (index < 1) {
            SwitchResult switchResult2 = lalahack.LaLaHack.itemSwitchManager.switchItem(AutoAnchorModule::isGlowstoneItem, this.resolveSwitchMode(), this);
            if (switchResult2.isSuccess()) {
               try {
                  this.placeBlockAt(pos, dir);
               } finally {
                  lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult2);
               }
            }
         }

         SwitchResult switchResult3 = lalahack.LaLaHack.itemSwitchManager.switchItem(AutoAnchorModule::isNotGlowstoneItem, this.resolveSwitchMode(), this);
         if (switchResult3.isSuccess()) {
            try {
               this.placeBlockAt(pos, dir);
            } finally {
               lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult3);
            }
         }
      }
   }

   private static boolean isNotGlowstoneItem(ItemStack stack) {
      return !stack.isOf(Items.GLOWSTONE);
   }

   private static boolean isGlowstoneItem(ItemStack stack) {
      return stack.isOf(Items.GLOWSTONE);
   }

   private static boolean isRespawnAnchorItem(ItemStack stack) {
      return stack.isOf(Items.RESPAWN_ANCHOR);
   }

   private boolean renderDamageVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption2.RENDER && (Boolean)this.renderSetting.getValue();
   }

   private boolean boxVisibility(Color color) {
      return this.pageSetting.getValue() == ModuleOption2.RENDER && (Boolean)this.renderSetting.getValue();
   }

   private boolean fillVisibility(Color color) {
      return this.pageSetting.getValue() == ModuleOption2.RENDER && (Boolean)this.renderSetting.getValue();
   }

   private boolean renderVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption2.RENDER;
   }

   private boolean rotateModeVisibility(RotateMode5 rotateMode5) {
      return this.pageSetting.getValue() == ModuleOption2.ROTATION;
   }

   private boolean ignoreNakedsVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption2.CALC;
   }

   private boolean safetyVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption2.CALC;
   }

   private boolean damageRatioVisibility(Double value) {
      return this.pageSetting.getValue() == ModuleOption2.CALC;
   }

   private boolean maxSelfDamageVisibility(Double value) {
      return this.pageSetting.getValue() == ModuleOption2.CALC;
   }

   private boolean minDamageVisibility(Double value) {
      return this.pageSetting.getValue() == ModuleOption2.CALC;
   }

   private boolean predictSelfVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption2.CALC && (Boolean)this.predictionSetting.getValue();
   }

   private boolean predictTicksVisibility(Integer integer) {
      return this.pageSetting.getValue() == ModuleOption2.CALC && (Boolean)this.predictionSetting.getValue();
   }

   private boolean predictionVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption2.CALC;
   }

   private boolean asyncVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption2.CALC;
   }

   private boolean swingModeVisibility(SwingMode3 swingMode3) {
      return this.pageSetting.getValue() == ModuleOption2.GENERAL;
   }

   private boolean switchModeVisibility(SwitchMode switchMode) {
      return this.pageSetting.getValue() == ModuleOption2.GENERAL;
   }

   private boolean breakCrystalVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption2.GENERAL;
   }

   private boolean detectMiningVisibility(Boolean value) {
      return this.pageSetting.getValue() == ModuleOption2.GENERAL;
   }

   private boolean delayVisibility(Long value) {
      return this.pageSetting.getValue() == ModuleOption2.GENERAL;
   }

   private boolean placeRangeVisibility(Double value) {
      return this.pageSetting.getValue() == ModuleOption2.GENERAL;
   }

   private boolean targetRangeVisibility(Double value) {
      return this.pageSetting.getValue() == ModuleOption2.GENERAL;
   }

   private static Thread calcThreadFactory(Runnable action) {
      Thread thread = new Thread(action, "AutoAnchor-Calc-Thread");
      thread.setDaemon(true);
      return thread;
   }
}
