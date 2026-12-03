package lalahack.api.events.lifecycle;

import net.minecraft.entity.player.PlayerEntity;
import lalahack.api.events.base.Event;
public class TotemPopEvent extends Event {
   private final PlayerEntity poppedPlayer;

   public TotemPopEvent(PlayerEntity player) {
      this.poppedPlayer = player;
   }

   public PlayerEntity getPlayer2() {
      return this.poppedPlayer;
   }
}
