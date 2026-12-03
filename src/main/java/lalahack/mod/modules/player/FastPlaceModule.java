package lalahack.mod.modules.player;

import net.minecraft.item.Items;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
public class FastPlaceModule extends Module {
   public FastPlaceModule() {
      super("FastPlace", "Makes you throw exp faster", Category.PLAYER);
   }

   @Override
   public void onTick() {
      if (!isNotInGame()) {
         if (mc.player.isHolding(Items.EXPERIENCE_BOTTLE)) {
            mc.itemUseCooldown = 0;
         }
      }
   }
}
