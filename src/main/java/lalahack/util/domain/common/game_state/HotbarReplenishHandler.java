package lalahack.util.domain.common.game_state;

import lalahack.mod.settings.enums.combat.placement.ReplenishSource;
import lalahack.util.domain.combat.ReplenishTarget;
import lalahack.util.entity.inventory.InventorySwapHandler;
import lalahack.util.entity.inventory.InventoryUtil;

public final class HotbarReplenishHandler implements InventorySwapHandler {
   public static final HotbarReplenishHandler constantValue = new HotbarReplenishHandler();

   private HotbarReplenishHandler() {
   }

   @Override
   public boolean replenishFromTarget(ReplenishTarget replenishTarget) {
      if (replenishTarget.getReplenishSource() == ReplenishSource.HOTBAR) {
         InventoryUtil.setSelectedSlot(replenishTarget.getCountValue());
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean replenishFromSlot(int index, ReplenishTarget replenishTarget) {
      if (replenishTarget.getReplenishSource() == ReplenishSource.HOTBAR) {
         InventoryUtil.setSelectedSlot(index);
         return true;
      } else {
         return false;
      }
   }
}
