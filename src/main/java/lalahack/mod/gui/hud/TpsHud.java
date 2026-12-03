package lalahack.mod.gui.hud;

import java.util.Locale;

public final class TpsHud extends TextHudElement {
   public TpsHud() {
      super("TPS", "Displays the server tick rate.", 0.01F, 0.13F);
   }

   @Override
   protected String text() {
      float value = lalahack.LaLaHack.fpsTracker == null ? 20.0F : lalahack.LaLaHack.fpsTracker.getAmount();
      return String.format(Locale.ROOT, "TPS: %.1f", value);
   }
}
