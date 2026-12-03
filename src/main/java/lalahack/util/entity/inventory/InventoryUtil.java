package lalahack.util.entity.inventory;

import java.util.EnumSet;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import lalahack.api.runtime.Globals;
import lalahack.mod.settings.enums.combat.placement.ReplenishSource;
import lalahack.util.domain.combat.ReplenishTarget;
import lalahack.util.domain.common.game_state.HotbarReplenishHandler;
import lalahack.util.misc.support.CursorPickupReplenisher;
import lalahack.util.types.helpers.AlreadyHeldStrategy;

public final class InventoryUtil implements Globals {
   static final ReplenishTarget constantValue = new ReplenishTarget(-1, ItemStack.EMPTY, ReplenishSource.NONE);
   private static final List<InventorySwapHandler> listValue = List.of(AlreadyHeldStrategy.constantValue, HotbarReplenishHandler.constantValue, CursorPickupReplenisher.constantValue);

   private InventoryUtil() {
      throw new AssertionError();
   }

   public static ItemStack getCursorStack() {
      return mc.player.currentScreenHandler.getCursorStack();
   }

   public static int getSelectedSlot() {
      return mc.player.getInventory().getSelectedSlot();
   }

   public static void clickSlot(int index, int index2, SlotActionType slotActionType) {
      int index3 = mc.player.currentScreenHandler.syncId;
      mc.interactionManager.clickSlot(index3, index, index2, slotActionType, mc.player);
   }

   public static void runWithReplenishTarget(ReplenishTarget replenishTarget, Runnable action) {
      withReplenishTarget(replenishTarget, target -> withSwapRun(action, target));
   }

   public static void withReplenishTarget(ReplenishTarget replenishTarget, Consumer<ReplenishTarget> consumer) {
      int index = getSelectedSlot();
      if (canReplenishTarget(replenishTarget)) {
         consumer.accept(replenishTarget);
         swapInSlot(replenishTarget, index);
      }
   }

   public static void setSelectedSlot(int index) {
      if (index >= 0 && index <= 8) {
         mc.player.getInventory().setSelectedSlot(index);
         mc.interactionManager.syncSelectedSlot();
      }
   }

   public static boolean canReplenishTarget(ReplenishTarget replenishTarget) {

      for (InventorySwapHandler inventorySwapHandler : listValue) {
         if (inventorySwapHandler.replenishFromTarget(replenishTarget)) {
            return true;
         }
      }

      return false;
   }

   public static boolean swapInSlot(ReplenishTarget replenishTarget, int index) {

      for (InventorySwapHandler inventorySwapHandler : listValue) {
         if (inventorySwapHandler.replenishFromSlot(index, replenishTarget)) {
            return true;
         }
      }

      return false;
   }

   public static ReplenishTarget findReplenishTargetForItem(Item item, EnumSet enumSet) {
      return findReplenishTarget(stack -> isItemStackOf(item, stack), enumSet);
   }

   public static ReplenishTarget findReplenishTarget(Predicate<ItemStack> predicate, EnumSet enumSet) {
      return findReplenishTargetByPredicate((stack, source) -> matchesReplenishPredicate(enumSet, predicate, stack, source));
   }

   public static ReplenishTarget findReplenishTargetByPredicate(BiPredicate<ItemStack, ReplenishSource> biPredicate) {
      ItemStack stack = mc.player.getOffHandStack();
      if (biPredicate.test(stack, ReplenishSource.OFFHAND)) {
         return ReplenishTarget.createReplenishTarget(stack);
      } else {
         for (int i = 0; i < 36; i++) {
            ItemStack stack2 = mc.player.getInventory().getStack(i);
            ReplenishSource replenishSource = i < 9 ? ReplenishSource.HOTBAR : ReplenishSource.INVENTORY;
            if (biPredicate.test(stack2, replenishSource)) {
               return new ReplenishTarget(i, stack2, replenishSource);
            }
         }

         return constantValue;
      }
   }

   private static boolean matchesReplenishPredicate(EnumSet enumSet, Predicate<ItemStack> predicate, ItemStack stack, ReplenishSource replenishSource) {
      return enumSet.contains(replenishSource) && predicate.test(stack);
   }

   private static boolean isItemStackOf(Item item, ItemStack stack) {
      return stack.isOf(item);
   }

   private static void withSwapRun(Runnable action, ReplenishTarget replenishTarget) {
      action.run();
   }

   static {
      EnumSet.of(ReplenishSource.OFFHAND, ReplenishSource.HOTBAR);
      EnumSet.of(ReplenishSource.OFFHAND, ReplenishSource.INVENTORY);
      EnumSet.of(ReplenishSource.OFFHAND, ReplenishSource.HOTBAR, ReplenishSource.INVENTORY);
   }
}
