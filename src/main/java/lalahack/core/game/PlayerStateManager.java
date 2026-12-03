package lalahack.core.game;

import bichi.event.system.Subscribe;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import lalahack.api.events.world.SendMovementEvent;
import lalahack.api.runtime.Globals;
import lalahack.mod.settings.enums.lifecycle.EventPhase;
import lalahack.mod.settings.enums.ui.Configurable;
public class PlayerStateManager extends Configurable {
   private double ratio;
   private double y;
   private double z;
   private boolean flagValue;
   private double airborneRiseDistance;

   public PlayerStateManager() {
      Globals.eventBus.register(this);
   }

   @Subscribe
   public void onSendMovementEvent(SendMovementEvent sendMovementEvent) {
      if (sendMovementEvent.getEventPhase() != EventPhase.POST) {
         double value = mc.player.lastY - mc.player.getY();
         if (!mc.player.isOnGround() && !(value <= 0.0)) {
            this.airborneRiseDistance += value;
         } else {
            this.airborneRiseDistance = 0.0;
         }
      }
   }

   public void captureState() {
      this.ratio = mc.player.getX();
      this.y = mc.player.getY();
      this.z = mc.player.getZ();
      this.flagValue = mc.player.isOnGround();
   }

   public void restoreState() {
      mc.player.setPosition(this.ratio, this.y, this.z);
      mc.player.setOnGround(this.flagValue);
   }

   public void setPosition(double value, double value2, double value3) {
      mc.player.setPosition(value, value2, value3);
   }

   public void setPositionWithOnGround(double value, double value2, double value3, boolean flag) {
      mc.player.setPosition(value, value2, value3);
      mc.player.setOnGround(flag);
   }

   public void sendPositionPacket(double value, double value2, double value3, boolean flag, boolean flag2, boolean flag3) {
      boolean flag4 = mc.player.horizontalCollision;
      mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround(value, value2, value3, flag, flag4));
      if (flag2) {
         mc.player.setPosition(value, value2, value3);
         if (flag3) {
            this.captureState();
         }
      }
   }

   public double getRatio() {
      return this.ratio;
   }

   public void setRatio(double value) {
      this.ratio = value;
   }

   public double getRatio2() {
      return this.y;
   }

   public void setRatio2(double value) {
      this.y = value;
   }

   public double getRatio3() {
      return this.z;
   }

   public void setRatio3(double value) {
      this.z = value;
   }

   public double getRatio4() {
      return this.airborneRiseDistance;
   }
}
