package lalahack.core.game;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Predicate;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import lalahack.api.runtime.Globals;
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.util.network.InteractionRequest;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.enums.SwitchResult;

public final class ItemSwitchManager implements Globals {
   private final Deque<InteractionRequest> deque = new ArrayDeque<>();

   public boolean hasPendingInteraction() {
      return !this.deque.isEmpty();
   }

   public boolean canSwitch(Predicate<net.minecraft.item.ItemStack> predicate) {
      return this.canSwitch(predicate, AntiCheatModule.getSwitchMode());
   }

   public boolean canSwitch(Predicate<net.minecraft.item.ItemStack> predicate, SwitchMode switchMode) {
      if (mc.player != null && predicate != null) {
         return predicate.test(mc.player.getInventory().getStack(mc.player.getInventory().getSelectedSlot()))
            ? true
            : this.switchToItem(predicate, switchMode, null) != null;
      } else {
         return false;
      }
   }

   public SwitchResult switchItem(Predicate<net.minecraft.item.ItemStack> predicate, SwitchMode switchMode, Object object) {
      if (object != null && mc.player != null && predicate != null) {
         if (predicate.test(mc.player.getInventory().getStack(mc.player.getInventory().getSelectedSlot()))) {
            return SwitchResult.notSwitched;
         } else {
            for (InteractionRequest interactionRequest : this.deque) {
               if (interactionRequest.objectValue == object) {
                  if (predicate.test(mc.player.getInventory().getStack(mc.player.getInventory().getSelectedSlot()))) {
                     return SwitchResult.notSwitched;
                  }

                  this.revertOwned(object);
                  break;
               }
            }

            SwitchResult switchResult = this.switchToItem(predicate, switchMode, object);
            return switchResult == null ? SwitchResult.constantValue : switchResult;
         }
      } else {
         return SwitchResult.constantValue;
      }
   }

   private SwitchResult switchToItem(Predicate<net.minecraft.item.ItemStack> predicate, SwitchMode switchMode, Object object) {
      if (mc.player != null && mc.interactionManager != null && predicate != null) {
         int index = mc.player.getInventory().getSelectedSlot();
         if (predicate.test(mc.player.getInventory().getStack(index))) {
            return SwitchResult.notSwitched;
         } else if (switchMode == SwitchMode.NONE) {
            return null;
         } else if (switchMode == SwitchMode.INVENTORY) {
            int index2 = this.findSlotMatching(predicate, 0, 36);
            if (index2 == -1) {
               return null;
            } else {
               int index3 = this.toScreenSlot(index2);
               mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, index3, index, SlotActionType.SWAP, mc.player);
               this.deque.push(new InteractionRequest(index, index3, true, switchMode, object));
               return new SwitchResult(object, true);
            }
         } else {
            int index4 = this.findSlotMatching(predicate, 0, 9);
            if (index4 == -1) {
               return null;
            } else if (switchMode != SwitchMode.NORMAL) {
               this.deque.push(new InteractionRequest(index, -1, false, switchMode, object));
               mc.player.getInventory().setSelectedSlot(index4);
               mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(index4));
               return new SwitchResult(object, true);
            } else {
               boolean flag = false;
               if (object != null) {
                  for (InteractionRequest interactionRequest : this.deque) {
                     if (interactionRequest.objectValue == object) {
                        flag = true;
                        break;
                     }
                  }
               }

               if (!flag) {
                  this.deque.push(new InteractionRequest(index, -1, false, switchMode, object));
               }

               mc.player.getInventory().setSelectedSlot(index4);
               mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(index4));
               return new SwitchResult(object, object == null);
            }
         }
      } else {
         return null;
      }
   }

   public void processQueue() {
      if (this.hasPendingInteraction()) {
         if (this.deque.isEmpty() || ((InteractionRequest)this.deque.peek()).objectValue == null) {
            this.processPendingRequest();
         }
      }
   }

   private void processPendingRequest() {
      if (!this.deque.isEmpty()) {
         InteractionRequest interactionRequest = (InteractionRequest)this.deque.pop();
         this.executeInteraction(interactionRequest);
      }
   }

   private void executeInteraction(InteractionRequest interactionRequest) {
      if (mc.player != null && mc.player.networkHandler != null) {
         if (interactionRequest.flagValue) {
            int index = mc.player.getInventory().getSelectedSlot();
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, interactionRequest.targetScreenSlot, index, SlotActionType.SWAP, mc.player);
         } else {
            mc.player.getInventory().setSelectedSlot(interactionRequest.countValue);
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(interactionRequest.countValue));
         }
      }
   }

   public void revertOwned(Object object) {
      if (object != null) {
         this.deque.removeIf(request -> this.executeOwnedInteraction(object, request));
      }
   }

   public void revertSwitch(SwitchResult switchResult) {
      if (switchResult != null && switchResult.flagValue) {
         this.deque.removeIf(request -> this.executeMatchingInteraction(switchResult, request));
      }
   }

   private int toScreenSlot(int index) {
      return index < 9 ? index + 36 : index;
   }

   private int findSlotMatching(Predicate<net.minecraft.item.ItemStack> predicate, int index, int index2) {

      for (int i = index; i < index2; i++) {
         if (predicate.test(mc.player.getInventory().getStack(i))) {
            return i;
         }
      }

      return -1;
   }

   private boolean executeMatchingInteraction(SwitchResult switchResult, InteractionRequest interactionRequest) {
      if (interactionRequest.objectValue == switchResult.objectValue) {
         this.executeInteraction(interactionRequest);
         return true;
      } else {
         return false;
      }
   }

   private boolean executeOwnedInteraction(Object object, InteractionRequest interactionRequest) {
      if (interactionRequest.objectValue == object) {
         this.executeInteraction(interactionRequest);
         return true;
      } else {
         return false;
      }
   }
}
