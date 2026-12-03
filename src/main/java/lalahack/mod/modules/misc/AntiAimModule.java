package lalahack.mod.modules.misc;

import bichi.event.system.Subscribe;
import net.minecraft.util.math.MathHelper;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.common.game_state.RotateMode;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.types.settings.Setting;
public class AntiAimModule extends Module {
   public static AntiAimModule INSTANCE;
   public final Setting<Double> rotateSpeedSetting = this.addNumber("RotateSpeed", 50.0, 1.0, 50.0, 1.0);
   public final Setting<Double> pitchSetting = this.addNumber("Pitch", 90.0, -90.0, 90.0, 1.0);
   private float amount = 0.0F;

   public AntiAimModule() {
      super("AntiAim", "Smoothly spinbots your player silently.", Category.MISC);
      INSTANCE = this;
   }

   @Override
   public void onEnable() {
      if (mc.player != null) {
         this.amount = mc.player.getYaw();
      }
   }

   @Override
   public void onDisable() {
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }
   }

   @Subscribe
   public void onClientTickEvent(ClientTickEvent event) {
      if (!isNotInGame() && lalahack.LaLaHack.rotationManager != null) {
         if (!lalahack.LaLaHack.rotationManager.hasHigherPriorityRequest(1)) {
            this.amount = MathHelper.wrapDegrees(this.amount + ((Double)this.rotateSpeedSetting.getValue()).floatValue());
            float value = MathHelper.clamp(((Double)this.pitchSetting.getValue()).floatValue(), -90.0F, 90.0F);
            AimRotation aimRotation = new AimRotation(this.amount, value);
            lalahack.LaLaHack.rotationManager.rotate(aimRotation, 1, null, RotateMode.SMOOTH, this, this::isEnabled);
         }
      }
   }
}
