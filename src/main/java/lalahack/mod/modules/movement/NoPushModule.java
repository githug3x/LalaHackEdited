package lalahack.mod.modules.movement;

import bichi.event.system.Subscribe;
import lalahack.api.events.lifecycle.EntityPushEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
public class NoPushModule extends Module {
   private static NoPushModule noPushModule;

   public NoPushModule() {
      super("NoPush", "Prevents entity and block pushes", Category.MOVEMENT);
      noPushModule = this;
   }

   public static boolean isNoPushActive() {
      return noPushModule != null && noPushModule.isEnabled();
   }

   @Subscribe
   public void onEntityPush(EntityPushEvent entityPushEvent) {
      entityPushEvent.cancel();
   }
}
