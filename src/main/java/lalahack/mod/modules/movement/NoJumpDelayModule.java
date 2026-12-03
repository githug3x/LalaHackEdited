package lalahack.mod.modules.movement;

import bichi.event.system.Subscribe;
import lalahack.api.events.render.JumpCooldownEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
public class NoJumpDelayModule extends Module {
   public NoJumpDelayModule() {
      super("NoJumpDelay", "Disables jump delay", Category.MOVEMENT);
   }

   @Subscribe
   public void onJumpCooldownEvent(JumpCooldownEvent jumpCooldownEvent) {
      jumpCooldownEvent.setCountValue(0);
   }
}
