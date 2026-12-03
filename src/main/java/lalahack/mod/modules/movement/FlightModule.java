package lalahack.mod.modules.movement;

import bichi.event.system.Subscribe;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.world.PlayerMoveEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;

public final class FlightModule extends Module {
   public final Setting<Double> speedSetting = this.addNumber("Speed", 0.6, 0.0, 5.0, 0.05);
   public final Setting<Double> verticalSpeedSetting = this.addNumber("VerticalSpeed", 0.5, 0.0, 5.0, 0.05);
   private boolean flagValue;

   public FlightModule() {
      super("Flight", "Moves freely in the air while the module is enabled.", Category.MOVEMENT);
   }

   @Override
   public void onEnable() {
      this.flagValue = mc.player != null && mc.player.hasNoGravity();
      if (mc.player != null) {
         mc.player.setNoGravity(true);
      }
   }

   @Override
   public void onDisable() {
      if (mc.player != null) {
         mc.player.setNoGravity(this.flagValue);
         Vec3d vec = mc.player.getVelocity();
         mc.player.setVelocity(vec.x, 0.0, vec.z);
      }
   }

   @Subscribe
   private void onClientTickFlight(ClientTickEvent event) {
      if (!isNotInGame()) {
         mc.player.setNoGravity(true);
      }
   }

   @Subscribe
   private void onPlayerMove(PlayerMoveEvent playerMoveEvent) {
      if (!isNotInGame()) {
         Vec2f vec2f = mc.player.input.getMovementInput();
         double value = (double)vec2f.y;
         double value2 = (double)vec2f.x;
         double value3 = Math.sqrt(value * value + value2 * value2);
         if (value3 > 1.0) {
            value /= value3;
            value2 /= value3;
         }

         double value4 = Math.toRadians((double)mc.player.getYaw());
         double value5 = (Double)this.speedSetting.getValue();
         double value6 = value * value5 * -Math.sin(value4) + value2 * value5 * Math.cos(value4);
         double value7 = value * value5 * Math.cos(value4) - value2 * value5 * -Math.sin(value4);
         double value8 = 0.0;
         if (mc.options.jumpKey.isPressed()) {
            value8 += this.verticalSpeedSetting.getValue();
         }

         if (mc.options.sneakKey.isPressed()) {
            value8 -= this.verticalSpeedSetting.getValue();
         }

         playerMoveEvent.setVec(new Vec3d(value6, value8, value7));
      }
   }
}
