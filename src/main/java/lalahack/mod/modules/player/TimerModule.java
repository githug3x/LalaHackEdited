package lalahack.mod.modules.player;

import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.misc.security.FeatureAccessGate;
import lalahack.util.types.options.AntiCheatProfile;
import lalahack.util.types.settings.Setting;

public class TimerModule extends Module {
   public final Setting<AntiCheatProfile> modeSetting = this.addEnum("Mode", AntiCheatProfile.NORMAL);
   public final Setting<Float> speedSetting = this.addNumber("Speed", 1.9F, 0.1F, 15.0F, 0.05F);
   public final Setting<Boolean> lagSetting = this.addBoolean("Lag", false);
   public final Setting<Float> thresholdSetting = this.addNumber("Threshold", 1.0F, 0.0F, 10.0F, 0.05F);
   public final Setting<Boolean> stepSetting = this.addBoolean("Step", false);

   public TimerModule() {
      super("Timer", "Speeds up the game", Category.PLAYER);
   }

   @Override
   public void onEnable() {
      if (!FeatureAccessGate.isFeatureAllowed("timer")) {
         this.syncState();
      } else {
         this.applyTimerSpeed();
      }
   }

   @Override
   public void onTick() {
      this.applyTimerSpeed();
   }

   @Override
   public void onDisable() {
      this.resetTimerSpeed();
   }

   private void applyTimerSpeed() {
      
      if (lalahack.LaLaHack.timerManager != null) {
         lalahack.LaLaHack.timerManager.setOverride(this, this.getEffectiveSpeed(), 400);
      }
   }

   private void resetTimerSpeed() {
      if (lalahack.LaLaHack.timerManager != null) {
         lalahack.LaLaHack.timerManager.removeOverride(this);
      }
   }

   public float getEffectiveSpeed() {
      float value = (Float)this.speedSetting.getValue();
      if (this.modeSetting.getValue() == AntiCheatProfile.INTAVE) {
         value = Math.min(value, 1.5F);
      }

      if (this.modeSetting.getValue() == AntiCheatProfile.GRIM) {
         value = Math.min(value, 1.2F);
      }

      return value;
   }
}
