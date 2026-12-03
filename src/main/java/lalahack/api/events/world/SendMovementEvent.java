package lalahack.api.events.world;

import lalahack.api.events.base.Event;
import lalahack.mod.settings.enums.lifecycle.EventPhase;

public class SendMovementEvent extends Event {
   private final EventPhase eventPhase;

   public SendMovementEvent(EventPhase eventPhase2) {
      this.eventPhase = eventPhase2;
   }

   public EventPhase getEventPhase() {
      return this.eventPhase;
   }
}
