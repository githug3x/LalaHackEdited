package lalahack.util.entity.inventory;

import lalahack.util.domain.combat.ReplenishTarget;

public interface InventorySwapHandler {
   boolean replenishFromTarget(ReplenishTarget target);

   boolean replenishFromSlot(int value, ReplenishTarget target2);
}
