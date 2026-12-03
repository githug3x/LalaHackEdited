package lalahack.mod.modules.movement;

import bichi.event.system.Subscribe;
import java.text.DecimalFormat;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;
import net.minecraft.util.Formatting;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.client.network.ClientPlayerEntity;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.world.PacketInboundEvent;
import lalahack.api.events.world.PlayerMoveEvent;
import lalahack.api.network.HashedMessageKey;
import lalahack.mod.modules.player.NoEffectModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.common.visual_state.LhAnimationState;
import lalahack.util.domain.ui.ChatUtil;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public class AccelerationModule extends Module {
   private static final DecimalFormat constantValue = new DecimalFormat("0.00");
   private static AccelerationModule accelerationModule;
   public final Setting<Boolean> stopSetting = this.addBoolean("Stop", true);
   public final Setting<Boolean> moveSetting = this.addBoolean("Move", true);
   public final Setting<Boolean> airSetting = this.addBoolean("Air", true);
   public final Setting<Boolean> damageBoostSetting = this.addBoolean("DamageBoost", true);
   public final Setting<Double> boostSpeedSetting = this.addNumber("BoostSpeed", 0.53, 0.0, 2.0, 0.01);
   public final Setting<Double> boostFactorSetting = this.addNumber("BoostFactor", 0.04, 0.01, 1.0, 0.01);
   public final Setting<Long> boostDelaySetting = this.addNumber("BoostDelay", 200L, 0L, 2000L, 25L);
   public final Setting<Boolean> distanceFixSetting = this.addBoolean("DistanceFix", true);
   public final Setting<Boolean> paperKBFixSetting = this.addBoolean("PaperKBFix", true);
   public final Setting<Boolean> lagCoolDownSetting = this.addBoolean("LagCoolDown", true);
   public final Setting<Double> coolDownTimeSetting = this.addNumber("CoolDownTime", 3000.0, 0.0, 5000.0, 50.0);
   public final Setting<Integer> lagbackCountSetting = this.addNumber("LagbackCount", 3, 1, 10);
   public final Setting<Long> lagbackWindowSetting = this.addNumber("LagbackWindow", 1000L, 200L, 5000L, 100L);
   public final Setting<Boolean> debugSetting = this.addBoolean("Debug", true);
   private LhAnimationState lhAnimationState = LhAnimationState.IDLE;
   private double ratio;
   private volatile ExplosionS2CPacket explosionS2CPacket;
   private final StopwatchTimer stopwatch = new StopwatchTimer();
   private final StopwatchTimer boostStopwatch = new StopwatchTimer();
   private final StopwatchTimer cooldownStopwatch = new StopwatchTimer();
   private final Deque<Long> deque = new ArrayDeque<>();

   public AccelerationModule() {
      super("Acceleration", "Makes you strafe", Category.MOVEMENT);
      accelerationModule = this;
      this.boostSpeedSetting.setParent(this.damageBoostSetting);
      this.boostFactorSetting.setParent(this.damageBoostSetting);
      this.boostDelaySetting.setParent(this.damageBoostSetting);
      this.distanceFixSetting.setParent(this.damageBoostSetting);
      this.paperKBFixSetting.setParent(this.damageBoostSetting);
      this.lagCoolDownSetting.setParent(this.damageBoostSetting);
      this.coolDownTimeSetting.setParent(this.lagCoolDownSetting);
      this.lagbackCountSetting.setParent(this.lagCoolDownSetting);
      this.lagbackWindowSetting.setParent(this.lagCoolDownSetting);
      this.boostSpeedSetting.setVisibility(this::boostSpeedVisibility);
      this.boostFactorSetting.setVisibility(this::boostFactorVisibility);
      this.boostDelaySetting.setVisibility(this::boostDelayVisibility);
      this.distanceFixSetting.setVisibility(this::distanceFixVisibility);
      this.paperKBFixSetting.setVisibility(this::paperKbFixVisibility);
      this.lagCoolDownSetting.setVisibility(this::lagCoolDownVisibility);
      this.coolDownTimeSetting.setVisibility(this::coolDownTimeVisibility);
      this.lagbackCountSetting.setVisibility(this::lagbackCountVisibility);
      this.lagbackWindowSetting.setVisibility(this::lagbackWindowVisibility);
      this.stopwatch.reset();
      this.boostStopwatch.setElapsedMillis(System.currentTimeMillis() - 100000L);
      this.cooldownStopwatch.setElapsedMillis(System.currentTimeMillis() - 100000L);
   }

   public static AccelerationModule getAccelerationModule() {
      return accelerationModule;
   }

   @Override
   public int getEventPriority(Class type) {
      if (type == PacketInboundEvent.class) {
         return 100;
      } else {
         return type == PlayerMoveEvent.class ? 1000 : 0;
      }
   }

   @Override
   public void onEnable() {
      this.resetState();
      this.stopwatch.reset();
      this.deque.clear();
      this.boostStopwatch.setElapsedMillis(System.currentTimeMillis() - 100000L);
      this.cooldownStopwatch.setElapsedMillis(System.currentTimeMillis() - 100000L);
   }

   @Override
   public void onDisable() {
      this.resetState();
      this.explosionS2CPacket = null;
      this.deque.clear();
   }

   @Subscribe
   public void onClientTickAccel(ClientTickEvent param1) {
      if (isNotInGame() || !this.damageBoostSetting.getValue() || this.isBoostOnCooldown()) {
         this.resetState();
         return;
      }
      if (this.lhAnimationState == LhAnimationState.IDLE) return;
      double baseSpeed = this.getBaseSpeed(mc.player);
      switch (this.lhAnimationState.ordinal()) {
         case 1 -> {
            this.ratio += this.boostFactorSetting.getValue();
            if (this.ratio >= this.boostSpeedSetting.getValue()) {
               this.ratio = this.boostSpeedSetting.getValue();
               this.lhAnimationState = LhAnimationState.DECAYING;
            }
         }
         case 2 -> {
            this.ratio -= this.boostFactorSetting.getValue();
            if (this.ratio <= baseSpeed + 1.0E-6) this.resetState();
         }
         default -> {}
      }
   }

   @Subscribe
   public void onPacketReceive(PacketInboundEvent event) {
      this.stopwatch.reset();
      if (!(event.getPacket() instanceof PlayerPositionLookS2CPacket)) {
         if (event.getPacket() instanceof ExplosionS2CPacket now) {
            this.applyExplosionBoost(now, "PacketReceive");
         }
      } else {
         long now2 = System.currentTimeMillis();
         long time = (Long)this.lagbackWindowSetting.getValue();

         while (!this.deque.isEmpty() && now2 - this.deque.peekFirst() > time) {
            this.deque.pollFirst();
         }

         this.deque.addLast(now2);
         int size = this.deque.size();
         if ((Boolean)this.debugSetting.getValue()) {
            this.removeMessage("Lagback packet received. Window count: " + size + "/" + this.lagbackCountSetting.getValue());
         }

         if (size >= (Integer)this.lagbackCountSetting.getValue()) {
            this.boostStopwatch.reset();
            this.deque.clear();
            if ((Boolean)this.damageBoostSetting.getValue() && (Boolean)this.lagCoolDownSetting.getValue()) {
               this.resetState();
               if ((Boolean)this.debugSetting.getValue()) {
                  this.removeMessage(Formatting.RED + "Lagback threshold exceeded! Cooldown triggered for " + this.coolDownTimeSetting.getValue() + "ms");
               }
            }
         }
      }
   }

   public static void onExplosionPacket(ExplosionS2CPacket explosionS2CPacket2) {
      AccelerationModule accelerationModule2 = accelerationModule;
      if (accelerationModule2 != null && accelerationModule2.isEnabled() && !isNotInGame()) {
         accelerationModule2.applyExplosionBoost(explosionS2CPacket2, "DistanceFix");
      }
   }

   public void applyExplosionBoost(ExplosionS2CPacket explosionS2CPacket2, String text) {
      if ((Boolean)this.damageBoostSetting.getValue() && !isNotInGame()) {
         boolean flag = this.isBoostOnCooldown();
         double value = mc.player.getEntityPos().squaredDistanceTo(explosionS2CPacket2.center());
         double value2 = Math.sqrt(value);
         long time = (Long)this.boostDelaySetting.getValue();
         boolean flag2 = time > 0L && !this.cooldownStopwatch.hasElapsed(time);
         if ((Boolean)this.distanceFixSetting.getValue() && value > 144.0) {
            if ((Boolean)this.debugSetting.getValue()) {
               this.removeMessage("[" + text + "] Dist: " + constantValue.format(value2) + "m => BLOCKED (DistanceFix: > 12m)");
            }
         } else {
            Optional<Vec3d> optional = explosionS2CPacket2.playerKnockback();
            boolean flag3 = optional.isPresent();
            Vec3d vec = optional.orElse(Vec3d.ZERO);
            double value3 = vec.lengthSquared();
            boolean flag4 = (Boolean)this.paperKBFixSetting.getValue() && value2 <= 6.0;
            boolean flag5 = flag3 && value3 > 1.0E-6 || flag4;
            if ((Boolean)this.debugSetting.getValue()) {
               String text2 = flag3 ? "present (len=" + constantValue.format(Math.sqrt(value3)) + ")" : "EMPTY";
               String text3 = "OK";
               if (flag) {
                  text3 = "BLOCKED (LagCooldown active)";
               } else if (flag2) {
                  text3 = "BLOCKED (Delay: " + (time - this.cooldownStopwatch.toMillis()) + "ms left)";
               } else if (!flag5) {
                  text3 = "BLOCKED (No Knockback)";
               } else if (flag4 && value3 <= 1.0E-6) {
                  text3 = "OK (PaperKBFix Bypass)";
               }

               String text4 = constantValue.format(value2);
               this.removeMessage("[" + text + "] Dist: " + text4 + "m | KB: " + text2 + " => " + text3);
            }

            if (!flag && !flag2 && flag5) {
               this.cooldownStopwatch.reset();
               this.queueExplosionBoost(explosionS2CPacket2);
            }
         }
      }
   }

   private void removeMessage(String text) {
      ChatUtil.removeMessage(Text.literal("[Acc-Debug] " + text).formatted(Formatting.GRAY), HashedMessageKey.ofInt(707809));
   }

   public double getCurrentSpeed() {
      if (!this.isEnabled()) {
         return this.getBaseSpeed(mc.player);
      } else {
         return this.isBoostActive() ? this.ratio : this.getBaseSpeed(mc.player);
      }
   }

   @Subscribe
   public void onPlayerMove(PlayerMoveEvent playerMoveEvent) {
      if (!isNotInGame()) {
         ClientPlayerEntity clientPlayerEntity = mc.player;
         if (!clientPlayerEntity.isSneaking() && !clientPlayerEntity.getAbilities().flying && !playerMoveEvent.isFlagValue()) {
            if ((Boolean)this.airSetting.getValue() || clientPlayerEntity.isOnGround()) {
               Vec2f vec2f = clientPlayerEntity.input.getMovementInput();
               boolean flag = Math.abs(vec2f.x) > 1.0E-5F || Math.abs(vec2f.y) > 1.0E-5F;
               boolean flag2 = this.isBoostActive() && !this.isBoostOnCooldown();
               if (((Boolean)this.moveSetting.getValue() || flag2) && flag && !this.isInRestrictedState(clientPlayerEntity)) {
                  float value = vec2f.x * vec2f.x + vec2f.y * vec2f.y;
                  float value2 = value > 1.0F ? (float)(1.0 / Math.sqrt((double)value)) : 1.0F;
                  float value3 = vec2f.x * value2;
                  float value4 = vec2f.y * value2;
                  double value5 = flag2 ? this.ratio : this.getBaseSpeed(clientPlayerEntity);
                  double value6 = Math.toRadians((double)clientPlayerEntity.getYaw());
                  double value7 = (double)value4 * -Math.sin(value6) + (double)value3 * Math.cos(value6);
                  double value8 = (double)value4 * Math.cos(value6) + (double)value3 * Math.sin(value6);
                  Vec3d vec = new Vec3d(value7 * value5, clientPlayerEntity.getVelocity().y, value8 * value5);
                  clientPlayerEntity.setVelocity(vec);
                  playerMoveEvent.setVec(vec);
               }

               if (!this.hasMovementInput(clientPlayerEntity) && (Boolean)this.stopSetting.getValue()) {
                  clientPlayerEntity.setVelocity(0.0, clientPlayerEntity.getVelocity().y, 0.0);
               }
            }
         }
      }
   }

   private boolean isBoostOnCooldown() {
      if ((Boolean)this.damageBoostSetting.getValue() && (Boolean)this.lagCoolDownSetting.getValue()) {
         long time = ((Double)this.coolDownTimeSetting.getValue()).longValue();
         boolean flag = !this.boostStopwatch.hasElapsed(time);
         boolean flag2 = this.stopwatch.hasElapsed(1000L);
         return flag || flag2;
      } else {
         return false;
      }
   }

   private void queueExplosionBoost(ExplosionS2CPacket explosionS2CPacket2) {
      if (this.explosionS2CPacket != explosionS2CPacket2) {
         this.explosionS2CPacket = explosionS2CPacket2;
         mc.execute(this::applySpeedBoost);
      }
   }

   private void applySpeedBoost() {
      if (this.isEnabled() && (Boolean)this.damageBoostSetting.getValue() && !isNotInGame() && !this.isBoostOnCooldown()) {
         double value = this.getBaseSpeed(mc.player);
         if (!((Double)this.boostSpeedSetting.getValue() <= value + 1.0E-6)) {
            this.ratio = value;
            this.lhAnimationState = LhAnimationState.RAMPING;
         }
      }
   }

   private boolean isBoostActive() {
      return this.lhAnimationState != LhAnimationState.IDLE;
   }

   private void resetState() {
      this.lhAnimationState = LhAnimationState.IDLE;
      this.ratio = 0.0;
   }

   private boolean hasMovementInput(ClientPlayerEntity clientPlayerEntity) {
      return clientPlayerEntity.input.playerInput.forward()
         || clientPlayerEntity.input.playerInput.backward()
         || clientPlayerEntity.input.playerInput.left()
         || clientPlayerEntity.input.playerInput.right();
   }

   private boolean isInRestrictedState(ClientPlayerEntity clientPlayerEntity) {
      return clientPlayerEntity.fallDistance > 5.0 || clientPlayerEntity.isSubmergedInWater() || clientPlayerEntity.isInLava() || clientPlayerEntity.isClimbing() || clientPlayerEntity.isGliding() || clientPlayerEntity.inPowderSnow;
   }

   private double getBaseSpeed(ClientPlayerEntity clientPlayerEntity) {
      if (clientPlayerEntity == null) {
         return 0.287;
      } else {
         double value = 0.287;
         StatusEffectInstance statusEffectInstance = clientPlayerEntity.getStatusEffect(StatusEffects.SPEED);
         if (statusEffectInstance != null) {
            value *= 1.0 + 0.2 * ((double)statusEffectInstance.getAmplifier() + 1.0);
         }

         StatusEffectInstance statusEffectInstance2 = clientPlayerEntity.getStatusEffect(StatusEffects.SLOWNESS);
         if (statusEffectInstance2 != null && !NoEffectModule.isSlownessEnabled()) {
            value /= 1.0 + 0.2 * ((double)statusEffectInstance2.getAmplifier() + 1.0);
         }

         return value;
      }
   }

   private boolean lagbackWindowVisibility(Long value) {
      return (Boolean)this.damageBoostSetting.getValue() && this.damageBoostSetting.isAvailable() && (Boolean)this.lagCoolDownSetting.getValue() && this.lagCoolDownSetting.isAvailable();
   }

   private boolean lagbackCountVisibility(Integer integer) {
      return (Boolean)this.damageBoostSetting.getValue() && this.damageBoostSetting.isAvailable() && (Boolean)this.lagCoolDownSetting.getValue() && this.lagCoolDownSetting.isAvailable();
   }

   private boolean coolDownTimeVisibility(Double value) {
      return (Boolean)this.damageBoostSetting.getValue() && this.damageBoostSetting.isAvailable() && (Boolean)this.lagCoolDownSetting.getValue() && this.lagCoolDownSetting.isAvailable();
   }

   private boolean lagCoolDownVisibility(Boolean value) {
      return (Boolean)this.damageBoostSetting.getValue() && this.damageBoostSetting.isAvailable();
   }

   private boolean paperKbFixVisibility(Boolean value) {
      return (Boolean)this.damageBoostSetting.getValue() && this.damageBoostSetting.isAvailable();
   }

   private boolean distanceFixVisibility(Boolean value) {
      return (Boolean)this.damageBoostSetting.getValue() && this.damageBoostSetting.isAvailable();
   }

   private boolean boostDelayVisibility(Long value) {
      return (Boolean)this.damageBoostSetting.getValue() && this.damageBoostSetting.isAvailable();
   }

   private boolean boostFactorVisibility(Double value) {
      return (Boolean)this.damageBoostSetting.getValue() && this.damageBoostSetting.isAvailable();
   }

   private boolean boostSpeedVisibility(Double value) {
      return (Boolean)this.damageBoostSetting.getValue() && this.damageBoostSetting.isAvailable();
   }
}
