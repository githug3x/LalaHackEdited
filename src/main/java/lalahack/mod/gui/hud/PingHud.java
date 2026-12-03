package lalahack.mod.gui.hud;

public final class PingHud extends TextHudElement {
   public PingHud() {
      super("Ping", "Displays the current server latency.", 0.01F, 0.16F);
   }

   @Override
   protected String text() {
      int index = lalahack.LaLaHack.fpsTracker == null ? 0 : lalahack.LaLaHack.fpsTracker.getPing();
      return "Ping: " + index + "ms";
   }
}
