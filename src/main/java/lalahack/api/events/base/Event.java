package lalahack.api.events.base;

public class Event {
   private boolean flagValue;

   public boolean isCancelled() {
      return this.flagValue;
   }

   public void cancel() {
      this.flagValue = true;
   }
}
