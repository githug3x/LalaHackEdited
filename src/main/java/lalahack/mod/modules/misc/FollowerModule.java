package lalahack.mod.modules.misc;

import bichi.event.system.Subscribe;
import java.util.Comparator;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.world.PlayerMoveEvent;
import lalahack.mod.modules.movement.AccelerationModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.rotation.rotation_mode.AimSmoothing;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;
public class FollowerModule extends Module {
   public final Setting<Double> targetRangeSetting = this.addNumber("TargetRange", 6.0, 1.0, 15.0, 0.5);
   public final Setting<AimSmoothing> modeSetting = this.addEnum("Mode", AimSmoothing.SMOOTH);
   public final Setting<Boolean> useAccBoostSetting = this.addBoolean("UseAccBoost", true);
   public final Setting<Boolean> stepSetting = this.addBoolean("Step", true);
   public final Setting<Float> stepHeightSetting = this.addNumber("StepHeight", 2.0F, 0.6F, 3.0F);
   public final Setting<Boolean> jumpSyncSetting = this.addBoolean("JumpSync", true);
   public final Setting<Boolean> pauseElytraSetting = this.addBoolean("PauseElytra", true);
   public final Setting<Boolean> followFriendsSetting = this.addBoolean("FollowFriends", false);
   private PlayerEntity followTarget;
   private float amount = 0.6F;
   private boolean flagValue = false;

   public FollowerModule() {
      super("Follower", "Tightly follows and overlaps with target when idle.", Category.MISC);
      this.stepHeightSetting.setVisibility(this::stepHeightVisibility);
      this.useAccBoostSetting.setVisibility(this::accBoostVisibility);
   }

   @Override
   public int getEventPriority(Class type) {
      return type == PlayerMoveEvent.class ? 1000 : 0;
   }

   @Override
   public void onEnable() {
      this.followTarget = null;
      if (isNotInGame()) {
         this.amount = 0.6F;
      } else {
         this.amount = mc.player.getStepHeight();
         this.flagValue = false;
      }
   }

   @Override
   public void onDisable() {
      this.followTarget = null;
      this.restoreStepHeight();
   }

   @Subscribe
   public void onClientTickEvent(ClientTickEvent event) {
      if (isNotInGame() || mc.player.isSpectator()) {
         this.followTarget = null;
         this.restoreStepHeight();
      } else if ((Boolean)this.pauseElytraSetting.getValue() && mc.player.isGliding()) {
         this.followTarget = null;
         this.restoreStepHeight();
      } else {
         this.followTarget = this.findFollowTarget();
         if (this.followTarget != null && !this.hasMovementInput()) {
            double value = this.followTarget.getY() - mc.player.getY();
            if ((Boolean)this.stepSetting.getValue()) {
               if (value > 0.1 && mc.player.isOnGround()) {
                  mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT).setBaseValue((double)((Float)this.stepHeightSetting.getValue()).floatValue());
                  this.flagValue = true;
               } else if (this.flagValue) {
                  this.restoreStepHeight();
               }
            }

            if ((Boolean)this.jumpSyncSetting.getValue() && mc.player.isOnGround()) {
               boolean flag = !this.followTarget.isOnGround() && value > 0.15;
               boolean flag2 = value > 0.5;
               if (flag || flag2) {
                  mc.player.jump();
               }
            }
         } else {
            this.restoreStepHeight();
         }
      }
   }

   @Subscribe
   public void onPlayerMoveEvent(PlayerMoveEvent playerMoveEvent) {
      if (!isNotInGame() && this.followTarget != null && !playerMoveEvent.isFlagValue()) {
         if (!this.hasMovementInput()) {
            double value = this.followTarget.getX() - mc.player.getX();
            double value2 = this.followTarget.getZ() - mc.player.getZ();
            double value3 = Math.hypot(value, value2);
            if (value3 <= 1.0E-4) {
               playerMoveEvent.setX(0.0);
               playerMoveEvent.setZ(0.0);
               mc.player.setVelocity(0.0, mc.player.getVelocity().y, 0.0);
            } else {
               double value4 = value;
               double value5 = value2;
               if (this.modeSetting.getValue() == AimSmoothing.SMOOTH) {
                  double value6 = this.getSpeedBoost();
                  if (value3 > value6) {
                     value4 = value / value3 * value6;
                     value5 = value2 / value3 * value6;
                  }
               }

               playerMoveEvent.setX(value4);
               playerMoveEvent.setZ(value5);
               Vec3d vec = mc.player.getVelocity();
               mc.player.setVelocity(value4, vec.y, value5);
            }
         }
      }
   }

   private double getSpeedBoost() {
      AccelerationModule accelerationModule = AccelerationModule.getAccelerationModule();
      if (accelerationModule != null && accelerationModule.isEnabled() && (Boolean)this.useAccBoostSetting.getValue()) {
         return accelerationModule.getCurrentSpeed();
      } else {
         double value = 0.287;
         if (mc.player != null) {
            StatusEffectInstance statusEffectInstance = mc.player.getStatusEffect(StatusEffects.SPEED);
            if (statusEffectInstance != null) {
               value *= 1.0 + 0.2 * ((double)statusEffectInstance.getAmplifier() + 1.0);
            }

            StatusEffectInstance statusEffectInstance2 = mc.player.getStatusEffect(StatusEffects.SLOWNESS);
            if (statusEffectInstance2 != null) {
               value /= 1.0 + 0.2 * ((double)statusEffectInstance2.getAmplifier() + 1.0);
            }
         }

         return value;
      }
   }

   private void restoreStepHeight() {
      if (this.flagValue && mc.player != null) {
         EntityAttributeInstance entityAttributeInstance = mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
         if (entityAttributeInstance != null) {
            entityAttributeInstance.setBaseValue((double)this.amount);
         }

         this.flagValue = false;
      }
   }

   private boolean hasMovementInput() {
      if (mc.player != null && mc.player.input != null) {
         PlayerInput playerInput = mc.player.input.playerInput;
         return playerInput.forward() || playerInput.backward() || playerInput.left() || playerInput.right();
      } else {
         return false;
      }
   }

   private PlayerEntity findFollowTarget() {
      if (mc.world == null) {
         return null;
      } else {
         double value = (Double)this.targetRangeSetting.getValue() * (Double)this.targetRangeSetting.getValue();
         return mc.world
            .getPlayers()
            .stream()
            .filter(FollowerModule::isValidTarget)
            .filter(this::isAllowedCandidate)
            .filter(player -> FollowerModule.isWithinRange(value, player))
            .min(Comparator.comparingDouble(FollowerModule::distanceToCandidate))
            .orElse(null);
      }
   }

   private static double distanceToCandidate(AbstractClientPlayerEntity abstractClientPlayerEntity) {
      return mc.player.squaredDistanceTo(abstractClientPlayerEntity);
   }

   private static boolean isWithinRange(double value, AbstractClientPlayerEntity abstractClientPlayerEntity) {
      return mc.player.squaredDistanceTo(abstractClientPlayerEntity) <= value;
   }

   private boolean isAllowedCandidate(AbstractClientPlayerEntity abstractClientPlayerEntity) {
      return (Boolean)this.followFriendsSetting.getValue() || lalahack.LaLaHack.friendManager == null || !lalahack.LaLaHack.friendManager.isFriend(abstractClientPlayerEntity);
   }

   private static boolean isValidTarget(AbstractClientPlayerEntity abstractClientPlayerEntity) {
      return abstractClientPlayerEntity != mc.player && abstractClientPlayerEntity.isAlive() && !abstractClientPlayerEntity.isSpectator();
   }

   private boolean accBoostVisibility(Boolean value) {
      return this.modeSetting.getValue() == AimSmoothing.SMOOTH;
   }

   private boolean stepHeightVisibility(Float value) {
      return (Boolean)this.stepSetting.getValue();
   }
}
