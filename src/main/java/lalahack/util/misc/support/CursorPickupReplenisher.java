package lalahack.util.misc.support;

import net.minecraft.screen.slot.SlotActionType;
import lalahack.mod.settings.enums.combat.placement.ReplenishSource;
import lalahack.util.domain.combat.ReplenishTarget;
import lalahack.util.entity.inventory.InventorySwapHandler;
import lalahack.util.entity.inventory.InventoryUtil;

public final class CursorPickupReplenisher implements InventorySwapHandler {
   public static final CursorPickupReplenisher constantValue = new CursorPickupReplenisher();

   private CursorPickupReplenisher() {
   }

   @Override
   public boolean replenishFromTarget(ReplenishTarget replenishTarget) {
      if (replenishTarget.getReplenishSource() != ReplenishSource.INVENTORY && replenishTarget.getReplenishSource() != ReplenishSource.HOTBAR) {
         return false;
      } else {
         int index = resolveScreenSlot(replenishTarget);
         InventoryUtil.clickSlot(index, InventoryUtil.getSelectedSlot(), SlotActionType.SWAP);
         return true;
      }
   }

   @Override
   public boolean replenishFromSlot(int index, ReplenishTarget replenishTarget) {
      return this.replenishFromTarget(replenishTarget);
   }

   private static int resolveScreenSlot(ReplenishTarget replenishTarget) {
      return replenishTarget.getReplenishSource() == ReplenishSource.HOTBAR ? replenishTarget.getCountValue() + 36 : replenishTarget.getCountValue();
   }
}
