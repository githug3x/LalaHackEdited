package lalahack.mod.modules.combat;

import bichi.event.system.Subscribe;
import net.minecraft.util.Hand;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.mod.gui.clickgui.ClickGuiScreen;
import lalahack.mod.modules.client.AntiCheatModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.combat.rotation.swing.SwingMode2;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.movement.AimRotation;
import lalahack.util.entity.inventory.EnchantmentUtil;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.enums.SwitchResult;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;

public final class AutoXPModule extends Module {
   public static AutoXPModule autoXPModule;
   public final Setting<Boolean> autoModeSetting = this.addBoolean("AutoMode", true);
   public final Setting<Integer> minDurabilitySetting = this.addNumber("MinDurability", 50, 1, 99);
   public final Setting<Integer> maxDurabilitySetting = this.addNumber("MaxDurability", 82, 2, 100);
   public final Setting<Boolean> rotationSetting = this.addBoolean("Rotation", true);
   public final Setting<Boolean> instantSetting = this.addBoolean("Instant", false);
   public final Setting<Boolean> onlyBrokenSetting = this.addBoolean("OnlyBroken", true);
   public final Setting<Integer> delaySetting = this.addNumber("Delay", 1, 0, 5);
   public final Setting<Boolean> inventorySwapSetting = this.addBoolean("InventorySwap", true);
   public final Setting<SwingMode2> swingSetting = this.addEnum("Swing", SwingMode2.PACKET);
   public final Setting<Boolean> usingPauseSetting = this.addBoolean("UsingPause", false);
   public final Setting<Boolean> onlyGroundSetting = this.addBoolean("OnlyGround", false);
   public final Setting<Boolean> autoDisableSetting = this.addBoolean("AutoDisable", false);
   private final StopwatchTimer stopwatch = new StopwatchTimer();
   private boolean flagValue;
   private boolean searchingInventory;
   private int countValue;

   public AutoXPModule() {
      super("AutoXP", "Automatically throws XP bottles to repair mending armor.", Category.COMBAT);
      autoXPModule = this;
      this.minDurabilitySetting.setParent(this.autoModeSetting);
      this.maxDurabilitySetting.setParent(this.autoModeSetting);
      this.instantSetting.setParent(this.rotationSetting);
      this.onlyBrokenSetting.setVisibility(this::onlyBrokenVisibility);
      this.autoDisableSetting.setVisibility(this::autoDisableVisibility);
   }

   @Override
   public int getEventPriority(Class type) {
      return type == ClientTickEvent.class ? 950 : 0;
   }

   @Override
   public void onEnable() {
      this.flagValue = false;
      this.searchingInventory = false;
      if (!isNotInGame()) {
         this.countValue = this.countExperienceBottles();
      }
   }

   @Override
   public void onDisable() {
      this.flagValue = false;
      this.searchingInventory = false;
      if (lalahack.LaLaHack.rotationManager != null) {
         lalahack.LaLaHack.rotationManager.cancel(this);
      }

      if (lalahack.LaLaHack.itemSwitchManager != null) {
         lalahack.LaLaHack.itemSwitchManager.revertOwned(this);
      }
   }

   @Subscribe
   public void onClientTickEvent(ClientTickEvent event) {
      if (!isNotInGame()) {
         this.countValue = this.countExperienceBottles();
         this.updateDurabilityMode();
         this.flagValue = this.canThrowExperience();
         if (!(Boolean)this.inventorySwapSetting.getValue() || this.isScreenAllowed()) {
            if (this.shouldThrowNow()) {
               this.countValue = Math.max(0, this.countValue - 1);
               this.throwExperience();
            }

            if (!(Boolean)this.autoModeSetting.getValue() && (Boolean)this.autoDisableSetting.getValue() && !this.flagValue) {
               this.syncState();
            }
         }
      }
   }

   private void updateDurabilityMode() {
      if ((Boolean)this.autoModeSetting.getValue()) {
         int index = this.calcMinArmorDurability();
         if (!this.searchingInventory) {
            if (index <= (Integer)this.minDurabilitySetting.getValue()) {
               this.searchingInventory = true;
            }
         } else if (index >= (Integer)this.maxDurabilitySetting.getValue() || index == 100) {
            this.searchingInventory = false;
         }
      }
   }

   private int calcMinArmorDurability() {
      int count = 100;
      boolean flag = false;

      for (EquipmentSlot slotType : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         ItemStack stack = mc.player.getEquippedStack(slotType);
         if (!stack.isEmpty() && stack.isDamageable() && EnchantmentUtil.hasEnchantmentOnStack(Enchantments.MENDING, stack)) {
            flag = true;
            int index = calcDurabilityPercent(stack);
            if (index < count) {
               count = index;
            }
         }
      }

      return flag ? count : 100;
   }

   private void throwExperience() {
      float value = mc.player.getYaw();
      if (!(Boolean)this.rotationSetting.getValue()) {
         this.sendThrowPacket(value, mc.player.getPitch());
      } else {
         AimRotation aimRotation = new AimRotation(value, 88.0F);
         Runnable action = () -> this.throwExperienceIfReady(value);
         if (lalahack.LaLaHack.rotationManager == null) {
            action.run();
         } else if ((Boolean)this.instantSetting.getValue()) {
            lalahack.LaLaHack.rotationManager.rotateOnTick(aimRotation, 950, action);
         } else {
            lalahack.LaLaHack.rotationManager.rotate(aimRotation, 950, action, AntiCheatModule.getRotateMode(), this, this::shouldThrowNow);
         }
      }
   }

   private void sendThrowPacket(float value, float value2) {
      if (!isNotInGame() && mc.player.networkHandler != null) {
         SwitchResult switchResult = this.switchToExperienceBottle();
         if (switchResult != null && switchResult.isSuccess()) {
            try {
               mc.player.networkHandler.sendPacket(new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, 0, value, value2));
               this.performSwing(Hand.MAIN_HAND);
               this.stopwatch.reset();
            } finally {
               if (lalahack.LaLaHack.itemSwitchManager != null) {
                  lalahack.LaLaHack.itemSwitchManager.revertSwitch(switchResult);
               }
            }
         }
      }
   }

   private SwitchResult switchToExperienceBottle() {
      if (lalahack.LaLaHack.itemSwitchManager == null) {
         return null;
      } else {
         if ((Boolean)this.inventorySwapSetting.getValue() && this.findBottleSlot(0, 36) != -1) {
            SwitchResult switchResult = lalahack.LaLaHack.itemSwitchManager.switchItem(AutoXPModule::isExperienceBottleInventory, SwitchMode.INVENTORY, this);
            if (switchResult.isSuccess()) {
               return switchResult;
            }
         }

         return this.findBottleSlot(0, 9) != -1 ? lalahack.LaLaHack.itemSwitchManager.switchItem(AutoXPModule::isExperienceBottleSilent, SwitchMode.SILENT, this) : null;
      }
   }

   private boolean canThrowExperience() {
      if (this.isEnabled() && !isNotInGame()) {
         if (mc.currentScreen != null) {
            return false;
         } else if ((Boolean)this.usingPauseSetting.getValue() && mc.player.isUsingItem()) {
            return false;
         } else {
            boolean flag = this.findBottleSlot(0, 9) != -1 || (Boolean)this.inventorySwapSetting.getValue() && this.findBottleSlot(0, 36) != -1;
            if (!flag) {
               if ((Boolean)this.autoModeSetting.getValue()) {
                  this.searchingInventory = false;
               }

               return false;
            } else if ((Boolean)this.autoModeSetting.getValue()) {
               return this.searchingInventory;
            } else if (!(Boolean)this.onlyBrokenSetting.getValue()) {
               return true;
            } else {
               for (EquipmentSlot slotType : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                  ItemStack stack = mc.player.getEquippedStack(slotType);
                  if (!stack.isEmpty() && calcDurabilityPercent(stack) < 100 && EnchantmentUtil.hasEnchantmentOnStack(Enchantments.MENDING, stack)) {
                     return true;
                  }
               }

               return false;
            }
         }
      } else {
         return false;
      }
   }

   private boolean shouldThrowNow() {
      return this.isEnabled()
         && this.canThrowExperience()
         && this.stopwatch.hasElapsed((long)((Integer)this.delaySetting.getValue()).intValue() * 20L)
         && (!(Boolean)this.onlyGroundSetting.getValue() || mc.player.isOnGround());
   }

   private boolean isScreenAllowed() {
      return mc.currentScreen == null
         || mc.currentScreen instanceof OptionsScreen
         || mc.currentScreen instanceof ChatScreen
         || mc.currentScreen instanceof InventoryScreen
         || mc.currentScreen instanceof ClickGuiScreen
         || mc.currentScreen instanceof GameMenuScreen;
   }

   private int countExperienceBottles() {
      if (mc.player == null) {
         return 0;
      } else {
         int index = mc.player.getOffHandStack().isOf(Items.EXPERIENCE_BOTTLE) ? mc.player.getOffHandStack().getCount() : 0;

         for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isOf(Items.EXPERIENCE_BOTTLE)) {
               index += stack.getCount();
            }
         }

         return index;
      }
   }

   private int findBottleSlot(int index, int index2) {
      if (mc.player == null) {
         return -1;
      } else {
         for (int i = index; i < index2; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.EXPERIENCE_BOTTLE)) {
               return i;
            }
         }

         return -1;
      }
   }

   private static int calcDurabilityPercent(ItemStack stack) {
      if (stack.isDamageable() && stack.getMaxDamage() > 0) {
         return stack.getDamage() == stack.getMaxDamage()
            ? 100
            : (int)((double)(stack.getMaxDamage() - stack.getDamage()) / Math.max(0.1, (double)stack.getMaxDamage()) * 100.0);
      } else {
         return 100;
      }
   }

   private void performSwing(Hand hand) {
      switch (this.swingSetting.getValue()) {
         case MAIN -> mc.player.swingHand(Hand.MAIN_HAND);
         case OFF -> mc.player.swingHand(Hand.OFF_HAND);
         case PACKET -> mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.HandSwingC2SPacket(hand));
         case NONE -> { }
         case AUTO -> mc.player.swingHand(hand);
      }
   }
   @Override
   public String getPingText() {
      if ((Boolean)this.autoModeSetting.getValue()) {
         return this.searchingInventory ? "Mending" : "Idle";
      } else {
         return String.valueOf(this.countValue);
      }
   }

   @Override
   public String getDisplayInfo() {
      return this.getPingText();
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   private static boolean isExperienceBottleSilent(ItemStack stack) {
      return stack.isOf(Items.EXPERIENCE_BOTTLE);
   }

   private static boolean isExperienceBottleInventory(ItemStack stack) {
      return stack.isOf(Items.EXPERIENCE_BOTTLE);
   }

   private void throwExperienceIfReady(float value) {
      if (this.shouldThrowNow()) {
         this.sendThrowPacket(value, 88.0F);
      }
   }

   private boolean autoDisableVisibility(Boolean value) {
      return !(Boolean)this.autoModeSetting.getValue();
   }

   private boolean onlyBrokenVisibility(Boolean value) {
      return !(Boolean)this.autoModeSetting.getValue();
   }
}
