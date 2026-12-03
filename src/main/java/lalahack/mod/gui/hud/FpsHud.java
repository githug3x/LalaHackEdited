package lalahack.mod.gui.hud;

public final class FpsHud extends TextHudElement {
   public FpsHud() {
      super("FPS", "Displays the current client frame rate.", 0.01F, 0.1F);
   }

   @Override
   protected String text() {
      return "FPS: " + mc.getCurrentFps();
   }
}
