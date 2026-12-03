package lalahack.util.types.helpers;

import lalahack.util.domain.combat.ReplenishTarget;
import lalahack.util.entity.inventory.InventorySwapHandler;

public final class AlreadyHeldStrategy implements InventorySwapHandler {
   public static final AlreadyHeldStrategy constantValue = new AlreadyHeldStrategy();

   private AlreadyHeldStrategy() {
   }

   @Override
   public boolean replenishFromTarget(ReplenishTarget replenishTarget) {
      return replenishTarget.isFlagValue();
   }

   @Override
   public boolean replenishFromSlot(int index, ReplenishTarget replenishTarget) {
      return replenishTarget.isFlagValue();
   }
}
