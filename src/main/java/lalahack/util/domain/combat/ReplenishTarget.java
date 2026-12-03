package lalahack.util.domain.combat;

import net.minecraft.util.Hand;
import net.minecraft.item.ItemStack;
import lalahack.mod.settings.enums.combat.placement.ReplenishSource;
import lalahack.util.entity.inventory.InventoryUtil;
public class ReplenishTarget {
   private final int countValue;
   private final ItemStack stack;
   private final ReplenishSource replenishSource;
   private final boolean flagValue;

   public ReplenishTarget(int index, ItemStack stack2, ReplenishSource replenishSource2) {
      this(index, stack2, replenishSource2, isSelectedSource(replenishSource2, index));
   }

   public ReplenishTarget(
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1l11l,
      ItemStack IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllIII,
      ReplenishSource IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1111l,
      boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIll1l
   ) {
      this.countValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1l11l;
      this.stack = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllIII;
      this.replenishSource = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1111l;
      this.flagValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIll1l;
   }

   public static ReplenishTarget createReplenishTarget(ItemStack stack2) {
      return new ReplenishTarget(-1, stack2, ReplenishSource.OFFHAND);
   }

   public Hand getHand() {
      return this.replenishSource == ReplenishSource.OFFHAND ? Hand.OFF_HAND : Hand.MAIN_HAND;
   }

   public boolean isAvailable() {
      return this.replenishSource != ReplenishSource.NONE;
   }

   private static boolean isSelectedSource(ReplenishSource replenishSource2, int index) {
      return replenishSource2 == ReplenishSource.OFFHAND || replenishSource2 == ReplenishSource.HOTBAR && index == InventoryUtil.getSelectedSlot();
   }

   public int getCountValue() {
      return this.countValue;
   }

   public ItemStack getStack() {
      return this.stack;
   }

   public ReplenishSource getReplenishSource() {
      return this.replenishSource;
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }
}
