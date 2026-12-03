package lalahack.mod.gui.hud;

import java.util.Locale;

public final class SpeedHud extends TextHudElement {
   public SpeedHud() {
      super("Speed", "Displays horizontal movement in blocks per second.", 0.01F, 0.19F);
   }

   @Override
   protected String text() {
      double value = !isNotInGame() && lalahack.LaLaHack.speedTracker != null ? lalahack.LaLaHack.speedTracker.getBlocksPerSecond(mc.player) : 0.0;
      return String.format(Locale.ROOT, "Speed: %.2f BPS", value);
   }
}
