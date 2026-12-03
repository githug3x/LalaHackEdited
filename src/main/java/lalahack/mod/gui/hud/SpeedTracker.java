package lalahack.mod.gui.hud;

import bichi.event.system.Subscribe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import lalahack.api.events.lifecycle.ClientTickPostEvent;
import lalahack.api.runtime.Globals;
import lalahack.mod.settings.enums.ui.Configurable;
public class SpeedTracker extends Configurable {
   private final List<Float> listValue = new ArrayList<>();
   private float amount = 0.0F;

   public SpeedTracker() {
      Globals.eventBus.register(this);
   }

   @Subscribe
   private void onClientTickPostEvent(ClientTickPostEvent event) {
      if (!isNotInGame()) {
         this.sampleSpeed();
      }
   }

   public void sampleSpeed() {
      this.listValue.add(this.measureHorizontalDelta(mc.player));

      while (this.listValue.size() > 20) {
         this.listValue.removeFirst();
      }

      this.amount = this.listValue.stream().reduce(0.0F, Float::sum) / (float)this.listValue.size();
   }

   public double getBlocksPerTick(PlayerEntity player) {
      return mc.player == player ? (double)this.amount : (double)this.measureHorizontalDelta(player);
   }

   public double getBlocksPerSecond(PlayerEntity player) {
      return this.getBlocksPerTick(player) * 20.0 * (double)lalahack.LaLaHack.timerMultiplier;
   }

   public double getKilometersPerHour(PlayerEntity player) {
      return this.getBlocksPerSecond(player) * 3.6;
   }

   public float measureHorizontalDelta(Entity entity) {
      Entity entity2 = entity.getVehicle();
      double value = entity.getX() - entity.lastX;
      double value2 = entity.getZ() - entity.lastZ;
      if (entity2 != null) {
         value = entity2.getX() - entity2.lastX;
         value2 = entity2.getZ() - entity2.lastZ;
      }

      return (float)Math.hypot(value, value2);
   }
}
