package lalahack.mod.modules.client;

import lalahack.mod.gui.hud.HudEditorScreen;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;

public class HudEditorModule extends Module {
   public HudEditorModule() {
      super("HudEditor", "Edit HUD element positions", Category.CLIENT);
   }

   @Override
   public void onEnable() {
      if (isNotInGame()) {
         this.syncState();
      } else {
         mc.setScreen(HudEditorScreen.getInstance());
         this.syncState();
      }
   }
}
