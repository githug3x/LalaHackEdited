package lalahack.mod.modules.combat;

import net.minecraft.util.Hand;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.enums.SwitchMode;
public class KeyPearlModule extends Module {
   private static boolean flagValue;

   public KeyPearlModule() {
      super("KeyPearl", "Throws a pearl when enabled.", Category.COMBAT);
   }

   @Override
   public void onEnable() {
      this.syncState();
      if (!isNotInGame()) {
         if (mc.player.getOffHandStack().isOf(Items.ENDER_PEARL)) {
            this.useItemInHand(Hand.OFF_HAND);
         } else {
            AntiCheatModule antiCheatModule = AntiCheatModule.getInstance();
            SwitchMode switchMode = antiCheatModule == null ? SwitchMode.NORMAL : (SwitchMode)antiCheatModule.switchModeSetting.getValue();
            if (lalahack.LaLaHack.itemSwitchManager.canSwitch(KeyPearlModule::isEnderPearlItem, switchMode)) {
               try {
                  this.useItemInHand(Hand.MAIN_HAND);
               } finally {
                  if (switchMode == SwitchMode.SILENT || switchMode == SwitchMode.INVENTORY) {
                     lalahack.LaLaHack.itemSwitchManager.processQueue();
                  }
               }
            }
         }
      }
   }

   public static boolean isFlagValue() {
      return flagValue;
   }

   private void useItemInHand(Hand hand) {
      flagValue = true;

      try {
         mc.interactionManager.interactItem(mc.player, hand);
      } finally {
         flagValue = false;
      }
   }

   private static boolean isEnderPearlItem(ItemStack stack) {
      return stack.isOf(Items.ENDER_PEARL);
   }
}
