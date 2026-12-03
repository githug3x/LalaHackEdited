package lalahack.api.events.input;

import lalahack.api.events.base.Event;

public class ChatSendEvent extends Event {
   private final String label;

   public ChatSendEvent(String text) {
      this.label = text;
   }

   public String getLabel() {
      return this.label;
   }
}
