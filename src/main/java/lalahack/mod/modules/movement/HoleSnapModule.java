package lalahack.mod.modules.movement;

import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.util.math.Vec3d;
import net.minecraft.entity.attribute.EntityAttributes;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.actions.SpeedBypass;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.entity.world.HoleInfo;
import lalahack.util.types.settings.Setting;
public class HoleSnapModule extends Module {
   public final Setting<Double> rangeSetting = this.addNumber("Range", 5.0, 0.0, 20.0);
   public final Setting<SpeedBypass> modeSetting = this.addEnum("Mode", SpeedBypass.TIMER);
   public final Setting<Double> speedSetting = this.addNumber("Speed", 0.4, 0.05, 3.0, 0.05);
   public final Setting<Double> timerSpeedSetting = this.addNumber("TimerSpeed", 2.0, 1.0, 15.0, 0.1);
   public final Setting<Boolean> timeoutSetting = this.addBoolean("Timeout", true);
   public final Setting<Long> timeoutTimeSetting = this.addNumber("TimeoutTime", 500L, 250L, 2000L);
   public final Setting<Boolean> stepSetting = this.addBoolean("Step", true);
   public final Setting<Float> heightSetting = this.addNumber("Height", 2.0F, 0.6F, 2.0F);
   private long timeValue;
   private double ratio = 1.7976931348623157E308;
   private int countValue;
   private float amount = 0.6F;
   private boolean flagValue;
   public final Setting<Boolean> onlyOnGroundSetting = this.addBoolean("OnlyOnGround", true);
   public final Setting<Boolean> checkCappedSetting = this.addBoolean("CheckCapped", true);

   public HoleSnapModule() {
      super("HoleSnap", "Drags you into the nearest hole", Category.MOVEMENT);
      this.speedSetting.setVisibility(this::speedVisibility);
      this.timerSpeedSetting.setVisibility(this::timerSpeedVisibility);
      this.timeoutTimeSetting.setVisibility(this::timeoutTimeVisibility);
      this.heightSetting.setVisibility(this::heightVisibility);
   }

   @Override
   public void onEnable() {
      this.timeValue = System.currentTimeMillis();
      this.ratio = 1.7976931348623157E308;
      this.countValue = 0;
      this.resetTimer();
      this.flagValue = false;
      if (!isNotInGame()) {
         EntityAttributeInstance entityAttributeInstance = mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
         if (entityAttributeInstance != null) {
            this.amount = (float)entityAttributeInstance.getBaseValue();
         }

         StepModule stepModule = lalahack.LaLaHack.moduleManager == null ? null : (StepModule)lalahack.LaLaHack.moduleManager.getModule(StepModule.class);
         if (stepModule != null && stepModule.isEnabled()) {
            this.amount = stepModule.getAmount();
         }

         if ((Boolean)this.stepSetting.getValue()) {
            this.flagValue = true;
            if (!this.isStepModuleEnabled()) {
               this.setStepHeight((Float)this.heightSetting.getValue());
            }
         }
      }
   }

   @Override
   public void onDisable() {
      if (!isNotInGame() && this.flagValue && !this.isStepModuleEnabled()) {
         this.setStepHeight(this.amount);
      }

      this.flagValue = false;
      this.resetTimer();
   }

   @Override
   public void onTick() {
      if (isNotInGame()) {
         this.resetTimer();
      } else if ((Boolean)this.timeoutSetting.getValue() && System.currentTimeMillis() - this.timeValue >= (Long)this.timeoutTimeSetting.getValue()) {
         this.resetTimer();
         this.syncState();
      } else if (!mc.player.isTouchingWater()
         && !mc.player.isInLava()
         && !mc.player.isClimbing()
         && !mc.player.isGliding()) {
         if ((Boolean)this.onlyOnGroundSetting.getValue() && !mc.player.isOnGround()) {
            this.resetTimer();
         } else if (lalahack.LaLaHack.holeManager.isKnownHole(mc.player.getBlockPos())) {
            this.resetTimer();
            this.syncState();
         } else {
            HoleInfo holeInfo = null;
            double value = (Double)this.rangeSetting.getValue() * (Double)this.rangeSetting.getValue();

            for (HoleInfo holeInfo2 : lalahack.LaLaHack.holeManager.getListValue()) {
               if (!(Boolean)this.checkCappedSetting.getValue() || lalahack.LaLaHack.holeManager.isSuitableHoleArea(holeInfo2.getBlockPos())) {
                  double value2 = mc.player.squaredDistanceTo(Vec3d.ofCenter(holeInfo2.getBlockPos()));
                  if (value2 < value) {
                     value = value2;
                     holeInfo = holeInfo2;
                  }
               }
            }

            if (holeInfo == null) {
               this.resetTimer();
               this.syncState();
            } else {
               Vec3d vec = Vec3d.ofCenter(holeInfo.getBlockPos());
               Vec3d vec2 = vec.subtract(mc.player.getEntityPos());
               double value3 = vec2.horizontalLength();
               if (!(value3 < 0.12) && !mc.player.getBlockPos().equals(holeInfo.getBlockPos())) {
                  if (value3 >= this.ratio - 0.002) {
                     this.countValue++;
                  } else {
                     this.countValue = 0;
                  }

                  this.ratio = value3;
                  if (this.countValue > 8) {
                     this.resetTimer();
                     this.syncState();
                  } else {
                     if (this.modeSetting.getValue() == SpeedBypass.TIMER) {
                        this.applyTimerBoost();
                     } else {
                        this.resetTimer();
                     }

                     if ((Boolean)this.stepSetting.getValue() && !this.isStepModuleEnabled()) {
                        this.setStepHeight((Float)this.heightSetting.getValue());
                        this.flagValue = true;
                     }

                     double value4 = this.modeSetting.getValue() == SpeedBypass.TIMER ? (Double)this.speedSetting.getValue() : 0.2873;
                     if (this.modeSetting.getValue() == SpeedBypass.GRIM) {
                        value4 *= 0.75;
                     }

                     double value5 = Math.min(1.0, value4 / Math.max(value3, 1.0E-4));
                     Vec3d vec3 = mc.player.getVelocity();
                     mc.player.setVelocity(vec2.x * value5, vec3.y, vec2.z * value5);
                  }
               } else {
                  this.resetTimer();
                  this.syncState();
               }
            }
         }
      } else {
         this.resetTimer();
         this.syncState();
      }
   }

   private void applyTimerBoost() {
      if (lalahack.LaLaHack.timerManager != null) {
         lalahack.LaLaHack.timerManager.setOverride(this, ((Double)this.timerSpeedSetting.getValue()).floatValue(), 200);
      }
   }

   private void resetTimer() {
      if (lalahack.LaLaHack.timerManager != null) {
         lalahack.LaLaHack.timerManager.removeOverride(this);
      }
   }

   private void setStepHeight(float value) {
      if (mc.player != null && mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT) != null) {
         mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT).setBaseValue((double)value);
      }
   }

   private boolean isStepModuleEnabled() {
      StepModule stepModule = (StepModule)lalahack.LaLaHack.moduleManager.getModule(StepModule.class);
      return stepModule != null && stepModule.isEnabled();
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public float getAmount() {
      return this.amount;
   }

   private boolean heightVisibility(Float value) {
      return (Boolean)this.stepSetting.getValue();
   }

   private boolean timeoutTimeVisibility(Long value) {
      return (Boolean)this.timeoutSetting.getValue();
   }

   private boolean timerSpeedVisibility(Double value) {
      return this.modeSetting.getValue() == SpeedBypass.TIMER;
   }

   private boolean speedVisibility(Double value) {
      return this.modeSetting.getValue() == SpeedBypass.TIMER;
   }
}
