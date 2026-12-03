package lalahack.mod.modules.movement;

import bichi.event.system.Subscribe;
import mixin.entity.AccessorFireworkRocketEntity;
import mixin.render.AccessorClientLevel;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.PendingUpdateManager;
import lalahack.api.events.base.RisingEdgeTrigger;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.world.LookVectorEvent;
import lalahack.api.events.world.PlayerMoveEvent;
import lalahack.mod.modules.combat.AutoSpearModule;
import lalahack.mod.modules.misc.FollowerModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.player.VanillaMode2;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.mod.settings.enums.ui.Keybind;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.domain.movement.InputRotation;
import lalahack.util.entity.world.ElytraSteeringMath;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.enums.SwitchResult;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public class ElytraFlyModule extends Module {
   private static ElytraFlyModule elytraFlyModule;
   public final Setting<Boolean> nCPControlRotationSetting = this.addBoolean("NCPControlRotation", true);
   public final Setting<Double> nCPHalfPitchSetting = this.addNumber("NCPHalfPitch", -45.0, -90.0, 90.0, 1.0);
   public final Setting<Boolean> fireworkRotationSetting = this.addBoolean("FireworkRotation", true);
   public final Setting<Boolean> fireworkRotationOnlyUpSetting = this.addBoolean("FireworkRotationOnlyUp", true);
   public final Setting<Boolean> fireworkSetting = this.addBoolean("Firework", true);
   public final Setting<Boolean> fireworkOnlyUpSetting = this.addBoolean("FireworkOnlyUp", true);
   public final Setting<Double> fireworkDelaySetting = this.addNumber("FireworkDelay", 200.0, 200.0, 10000.0, 50.0);
   public final Setting<VanillaMode2> upModeSetting = this.addEnum("UpMode", VanillaMode2.Vanilla);
   public final Setting<Double> liftRateSetting = this.addNumber("LiftRate", 0.04, 0.005, 0.2, 0.005);
   public final Setting<Double> upMultiplierSetting = this.addNumber("UpMultiplier", 1.1, 0.5, 10.0, 0.1);
   public final Setting<Double> horizLossSetting = this.addNumber("HorizLoss", 0.5, 0.0, 2.0, 0.05);
   public final Setting<Double> fallSpeedSetting = this.addNumber("FallSpeed", 10.0, 0.0, 10.0, 0.1);
   public final Setting<Double> speedSetting = this.addNumber("Speed", 1.8000000000000003, 0.1, 10.0, 0.1);
   public final Setting<Keybind> boostBindSetting = this.addKeybind("BoostBind", Keybind.createKeybind());
   public final Setting<Boolean> normalBoostSetting = this.addBoolean("NormalBoost", true);
   public final Setting<Double> normalStartSpeedSetting = this.addNumber("NormalStartSpeed", 1.8000000000000003, 0.1, 5.0, 0.1);
   public final Setting<Double> normalBypassRateSetting = this.addNumber("NormalBypassRate", 0.02, 0.01, 0.2, 0.01);
   public final Setting<Double> normalRateTimeSetting = this.addNumber("NormalRateTime", 10.0, 10.0, 1000.0, 10.0);
   public final Setting<Boolean> resetBoostOnAscentSetting = this.addBoolean("ResetBoostOnAscent", true);
   public final Setting<Long> ascentDelaySetting = this.addNumber("AscentDelay", 100L, 0L, 500L, 10L);
   public final Setting<Boolean> slownessBypassSetting = this.addBoolean("SlownessBypass", true);
   public final Setting<Double> startSpeedSetting = this.addNumber("StartSpeed", 0.4, 0.1, 5.0, 0.1);
   public final Setting<Double> bypassRateSetting = this.addNumber("BypassRate", 0.02, 0.01, 0.2, 0.01);
   public final Setting<Double> rateTimeSetting = this.addNumber("RateTime", 10.0, 10.0, 1000.0, 10.0);
   public final Setting<Boolean> speedLimitSetting = this.addBoolean("SpeedLimit", true);
   public final Setting<Double> maxSpeedSetting = this.addNumber("MaxSpeed", 7.3, 0.1, 10.0, 0.1);
   public final Setting<Double> maxSlowSpeedSetting = this.addNumber("MaxSlowSpeed", 4.0, 0.1, 10.0, 0.1);
   public final Setting<Boolean> noDragSetting = this.addBoolean("NoDrag", true);
   public final Setting<Double> downSpeedSetting = this.addNumber("DownSpeed", 1.9000000000000001, 0.1, 10.0, 0.1);
   private final StopwatchTimer stopwatch = new StopwatchTimer();
   private final StopwatchTimer fireworkTimer = new StopwatchTimer();
   private final RisingEdgeTrigger risingEdgeTrigger = new RisingEdgeTrigger();
   private double ratio;
   private float amount;
   private float pitch;
   private final StopwatchTimer ascentTimer;
   private boolean flagValue;
   private BlockPos blockPos;
   private float targetYaw;
   private float targetPitch;
   private double boostSpeed;
   private boolean boostActive;
   private boolean diving;

   public ElytraFlyModule() {
      super("ElytraFly", "ForeverHack Elytra flight.", Category.MOVEMENT);
      this.ratio = -1.0;
      this.ascentTimer = new StopwatchTimer();
      this.flagValue = false;
      this.diving = false;
      elytraFlyModule = this;
      this.applySettingDependencies();
   }

   @Override
   public int getEventPriority(Class type) {
      if (type == LookVectorEvent.class) {
         return 1000;
      } else {
         return type == PlayerMoveEvent.class ? 1200 : 0;
      }
   }

   private void applySettingDependencies() {
      this.nCPHalfPitchSetting.setParent(this.nCPControlRotationSetting);
      this.fireworkRotationOnlyUpSetting.setParent(this.fireworkRotationSetting);
      this.fireworkOnlyUpSetting.setParent(this.fireworkSetting);
      this.fireworkDelaySetting.setParent(this.fireworkSetting);
      this.liftRateSetting.setVisibility(this::liftRateVisible);
      this.upMultiplierSetting.setVisibility(this::upMultiplierVisible);
      this.horizLossSetting.setVisibility(this::horizLossVisible);
      this.normalStartSpeedSetting.setParent(this.normalBoostSetting);
      this.normalBypassRateSetting.setParent(this.normalBoostSetting);
      this.normalRateTimeSetting.setParent(this.normalBoostSetting);
      this.ascentDelaySetting.setParent(this.resetBoostOnAscentSetting);
      this.startSpeedSetting.setParent(this.slownessBypassSetting);
      this.bypassRateSetting.setParent(this.slownessBypassSetting);
      this.rateTimeSetting.setParent(this.slownessBypassSetting);
      this.maxSpeedSetting.setParent(this.speedLimitSetting);
      this.maxSlowSpeedSetting.setParent(this.speedLimitSetting);
   }

   public static ElytraFlyModule getElytraFlyModule() {
      return elytraFlyModule;
   }

   public void enableAtBlockPos(BlockPos pos) {
      if (pos != null) {
         this.blockPos = pos.toImmutable();
         this.enableSilently();
      }
   }

   public void resetElytraState() {
      this.blockPos = null;
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }
   }

   @Override
   public void onEnable() {
      this.diving = false;
      this.resetBoostState();
      this.fireworkTimer.reset();
      if (!isNotInGame()) {
         this.amount = mc.player.getYaw();
         this.pitch = mc.player.getPitch();
      }

      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }
   }

   @Override
   public void onDisable() {
      this.blockPos = null;
      this.diving = false;
      this.resetBoostState();
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.revertOwned(this);
      }
   }

   @Override
   public String getPingText() {
      return this.blockPos != null ? "AutoPilot" : ((VanillaMode2)this.upModeSetting.getValue()).name();
   }

   @Override
   public String getDisplayInfo() {
      return this.getPingText();
   }

   private boolean shouldResetBoost() {
      return (Boolean)this.resetBoostOnAscentSetting.getValue() && this.flagValue && !this.hasSlowness() && !this.ascentTimer.hasElapsed((Long)this.ascentDelaySetting.getValue());
   }

   @Subscribe
   public void onClientTickEvent(ClientTickEvent event) {
      if (!isNotInGame()) {
         this.updateBoostState(mc.options.jumpKey.isPressed() && !mc.options.sneakKey.isPressed());
         this.updateBlockTarget();
         this.tryStartGlide();
         double value = Math.hypot(mc.player.getVelocity().x, mc.player.getVelocity().z);
         boolean flag = this.shouldResetBoost();
         boolean flag2 = mc.options.jumpKey.isPressed() && !flag;
         boolean flag3 = mc.options.forwardKey.isPressed();
         float value2 = mc.player.getPitch();
         boolean flag4 = this.isGliding() && flag2 && flag3 && value2 < 0.0F && value > 0.05;
         if (flag4) {
            this.diving = true;
         }

         if (this.diving && !flag2) {
            if (this.isBoostKeyPressed()) {
               this.boostActive = false;
            }

            this.diving = false;
         }

         this.applyBoostConditions(flag2 && flag3);
         this.tryUseFirework();
      }
   }

   @Subscribe
   public void onPlayerMoveEvent(PlayerMoveEvent playerMoveEvent) {
      if (!isNotInGame() && this.isWearingElytra() && mc.player.isGliding()) {
         boolean flag = this.shouldResetBoost();
         boolean flag2 = mc.options.jumpKey.isPressed() && !flag;
         boolean flag3 = mc.options.sneakKey.isPressed();
         boolean flag4 = mc.options.forwardKey.isPressed();
         boolean flag5 = this.blockPos != null;
         Vec3d vec = mc.player.getVelocity();
         double value = vec.x;
         double value2 = vec.y;
         double value3 = vec.z;
         double value4 = this.ratio;
         this.ratio = -1.0;
         if (value4 >= 0.0) {
            double[] values = RisingEdgeTrigger.clampLength2D(value, value3, value4);
            value = values[0];
            value3 = values[1];
         }

         double value5 = this.calculateBoostRatio();
         boolean flag6 = this.canSteerWithRotation();
         float value6;
         if (flag6) {
            value6 = this.pitch;
         } else if (flag5) {
            value6 = this.targetPitch;
         } else if (flag2 && flag4) {
            value6 = ((Double)this.nCPHalfPitchSetting.getValue()).floatValue();
         } else {
            value6 = mc.player.getPitch();
         }

         float value7 = flag6
            ? this.amount
            : (
               flag5
                  ? this.targetYaw
                  : (lalahack.LaLaHack.rotationManager != null && lalahack.LaLaHack.rotationManager.hasActiveRotation() ? lalahack.LaLaHack.rotationManager.getRotationSpeed() : mc.player.getYaw())
            );
         Vec3d vec2 = getLookVectorFromAngles(value6, value7);
         double value8 = Math.sqrt(vec2.x * vec2.x + vec2.z * vec2.z);
         double value9 = Math.sqrt(value * value + value3 * value3);
         if (!flag5) {
            if (flag3) {
               value2 = -(Double)this.downSpeedSetting.getValue();
            } else if (!flag2) {
               value2 = -3.0E-11 * (Double)this.fallSpeedSetting.getValue();
            }
         }

         if (flag2 && !flag5) {
            float value10 = value6 * 0.017453292F;
            if (value10 < 0.0F && value8 > 0.0) {
               boolean flag7 = this.upModeSetting.getValue() == VanillaMode2.Custom;
               double value11 = flag7 ? (Double)this.liftRateSetting.getValue() : 0.04;
               double value12 = flag7 ? (Double)this.upMultiplierSetting.getValue() : 3.2;
               double value13 = flag7 ? (Double)this.horizLossSetting.getValue() : 1.0;
               double value14 = value9 * (double)(-MathHelper.sin((double)value10)) * value11;
               value -= vec2.x * value14 / value8 * value13;
               value2 += value14 * value12;
               value3 -= vec2.z * value14 / value8 * value13;
            }
         }

         if (value8 > 0.0) {
            value += (vec2.x / value8 * value9 - value) * 0.1;
            value3 += (vec2.z / value8 * value9 - value3) * 0.1;
         }

         if (!flag2) {
            if (flag5) {
               value = -Math.sin(Math.toRadians((double)this.targetYaw)) * value5;
               value3 = Math.cos(Math.toRadians((double)this.targetYaw)) * value5;
            } else {
               double[] values2 = this.resolveAngleTargets(value5, value7, flag6);
               value = values2[0];
               value3 = values2[1];
            }
         }

         if (!(Boolean)this.noDragSetting.getValue()) {
            value2 *= 0.99;
            value *= 0.98;
            value3 *= 0.99;
         }

         double value15 = Math.sqrt(value * value + value3 * value3);
         if ((Boolean)this.speedLimitSetting.getValue()) {
            double value16 = this.hasSlowness() ? (Double)this.maxSlowSpeedSetting.getValue() : (Double)this.maxSpeedSetting.getValue();
            if (value15 > value16) {
               value *= value16 / value15;
               value3 *= value16 / value15;
            }
         }

         if (value4 >= 0.0) {
            double[] values3 = RisingEdgeTrigger.clampLength2D(value, value3, value4);
            value = values3[0];
            value3 = values3[1];
         }

         Vec3d vec3 = new Vec3d(value, value2, value3);
         mc.player.setVelocity(vec3);
         playerMoveEvent.setVec(vec3);
      }
   }

   private void tryStartGlide() {
      if (this.isWearingElytra()) {
         if (!mc.player.isGliding()
            && !mc.player.isOnGround()
            && mc.player.getVelocity().y < -0.1
            && mc.player.fallDistance > 0.20000000298023224
            && this.blockPos == null
            && !mc.options.sneakKey.isPressed()) {
            this.sendStartFallFlying(true);
         }

         if (this.blockPos == null && (Boolean)this.fireworkRotationSetting.getValue()) {
            if (this.shouldControlRotation()) {
               this.updateSteeringInput();
               if (lalahack.LaLaHack.rotationManager != null) {
                  lalahack.LaLaHack.rotationManager
                     .rotate(
                        new AimRotation(this.amount, this.pitch),
                        100,
                        ElytraFlyModule::noOpNcpCallback,
                        RotateMode.ONTICK,
                        this,
                        this::shouldNcpControl
                     );
               }
            } else if (lalahack.LaLaHack.rotationManager != null) {
               lalahack.LaLaHack.rotationManager.cancel(this);
            }
         } else {
            if ((Boolean)this.nCPControlRotationSetting.getValue() && mc.player.isGliding() && this.blockPos == null) {
               if (mc.options.jumpKey.isPressed() && mc.options.forwardKey.isPressed() && !this.shouldResetBoost()) {
                  this.requestRotation(mc.player.getYaw(), ((Double)this.nCPHalfPitchSetting.getValue()).floatValue(), 100);
               } else if (lalahack.LaLaHack.rotationManager != null) {
                  lalahack.LaLaHack.rotationManager.cancel(this);
               }
            } else if (this.blockPos == null && lalahack.LaLaHack.rotationManager != null) {
               lalahack.LaLaHack.rotationManager.cancel(this);
            }
         }
      }
   }

   private void updateBlockTarget() {
      if (this.blockPos != null) {
         Vec3d vec = Vec3d.ofCenter(this.blockPos);
         Vec3d vec2 = mc.player.getEntityPos();
         if (vec2.distanceTo(vec) < 2.0) {
            this.blockPos = null;
            mc.player.sendMessage(Text.literal("[AutoPilot] Destination reached."), false);
            if (lalahack.LaLaHack.rotationManager != null) {
               lalahack.LaLaHack.rotationManager.cancel(this);
            }
         } else {
            double value = vec.x - vec2.x;
            double value2 = vec.y - vec2.y;
            double value3 = vec.z - vec2.z;
            double value4 = Math.sqrt(value * value + value3 * value3);
            this.targetYaw = (float)Math.toDegrees(Math.atan2(value3, value)) - 90.0F;
            this.targetPitch = (float)(-Math.toDegrees(Math.atan2(value2, value4)));
            if (this.isWearingElytra()) {
               if (!mc.player.isGliding()) {
                  if (mc.player.isOnGround()) {
                     mc.player.jump();
                  } else {
                     this.sendStartFallFlying(true);
                  }
               }

               if (mc.player.isGliding()) {
                  this.requestRotation(this.targetYaw, this.targetPitch, 100);
               }
            }
         }
      }
   }

   private void sendStartFallFlying(boolean flag) {
      mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode.START_FALL_FLYING));
      if (flag) {
         mc.player.startGliding();
      }
   }

   private boolean shouldControlRotation() {
      if (!isNotInGame() && this.blockPos == null && this.isWearingElytra()) {
         FollowerModule followerModule = lalahack.LaLaHack.moduleManager == null ? null : (FollowerModule)lalahack.LaLaHack.moduleManager.getModule(FollowerModule.class);
         boolean flag = mc.options.jumpKey.isPressed() && !this.shouldResetBoost();
         return ElytraSteeringMath.isSteeringRequired(
            (Boolean)this.fireworkRotationSetting.getValue(),
            this.isGliding(),
            (Boolean)this.fireworkRotationOnlyUpSetting.getValue(),
            followerModule != null && followerModule.isEnabled(),
            flag,
            mc.options.sneakKey.isPressed()
         );
      } else {
         return false;
      }
   }

   private boolean canSteerWithRotation() {
      return this.shouldControlRotation() && (lalahack.LaLaHack.rotationManager == null || !lalahack.LaLaHack.rotationManager.hasHigherPriorityRequest(100));
   }

   private void updateSteeringInput() {
      InputRotation inputRotation = ElytraSteeringMath.computeInputRotation(
         mc.player.getYaw(),
         this.amount,
         this.pitch,
         mc.options.forwardKey.isPressed(),
         mc.options.backKey.isPressed(),
         mc.options.leftKey.isPressed(),
         mc.options.rightKey.isPressed(),
         mc.options.jumpKey.isPressed() && !this.shouldResetBoost(),
         mc.options.sneakKey.isPressed()
      );
      this.amount = inputRotation.getAmount();
      this.pitch = inputRotation.getAmount2();
   }

   @Subscribe
   public void onLookVectorEvent(LookVectorEvent lookVectorEvent) {
      if (!isNotInGame() && lookVectorEvent.livingEntity == mc.player && this.canSteerWithRotation()) {
         this.updateSteeringInput();
         lookVectorEvent.amount = this.amount;
         lookVectorEvent.pitch = this.pitch;
         lookVectorEvent.cancel();
      }
   }

   private double[] resolveAngleTargets(double value, float value2, boolean flag) {
      return flag ? ElytraSteeringMath.calcVelocityVector(value, value2, this.hasMovementInput()) : this.calculateSteeringAngles(value, value2);
   }

   private void tryUseFirework() {
      if ((Boolean)this.fireworkSetting.getValue()
         && !isNotInGame()
         && this.isGliding()
         && this.isWearingElytra()
         && mc.currentScreen == null
         && !mc.player.isUsingItem()) {
         if (!(Boolean)this.fireworkOnlyUpSetting.getValue()
            || mc.options.jumpKey.isPressed() && !this.shouldResetBoost() && !mc.options.sneakKey.isPressed()) {
            if (this.fireworkTimer.hasElapsed(((Double)this.fireworkDelaySetting.getValue()).longValue())) {
               for (Entity entity : mc.world.getEntities()) {
                  if (entity instanceof FireworkRocketEntity fireworkRocketEntity
                     && !fireworkRocketEntity.isRemoved()
                     && ((AccessorFireworkRocketEntity)fireworkRocketEntity).lalahack$getAttachedEntity() == mc.player) {
                     return;
                  }
               }

               if (this.trySwitchToFirework()) {
                  this.fireworkTimer.reset();
               }
            }
         }
      }
   }

   private boolean trySwitchToFirework() {
      if (mc.player.getMainHandStack().isOf(Items.FIREWORK_ROCKET)) {
         this.sendRotationPacket();
         return true;
      } else if (lalahack.LaLaHack.itemSwitchManager == null) {
         return false;
      } else {
         SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(ElytraFlyModule::isFireworkRocketItem, SwitchMode.INVENTORY, this);
         if (!switchResult.isSuccess()) {
            return false;
         } else {
            boolean flag;
            try {
               this.sendRotationPacket();
               flag = true;
            } finally {
               lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
            }

            return flag;
         }
      }
   }

   private void sendRotationPacket() {
      boolean flag = this.canSteerWithRotation();
      if (flag) {
         this.updateSteeringInput();
      }

      float value = flag ? this.amount : this.resolveYawTarget();
      float value2 = flag ? this.pitch : this.resolvePitchTarget();
      PendingUpdateManager pendingUpdateManager = ((AccessorClientLevel)mc.world).lalahack$getBlockStatePredictionHandler();
      PendingUpdateManager pendingUpdateManager2 = pendingUpdateManager.incrementSequence();

      try {
         mc.player.networkHandler.sendPacket(new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, pendingUpdateManager.getSequence(), value, value2));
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
   }

   private void resetBoostState() {
      this.boostSpeed = (Double)this.speedSetting.getValue();
      this.boostActive = false;
      this.stopwatch.reset();
      this.risingEdgeTrigger.setFlagValue();
      this.ratio = -1.0;
      this.flagValue = false;
      this.ascentTimer.reset();
   }

   private void updateBoostState(boolean flag) {
      if (this.hasSlowness()) {
         this.ratio = -1.0;
         this.flagValue = false;
      } else {
         boolean flag2 = (Boolean)this.resetBoostOnAscentSetting.getValue() && this.blockPos == null && this.isWearingElytra() && this.isGliding() && flag;
         if (!flag2) {
            this.ratio = -1.0;
            this.flagValue = false;
         } else {
            if (!this.flagValue) {
               this.flagValue = true;
               this.ascentTimer.reset();
               AutoSpearModule autoSpearModule = AutoSpearModule.getAutoSpearModule();
               boolean flag3 = autoSpearModule != null && autoSpearModule.shouldBoostAim();
               if (flag3) {
                  this.boostSpeed = Math.min((Double)this.startSpeedSetting.getValue(), (Double)this.speedSetting.getValue());
               } else if ((Boolean)this.normalBoostSetting.getValue()) {
                  this.boostSpeed = (Double)this.normalStartSpeedSetting.getValue();
               } else {
                  this.boostSpeed = (Double)this.speedSetting.getValue();
               }

               this.ratio = this.boostSpeed;
               this.stopwatch.reset();
            }
         }
      }
   }

   private boolean hasSlowness() {
      return mc.player != null && mc.player.getStatusEffect(StatusEffects.SLOWNESS) != null;
   }

   private void requestRotation(float value, float value2, int index) {
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager
            .rotate(new AimRotation(value, value2), index, ElytraFlyModule::noOpRotationCallback, RotateMode.ONTICK, this, this::canRotate);
      }
   }

   private boolean isWearingElytra() {
      return mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA);
   }

   public boolean isGliding() {
      return isNotInGame() ? false : mc.player.isGliding();
   }

   private boolean hasMovementInput() {
      Vec2f vec2f = mc.player.input.getMovementInput();
      return Math.abs(vec2f.x) > 1.0E-5F || Math.abs(vec2f.y) > 1.0E-5F;
   }

   private boolean isBoostKeyPressed() {
      Keybind keybind = (Keybind)this.boostBindSetting.getValue();
      return keybind != null && !keybind.isUnbound() && keybind.isPressed();
   }

   private void applyBoostConditions(boolean flag) {
      AutoSpearModule autoSpearModule = AutoSpearModule.getAutoSpearModule();
      boolean flag2 = autoSpearModule != null && autoSpearModule.shouldBoostAim();
      boolean flag3 = this.hasSlowness();
      boolean flag4 = this.isBoostKeyPressed();
      boolean flag5 = flag3 && (Boolean)this.slownessBypassSetting.getValue();
      boolean flag6 = !flag3 && (Boolean)this.normalBoostSetting.getValue();
      if (flag2 || flag4 && (flag5 || flag6)) {
         double value = !flag5 && !flag2 ? (Double)this.normalStartSpeedSetting.getValue() : (Double)this.startSpeedSetting.getValue();
         double value2 = !flag5 && !flag2 ? (Double)this.normalBypassRateSetting.getValue() : (Double)this.bypassRateSetting.getValue();
         long time = !flag5 && !flag2 ? ((Double)this.normalRateTimeSetting.getValue()).longValue() : ((Double)this.rateTimeSetting.getValue()).longValue();
         if (!this.boostActive) {
            this.boostActive = true;
            if (!flag5 && !flag2) {
               this.boostSpeed = value;
            } else {
               this.boostSpeed = Math.min(value, (Double)this.speedSetting.getValue());
            }

            this.stopwatch.reset();
         } else if (flag) {
            this.stopwatch.reset();
         } else {
            double value3;
            if (!flag2 && !flag5) {
               if (flag6) {
                  value3 = this.speedLimitSetting.getValue() ? (Double)this.maxSpeedSetting.getValue() : 10.0;
               } else {
                  value3 = (Double)this.speedSetting.getValue();
               }
            } else {
               value3 = this.speedLimitSetting.getValue() ? (Double)this.maxSlowSpeedSetting.getValue() : 10.0;
            }

            if (this.boostSpeed >= value3) {
               this.boostSpeed = value3;
               this.stopwatch.reset();
            } else {
               long time2 = Math.max(1L, time);
               long time3 = this.stopwatch.toMillis();
               if (time3 >= time2) {
                  long time4 = time3 / time2;
                  this.boostSpeed = Math.min(value3, this.boostSpeed + value2 * (double)time4);
                  this.stopwatch.setElapsedMillis(time3 % time2);
               }
            }
         }
      } else {
         this.boostActive = false;
         this.stopwatch.reset();
      }
   }

   private double calculateBoostRatio() {
      AutoSpearModule autoSpearModule = AutoSpearModule.getAutoSpearModule();
      boolean flag = autoSpearModule != null && autoSpearModule.shouldBoostAim();
      boolean flag2 = this.hasSlowness();
      boolean flag3 = this.isBoostKeyPressed();
      boolean flag4 = flag2 && (Boolean)this.slownessBypassSetting.getValue();
      boolean flag5 = !flag2 && (Boolean)this.normalBoostSetting.getValue();
      if (!flag && (!flag3 || !flag4 && !flag5)) {
         return flag4 ? Math.min((Double)this.startSpeedSetting.getValue(), (Double)this.speedSetting.getValue()) : (Double)this.speedSetting.getValue();
      } else {
         return this.boostSpeed;
      }
   }

   private static Vec3d getLookVectorFromAngles(float value, float value2) {
      float value3 = value * 0.017453292F;
      float value4 = -value2 * 0.017453292F;
      float value5 = MathHelper.cos((double)value4);
      float value6 = MathHelper.sin((double)value4);
      float value7 = MathHelper.cos((double)value3);
      float value8 = MathHelper.sin((double)value3);
      return new Vec3d((double)(value6 * value7), (double)(-value8), (double)(value5 * value7));
   }

   private double[] calculateSteeringAngles(double value, float value2) {
      Vec2f vec2f = mc.player.input.getMovementInput();
      float value3 = vec2f.y;
      float value4 = vec2f.x;
      if (value3 != 0.0F) {
         if (value4 > 0.0F) {
            value2 += value3 > 0.0F ? -45.0F : 45.0F;
         } else if (value4 < 0.0F) {
            value2 += value3 > 0.0F ? 45.0F : -45.0F;
         }

         value4 = 0.0F;
         value3 = value3 > 0.0F ? 1.0F : -1.0F;
      }

      double value5 = Math.sin(Math.toRadians((double)(value2 + 90.0F)));
      double value6 = Math.cos(Math.toRadians((double)(value2 + 90.0F)));
      return new double[]{(double)value3 * value * value6 + (double)value4 * value * value5, (double)value3 * value * value5 - (double)value4 * value * value6};
   }

   private float resolveYawTarget() {
      return lalahack.LaLaHack.rotationManager == null ? mc.player.getYaw() : lalahack.LaLaHack.rotationManager.getRotationSpeed();
   }

   private float resolvePitchTarget() {
      return lalahack.LaLaHack.rotationManager == null ? mc.player.getPitch() : lalahack.LaLaHack.rotationManager.getRotationStep();
   }

   private boolean canRotate() {
      return this.isEnabled() && !isNotInGame();
   }

   private static void noOpRotationCallback() {
   }

   private static boolean isFireworkRocketItem(ItemStack stack) {
      return stack.isOf(Items.FIREWORK_ROCKET);
   }

   private boolean shouldNcpControl() {
      return this.isEnabled() && !isNotInGame() && this.shouldControlRotation();
   }

   private static void noOpNcpCallback() {
   }

   private boolean horizLossVisible(Double value) {
      return this.upModeSetting.getValue() == VanillaMode2.Custom;
   }

   private boolean upMultiplierVisible(Double value) {
      return this.upModeSetting.getValue() == VanillaMode2.Custom;
   }

   private boolean liftRateVisible(Double value) {
      return this.upModeSetting.getValue() == VanillaMode2.Custom;
   }
}
