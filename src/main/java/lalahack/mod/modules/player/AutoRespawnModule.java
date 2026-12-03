package lalahack.mod.modules.player;

import net.minecraft.client.gui.screen.DeathScreen;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
public class AutoRespawnModule extends Module {
   public AutoRespawnModule() {
      super("AutoRespawn", "Automatically respawns after death.", Category.PLAYER);
   }

   @Override
   public void onTick() {
      if (mc.player != null && mc.currentScreen instanceof DeathScreen) {
         mc.player.requestRespawn();
         mc.setScreen(null);
      }
   }
}
