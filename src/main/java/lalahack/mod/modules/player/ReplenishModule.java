package lalahack.mod.modules.player;

import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.network.TransferMode;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public class ReplenishModule extends Module {
   public final Setting<TransferMode> modeSetting = this.addEnum("Mode", TransferMode.QuickMove);
   public final Setting<Double> delaySetting = this.addNumber("Delay", 0.0, 0.0, 5.0, 0.01);
   public final Setting<Integer> minSetting = this.addNumber("Min", 50, 1, 100);
   public final Setting<Double> forceDelaySetting = this.addNumber("ForceDelay", 0.2, 0.0, 4.0, 0.01);
   public final Setting<Integer> forceMinSetting = this.addNumber("ForceMin", 31, 1, 100);
   private final StopwatchTimer stopwatch = new StopwatchTimer();

   public ReplenishModule() {
      super("Replenish", "Refills partial hotbar stacks from the inventory.", Category.PLAYER);
      this.stopwatch.reset();
   }

   @Override
   public void onTick() {
      if (!isNotInGame() && mc.interactionManager != null) {
         for (int i = 0; i < 9; i++) {
            if (this.needsReplenish(i)) {
               this.stopwatch.reset();
               return;
            }
         }
      }
   }

   private boolean needsReplenish(int index) {
      ItemStack stack = mc.player.getInventory().getStack(index);
      if (!stack.isEmpty() && stack.isStackable()) {
         int index2 = (int)((double)stack.getCount() / (double)stack.getMaxCount() * 100.0);
         if (index2 > (Integer)this.minSetting.getValue()) {
            return false;
         } else {
            for (int i = 9; i < 36; i++) {
               ItemStack stack2 = mc.player.getInventory().getStack(i);
               if (canMergeStack(stack, stack2)) {
                  long time = (long)(index2 > this.forceMinSetting.getValue() ? (Double)this.delaySetting.getValue() : (Double)this.forceDelaySetting.getValue() * 1000.0);
                  if (!this.stopwatch.hasElapsed(time)) {
                     return false;
                  }

                  if (this.modeSetting.getValue() == TransferMode.QuickMove) {
                     mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
                  } else {
                     int index3 = index + 36;
                     mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, i, 0, SlotActionType.PICKUP, mc.player);
                     mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, index3, 0, SlotActionType.PICKUP, mc.player);
                     mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, i, 0, SlotActionType.PICKUP, mc.player);
                  }

                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean canMergeStack(ItemStack stack, ItemStack stack2) {
      return !stack2.isEmpty() && ItemStack.areItemsAndComponentsEqual(stack, stack2) && stack.isStackable() && stack.getCount() < stack.getMaxCount();
   }
}
