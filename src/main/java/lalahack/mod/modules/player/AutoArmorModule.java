package lalahack.mod.modules.player;

import bichi.event.system.Subscribe;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.util.Hand;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.text.Text;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.DataComponentTypes;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.render.Render2DEvent;
import lalahack.mod.modules.movement.ElytraFlyModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.general.SwapMode_0780;
import lalahack.mod.settings.enums.player.EnchantKind;
import lalahack.mod.settings.enums.player.EnchantKind2;
import lalahack.mod.settings.enums.player.EnchantKind2_1015;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.mod.settings.enums.ui.Keybind;
import lalahack.util.domain.common.game_state.ArmorSwapTask;
import lalahack.util.entity.inventory.EnchantmentUtil;
import lalahack.util.entity.inventory.EquipmentSlotSwitchMap;
import lalahack.util.entity.inventory.OffhandSwapMode;
import lalahack.util.entity.world.PlaceContext;
import lalahack.util.network.MessageTarget;
import lalahack.util.types.enums.SwitchMode;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public class AutoArmorModule extends Module {
   public static AutoArmorModule INSTANCE;
   public final Setting<EnchantKind2_1015> headSetting = this.addEnum("Head", EnchantKind2_1015.PROTECTION);
   public final Setting<EnchantKind2_1015> bodySetting = this.addEnum("Body", EnchantKind2_1015.PROTECTION);
   public final Setting<EnchantKind2_1015> tightsSetting = this.addEnum("Tights", EnchantKind2_1015.BLAST);
   public final Setting<EnchantKind> feet;
   public final Setting<Boolean> ignoreCurse;
   public final Setting<Boolean> noMove;
   public final Setting<Integer> delay;
   public final Setting<Boolean> autoElytra;
   public final Setting<OffhandSwapMode> hotbarSwap;
   public final Setting<SwapMode_0780> inventorySwap;
   public final Setting<Boolean> antiBroken;
   public final Setting<Double> threshold;
   public final Setting<Double> safeRange;
   public final Setting<Boolean> switchArmor;
   public final Setting<MessageTarget> notifyMode;
   public final Setting<Double> hudX;
   public final Setting<Double> hudY;
   public final Setting<Boolean> autoSwitch;
   public final Setting<PlaceContext> armorSwitchMode;
   public final Setting<Double> enemySwordRange;
   public final Setting<Keybind> switchArmorKey;
   public final Setting<Boolean> switchHead;
   public final Setting<Boolean> switchChest;
   public final Setting<Boolean> switchLegs;
   public final Setting<Boolean> switchFeet;
   public final Setting<Integer> switchDelay;
   private final Deque<ArmorSwapTask> deque;
   private final StopwatchTimer stopwatch;
   private int countValue;
   private int switchCooldownTicks;
   private boolean flagValue;
   private EnchantKind2 announcedEnchant;
   private EnchantKind2 previousEnchant;
   private EnchantKind2 currentEnchant;

   public AutoArmorModule() {
      super("AutoArmor", "Automatically equips the best armor, switches protection sets, and prevents broken armor.", Category.PLAYER);
      this.feet = this.addEnum("Feet", EnchantKind.BLAST);
      this.ignoreCurse = this.addBoolean("IgnoreCurse", true);
      this.noMove = this.addBoolean("NoMove", false);
      this.delay = this.addNumber("Delay", 1, 0, 10);
      this.autoElytra = this.addBoolean("AutoElytra", true);
      this.hotbarSwap = this.addEnum("HotbarSwap", OffhandSwapMode.SWAP);
      this.inventorySwap = this.addEnum("InventorySwap", SwapMode_0780.CLICK_SLOT);
      this.antiBroken = this.addBoolean("AntiBroken", false);
      this.threshold = this.addNumber("Threshold", 5.0, 1.0, 10.0, 1.0);
      this.safeRange = this.addNumber("SafeRange", 20.0, 1.0, 20.0, 0.5);
      this.switchArmor = this.addBoolean("SwitchArmor", false);
      this.notifyMode = this.addEnum("NotifyMode", MessageTarget.HUD);
      this.hudX = this.addNumber("HudX", 50.0, 0.0, 100.0, 0.1);
      this.hudY = this.addNumber("HudY", 85.0, 0.0, 100.0, 0.1);
      this.autoSwitch = this.addBoolean("AutoSwitch", false);
      this.armorSwitchMode = this.addEnum("SwitchMode", PlaceContext.ITEM);
      this.enemySwordRange = this.addNumber("EnemySwordRange", 10.0, 1.0, 20.0, 0.1);
      this.switchArmorKey = this.addKeybind("SwitchArmorKey", Keybind.createKeybind());
      this.switchHead = this.addBoolean("SwitchHead", true);
      this.switchChest = this.addBoolean("SwitchChest", true);
      this.switchLegs = this.addBoolean("SwitchLegs", true);
      this.switchFeet = this.addBoolean("SwitchFeet", true);
      this.switchDelay = this.addNumber("SwitchDelay", 1, 0, 5);
      this.deque = new ArrayDeque<>();
      this.stopwatch = new StopwatchTimer();
      this.announcedEnchant = EnchantKind2.NONE;
      this.previousEnchant = EnchantKind2.NONE;
      this.currentEnchant = EnchantKind2.NONE;
      INSTANCE = this;
      this.threshold.setParent(this.antiBroken);
      this.safeRange.setParent(this.antiBroken);
      this.notifyMode.setParent(this.switchArmor);
      this.hudX.setParent(this.switchArmor);
      this.hudY.setParent(this.switchArmor);
      this.autoSwitch.setParent(this.switchArmor);
      this.armorSwitchMode.setParent(this.switchArmor);
      this.enemySwordRange.setParent(this.switchArmor);
      this.switchArmorKey.setParent(this.switchArmor);
      this.switchHead.setParent(this.switchArmor);
      this.switchChest.setParent(this.switchArmor);
      this.switchLegs.setParent(this.switchArmor);
      this.switchFeet.setParent(this.switchArmor);
      this.switchDelay.setParent(this.switchArmor);
      this.hudX.setVisibility(this::hudXVisibility);
      this.hudY.setVisibility(this::hudYVisibility);
      this.armorSwitchMode.setVisibility(this::switchModeVisibility);
      this.enemySwordRange.setVisibility(this::enemySwordRangeVisibility);
      this.switchArmorKey.setVisibility(this::switchArmorKeyVisibility);
   }

   @Override
   public void onDisable() {
      this.deque.clear();
      this.countValue = 0;
      this.switchCooldownTicks = 0;
      this.flagValue = false;
      this.announcedEnchant = EnchantKind2.NONE;
      this.previousEnchant = EnchantKind2.NONE;
      this.currentEnchant = EnchantKind2.NONE;
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (!isNotInGame()) {
         if ((Boolean)this.antiBroken.getValue() && this.isInventoryUsable() && this.isInventoryOpen() && this.hasBrokenArmor()) {
            this.countValue = (Integer)this.delay.getValue();
         } else {
            if ((Boolean)this.switchArmor.getValue()) {
               this.currentEnchant = this.getPreferredEnchant();
               this.tickOpen();
            } else {
               this.flagValue = false;
            }

            if (this.shouldUseElytra() || mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
               this.deque.removeIf(AutoArmorModule::isChestSwapTask);
            }

            if (!this.deque.isEmpty()) {
               this.tickSwapTask();
            } else if (this.isInventoryUsable() && this.isInventoryOpen()) {
               if (!(Boolean)this.noMove.getValue() || !this.isMoving()) {
                  if (this.countValue-- <= 0) {
                     this.countValue = (Integer)this.delay.getValue();
                     this.tickElytra();
                  }
               }
            }
         }
      }
   }

   private boolean hasBrokenArmor() {
      for (EquipmentSlot slotType : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         ItemStack stack = mc.player.getEquippedStack(slotType);
         if (this.isNearlyBroken(stack) && this.getArmorScore(slotType) <= 1 && this.isInDanger()) {
            int index = this.findAnyArmorSlot();
            if (index == -1) {
               if (this.stopwatch.hasElapsed(2500L)) {
                  this.sendError("AntiBroken Failed.Inventory Fully\uff01\uff01\uff01");
                  this.stopwatch.reset();
               }

               return false;
            }

            int index2 = getArmorSlotIndex(slotType);
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, index2, 0, SlotActionType.QUICK_MOVE, mc.player);
            String text = stack.getName().getString();
            this.sendError("Take Off " + text + " to void broken\uff01");
            return true;
         }
      }

      return false;
   }

   private int getArmorScore(EquipmentSlot slotType) {
      int count = 0;
      ItemStack stack = mc.player.getEquippedStack(slotType);
      if (!stack.isEmpty() && this.isBetterThanEquipped(stack, slotType)) {
         count++;
      }

      for (int i = 0; i < 36; i++) {
         ItemStack stack2 = mc.player.getInventory().getStack(i);
         if (!stack2.isEmpty() && this.isBetterThanEquipped(stack2, slotType)) {
            count++;
         }
      }

      return count;
   }

   private boolean isNearlyBroken(ItemStack stack) {
      if (!stack.isEmpty() && stack.isDamageable()) {
         int index = stack.getMaxDamage();
         int index2 = stack.getDamage();
         int index3 = Math.round((float)(index - index2) * 100.0F / (float)index);
         return index3 <= ((Double)this.threshold.getValue()).intValue();
      } else {
         return false;
      }
   }

   private boolean isInDanger() {
      if (mc.world != null && mc.player != null) {
         double value = (Double)this.safeRange.getValue() * (Double)this.safeRange.getValue();

         for (PlayerEntity player : mc.world.getPlayers()) {
            if (player != mc.player
               && player.isAlive()
               && !player.isSpectator()
               && !player.isCreative()
               && (lalahack.LaLaHack.friendManager == null || !lalahack.LaLaHack.friendManager.isFriend(player))
               && mc.player.squaredDistanceTo(player) <= value) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private int findAnyArmorSlot() {
      for (int i = 0; i < 36; i++) {
         if (mc.player.getInventory().getStack(i).isEmpty()) {
            return i;
         }
      }

      return -1;
   }

   private void sendError(String text) {
      if (mc.player != null) {
         mc.player.sendMessage(Text.literal("\u00a7c" + text), false);
      }
   }

   @Override
   public void onRender2D(Render2DEvent event) {
      if ((Boolean)this.switchArmor.getValue() && this.notifyMode.getValue() == MessageTarget.HUD && this.currentEnchant != EnchantKind2.NONE) {
         String text = "Armor: " + (this.currentEnchant == EnchantKind2.PROTECTION ? "Protection" : "Blast Protection");
         int index = this.currentEnchant == EnchantKind2.PROTECTION ? -11141291 : -43691;
         int index2 = mc.textRenderer.getWidth(text);
         int index3 = mc.getWindow().getScaledWidth();
         int index4 = mc.getWindow().getScaledHeight();
         int index5 = (int)((double)index3 * ((Double)this.hudX.getValue() / 100.0)) - index2 / 2;
         int index6 = (int)((double)index4 * ((Double)this.hudY.getValue() / 100.0));
         index5 = Math.max(0, Math.min(index5, index3 - index2));
         index6 = Math.max(0, Math.min(index6, index4 - 9));
         event.getContext().drawText(mc.textRenderer, text, index5, index6, index, true);
      }
   }

   private void tickOpen() {
      if ((Boolean)this.autoSwitch.getValue()) {
         this.tickQueue();
      } else if (mc.currentScreen == null && !((Keybind)this.switchArmorKey.getValue()).isUnbound()) {
         boolean flag = ((Keybind)this.switchArmorKey.getValue()).isPressed();
         if (flag && !this.flagValue) {
            this.queueSwap(null);
         }

         this.flagValue = flag;
      } else {
         this.flagValue = false;
      }
   }

   private void tickQueue() {
      if (this.deque.isEmpty() && this.isInventoryOpen()) {
         EnchantKind2 enchantKind24 = EnchantKind2.BLAST_PROTECTION;
         if (this.armorSwitchMode.getValue() == PlaceContext.ITEM) {
            if (this.isHoldingSword() || this.isUsingItemInDanger()) {
               enchantKind24 = EnchantKind2.PROTECTION;
            }
         } else if (this.isSuffocating()) {
            enchantKind24 = EnchantKind2.PROTECTION;
         }

         if (enchantKind24 != this.previousEnchant) {
            if (this.getPreferredEnchant() == enchantKind24) {
               this.previousEnchant = enchantKind24;
            } else {
               this.previousEnchant = enchantKind24;
               this.queueSwap(enchantKind24);
            }
         }
      }
   }

   private void queueSwap(EnchantKind2 enchantKind24) {
      if (this.isInventoryOpen()) {
         this.deque.clear();
         EnchantKind2 enchantKind25 = enchantKind24 != null
            ? enchantKind24
            : (this.getPreferredEnchant() == EnchantKind2.BLAST_PROTECTION ? EnchantKind2.PROTECTION : EnchantKind2.BLAST_PROTECTION);
         this.tryEquip(EquipmentSlot.HEAD, enchantKind25, (Boolean)this.switchHead.getValue());
         this.tryEquip(EquipmentSlot.CHEST, enchantKind25, (Boolean)this.switchChest.getValue());
         this.tryEquip(EquipmentSlot.LEGS, enchantKind25, (Boolean)this.switchLegs.getValue());
         this.tryEquip(EquipmentSlot.FEET, enchantKind25, (Boolean)this.switchFeet.getValue());
         if (!this.deque.isEmpty()) {
            this.announcedEnchant = enchantKind25;
            this.switchCooldownTicks = 0;
            this.convertEnchantKind(enchantKind25);
         }
      }
   }

   private void tickSwapTask() {
      if (this.isInventoryOpen()) {
         if (this.switchCooldownTicks-- <= 0) {
            ArmorSwapTask armorSwapTask = (ArmorSwapTask)this.deque.pollFirst();
            if (armorSwapTask != null) {
               this.swapToSlot(armorSwapTask.getCountValue(), armorSwapTask.getEquipmentSlot());
               this.switchCooldownTicks = (Integer)this.switchDelay.getValue();
               if (this.deque.isEmpty() && this.notifyMode.getValue() == MessageTarget.CHAT) {
                  mc.player.sendMessage(Text.literal("[AutoArmor] Switched to " + getEnchantName(this.announcedEnchant)), false);
               }
            }
         }
      }
   }

   private void tryEquip(EquipmentSlot slotType, EnchantKind2 enchantKind24, boolean flag) {
      if (flag && (slotType != EquipmentSlot.CHEST || !this.shouldUseElytra())) {
         ItemStack stack = mc.player.getEquippedStack(slotType);
         if (!stack.isOf(Items.ELYTRA) && matchesSlot(stack, slotType)) {
            if (this.getProtectionKind(stack) != enchantKind24) {
               int count = -1;
               int count2 = -2147483648;

               for (int i = 0; i < 36; i++) {
                  ItemStack stack2 = mc.player.getInventory().getStack(i);
                  if (!stack2.isOf(Items.ELYTRA)
                     && matchesSlot(stack2, slotType)
                     && this.getProtectionKind(stack2) == enchantKind24
                     && !this.isCursed(stack2)
                     && (!(Boolean)this.antiBroken.getValue() || this.getArmorScore(slotType) > 1 || !this.isNearlyBroken(stack2) || !this.isInDanger())) {
                     int index = this.getEquipSlot(stack2);
                     if (index > count2) {
                        count = i;
                     }
                  }
               }

               if (count != -1) {
                  this.deque.addLast(new ArmorSwapTask(slotType, count));
               }
            }
         }
      }
   }

   private void convertEnchantKind(EnchantKind2 enchantKind24) {
      EnchantKind2_1015 enchantKind2_1015 = enchantKind24 == EnchantKind2.BLAST_PROTECTION ? EnchantKind2_1015.BLAST : EnchantKind2_1015.PROTECTION;
      if ((Boolean)this.switchHead.getValue()) {
         this.headSetting.setValue(enchantKind2_1015);
      }

      if ((Boolean)this.switchChest.getValue()) {
         this.bodySetting.setValue(enchantKind2_1015);
      }

      if ((Boolean)this.switchLegs.getValue()) {
         this.tightsSetting.setValue(enchantKind2_1015);
      }

      if ((Boolean)this.switchFeet.getValue()) {
         this.feet.setValue(EnchantKind.PROTECTION);
      }
   }

   private void tickElytra() {
      if (this.shouldUseElytra()) {
         int index = this.findElytraSlot();
         if (index != -1 && !isUsableElytra(mc.player.getEquippedStack(EquipmentSlot.CHEST))) {
            this.swapToSlot(index, EquipmentSlot.CHEST);
            return;
         }
      }

      for (EquipmentSlot slotType : new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD}) {
         ItemStack stack = mc.player.getEquippedStack(slotType);
         if (slotType != EquipmentSlot.CHEST || !this.shouldUseElytra() && (!this.isElytraFlying() || !stack.isOf(Items.ELYTRA))) {
            int index2 = this.getArmorPriority(stack);
            int count = -1;
            int index3 = index2;

            for (int i = 0; i < 36; i++) {
               ItemStack stack2 = mc.player.getInventory().getStack(i);
               if (this.isBetterThanEquipped(stack2, slotType)
                  && !this.isCursed(stack2)
                  && (!(Boolean)this.antiBroken.getValue() || this.getArmorScore(slotType) > 1 || !this.isNearlyBroken(stack2) || !this.isInDanger())) {
                  int index4 = this.getArmorPriority(stack2);
                  if (index4 > index3) {
                     count = i;
                  }
               }
            }

            if (count != -1) {
               this.swapToSlot(count, slotType);
               return;
            }
         }
      }
   }

   private int findElytraSlot() {
      for (int i = 0; i < 36; i++) {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (stack.isOf(Items.ELYTRA) && isUsableElytra(stack)) {
            return i;
         }
      }

      return -1;
   }

   private void swapToSlot(int index, EquipmentSlot slotType) {
      if (index >= 0 && index < 36 && this.isInventoryOpen()) {
         int index2 = getArmorSlotIndex(slotType);
         if (index2 >= 0) {
            if (index < 9) {
               if (this.hotbarSwap.getValue() == OffhandSwapMode.SWAP) {
                  mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, index2, index, SlotActionType.SWAP, mc.player);
               } else {
                  this.swapWithHotbar(index);
               }
            } else {
               if (this.inventorySwap.getValue() == SwapMode_0780.CLICK_SLOT) {
                  mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, index, 0, SlotActionType.PICKUP, mc.player);
                  mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, index2, 0, SlotActionType.PICKUP, mc.player);
                  mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, index, 0, SlotActionType.PICKUP, mc.player);
               } else {
                  int index3 = mc.player.getInventory().getSelectedSlot();
                  mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, index, index3, SlotActionType.SWAP, mc.player);

                  try {
                     mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                  } finally {
                     mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, index, index3, SlotActionType.SWAP, mc.player);
                  }
               }
            }
         }
      }
   }

   private void swapWithHotbar(int index) {
      int index2 = mc.player.getInventory().getSelectedSlot();
      mc.player.getInventory().setSelectedSlot(index);
      mc.interactionManager.syncSelectedSlot();

      try {
         mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
      } finally {
         mc.player.getInventory().setSelectedSlot(index2);
         mc.interactionManager.syncSelectedSlot();
      }
   }

   private int getArmorPriority(ItemStack stack) {
      if (stack.isEmpty()) {
         return -1;
      } else if (this.isCursed(stack)) {
         return -2147483648;
      } else if (!stack.isOf(Items.ELYTRA)) {
         EquippableComponent equippableComponent = (EquippableComponent)stack.get(DataComponentTypes.EQUIPPABLE);
         if (equippableComponent != null && isArmorSlot(equippableComponent.slot())) {
            int index = this.getSlotEnchant(equippableComponent.slot()) == EnchantKind2_1015.PROTECTION ? 2 : 1;
            int index2 = this.getSlotEnchant(equippableComponent.slot()) == EnchantKind2_1015.BLAST ? 2 : 1;
            return getArmorPoints(stack, equippableComponent.slot())
               + EnchantmentUtil.getEnchantLevel(Enchantments.PROTECTION, stack) * index
               + EnchantmentUtil.getEnchantLevel(Enchantments.BLAST_PROTECTION, stack) * index2;
         } else {
            return 0;
         }
      } else {
         return isUsableElytra(stack) && this.shouldUseElytra() ? 1 : 0;
      }
   }

   private int getEquipSlot(ItemStack stack) {
      EquippableComponent equippableComponent = (EquippableComponent)stack.get(DataComponentTypes.EQUIPPABLE);
      return equippableComponent != null && isArmorSlot(equippableComponent.slot())
         ? getArmorPoints(stack, equippableComponent.slot())
            + EnchantmentUtil.getEnchantLevel(Enchantments.PROTECTION, stack)
            + EnchantmentUtil.getEnchantLevel(Enchantments.BLAST_PROTECTION, stack)
         : 0;
   }

   private EnchantKind2 getProtectionKind(ItemStack stack) {
      int index = EnchantmentUtil.getEnchantLevel(Enchantments.PROTECTION, stack);
      int index2 = EnchantmentUtil.getEnchantLevel(Enchantments.BLAST_PROTECTION, stack);
      if (index2 > index) {
         return EnchantKind2.BLAST_PROTECTION;
      } else if (index > 0) {
         return EnchantKind2.PROTECTION;
      } else {
         return index2 > 0 ? EnchantKind2.BLAST_PROTECTION : EnchantKind2.NONE;
      }
   }

   private EnchantKind2 getPreferredEnchant() {
      int count = 0;
      int count2 = 0;
      if ((Boolean)this.switchHead.getValue()) {
         EnchantKind2 enchantKind24 = this.getProtectionKind(mc.player.getEquippedStack(EquipmentSlot.HEAD));
         if (enchantKind24 == EnchantKind2.PROTECTION) {
            count++;
         } else if (enchantKind24 == EnchantKind2.BLAST_PROTECTION) {
            count2++;
         }
      }

      if ((Boolean)this.switchChest.getValue()) {
         EnchantKind2 enchantKind25 = this.getProtectionKind(mc.player.getEquippedStack(EquipmentSlot.CHEST));
         if (enchantKind25 == EnchantKind2.PROTECTION) {
            count++;
         } else if (enchantKind25 == EnchantKind2.BLAST_PROTECTION) {
            count2++;
         }
      }

      if ((Boolean)this.switchLegs.getValue()) {
         EnchantKind2 enchantKind26 = this.getProtectionKind(mc.player.getEquippedStack(EquipmentSlot.LEGS));
         if (enchantKind26 == EnchantKind2.PROTECTION) {
            count++;
         } else if (enchantKind26 == EnchantKind2.BLAST_PROTECTION) {
            count2++;
         }
      }

      if ((Boolean)this.switchFeet.getValue()) {
         EnchantKind2 enchantKind27 = this.getProtectionKind(mc.player.getEquippedStack(EquipmentSlot.FEET));
         if (enchantKind27 == EnchantKind2.PROTECTION) {
            count++;
         } else if (enchantKind27 == EnchantKind2.BLAST_PROTECTION) {
            count2++;
         }
      }

      return count2 > count ? EnchantKind2.BLAST_PROTECTION : EnchantKind2.PROTECTION;
   }

   private boolean isBetterThanEquipped(ItemStack stack, EquipmentSlot slotType) {
      return !stack.isOf(Items.ELYTRA) ? matchesSlot(stack, slotType) : slotType == EquipmentSlot.CHEST && this.shouldUseElytra() && isUsableElytra(stack);
   }

   private boolean isCursed(ItemStack stack) {
      return (Boolean)this.ignoreCurse.getValue() && EnchantmentUtil.hasEnchantmentOnStack(Enchantments.BINDING_CURSE, stack);
   }

   private EnchantKind2_1015 getSlotEnchant(EquipmentSlot slotType) {
      return switch (EquipmentSlotSwitchMap.intArray[slotType.ordinal()]) {
         case 1 -> (EnchantKind2_1015)this.headSetting.getValue();
         case 2 -> (EnchantKind2_1015)this.bodySetting.getValue();
         case 3 -> (EnchantKind2_1015)this.tightsSetting.getValue();
         case 4 -> this.feet.getValue() == EnchantKind.PROTECTION ? EnchantKind2_1015.PROTECTION : EnchantKind2_1015.BLAST;
         default -> EnchantKind2_1015.PROTECTION;
      };
   }

   private static boolean matchesSlot(ItemStack stack, EquipmentSlot slotType) {
      EquippableComponent equippableComponent = (EquippableComponent)stack.get(DataComponentTypes.EQUIPPABLE);
      return equippableComponent != null && equippableComponent.slot() == slotType && isArmorSlot(slotType);
   }

   private static boolean isArmorSlot(EquipmentSlot slotType) {
      return slotType == EquipmentSlot.HEAD || slotType == EquipmentSlot.CHEST || slotType == EquipmentSlot.LEGS || slotType == EquipmentSlot.FEET;
   }

   private static int getArmorPoints(ItemStack stack, EquipmentSlot slotType) {
      AttributeModifiersComponent attributeModifiersComponent = (AttributeModifiersComponent)stack.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
      return (int)Math.round(attributeModifiersComponent.applyOperations(EntityAttributes.ARMOR, 0.0, slotType));
   }

   private static boolean isUsableElytra(ItemStack stack) {
      return stack.isOf(Items.ELYTRA) && (!stack.isDamageable() || stack.getDamage() < stack.getMaxDamage() - 1);
   }

   private boolean isHoldingSword() {
      ItemStack stack = mc.player.getMainHandStack();
      return stack.isIn(ItemTags.SWORDS)
         || stack.isIn(ItemTags.AXES)
         || stack.isOf(Items.MACE)
         || stack.isOf(Items.TRIDENT);
   }

   private boolean isUsingItemInDanger() {
      if (!mc.player.isUsingItem()) {
         return false;
      } else {
         double value = (Double)this.enemySwordRange.getValue() * (Double)this.enemySwordRange.getValue();

         for (PlayerEntity player : mc.world.getPlayers()) {
            if (player != mc.player
               && player.isAlive()
               && !lalahack.LaLaHack.friendManager.isFriend(player)
               && !(mc.player.squaredDistanceTo(player) > value)
               && (player.getMainHandStack().isIn(ItemTags.SWORDS) || player.getOffHandStack().isIn(ItemTags.SWORDS))) {
               return true;
            }
         }

         return false;
      }
   }

   private boolean shouldUseElytra() {
      ElytraFlyModule elytraFlyModule = ElytraFlyModule.getElytraFlyModule();
      return (Boolean)this.autoElytra.getValue() && elytraFlyModule != null && elytraFlyModule.isEnabled();
   }

   private boolean isElytraFlying() {
      ElytraFlyModule elytraFlyModule = ElytraFlyModule.getElytraFlyModule();
      return elytraFlyModule != null && elytraFlyModule.isEnabled();
   }

   private boolean isSuffocating() {
      return mc.world.getBlockCollisions(mc.player, mc.player.getBoundingBox().contract(1.0E-7)).iterator().hasNext();
   }

   private boolean isInventoryOpen() {
      return mc.player.currentScreenHandler == mc.player.playerScreenHandler;
   }

   private boolean isInventoryUsable() {
      return mc.currentScreen == null
         || mc.currentScreen instanceof OptionsScreen
         || mc.currentScreen instanceof ChatScreen
         || mc.currentScreen instanceof InventoryScreen
         || mc.currentScreen instanceof GameMenuScreen;
   }

   private boolean isMoving() {
      return mc.player.getVelocity().horizontalLengthSquared() > 1.0E-6;
   }

   private static int getArmorSlotIndex(EquipmentSlot slotType) {
      return switch (EquipmentSlotSwitchMap.intArray[slotType.ordinal()]) {
         case 1 -> 5;
         case 2 -> 6;
         case 3 -> 7;
         case 4 -> 8;
         default -> -1;
      };
   }

   private static String getEnchantName(EnchantKind2 enchantKind24) {
      return enchantKind24 == EnchantKind2.BLAST_PROTECTION ? "Blast Protection" : "Protection";
   }

   @Override
   public String getPingText() {
      return this.switchArmor.getValue() && this.currentEnchant != EnchantKind2.NONE ? getEnchantName(this.currentEnchant) : null;
   }

   private static boolean isChestSwapTask(ArmorSwapTask armorSwapTask) {
      return armorSwapTask.getEquipmentSlot() == EquipmentSlot.CHEST;
   }

   private boolean switchArmorKeyVisibility(Keybind keybind) {
      return !(Boolean)this.autoSwitch.getValue();
   }

   private boolean enemySwordRangeVisibility(Double value) {
      return (Boolean)this.autoSwitch.getValue() && this.armorSwitchMode.getValue() == PlaceContext.ITEM;
   }

   private boolean switchModeVisibility(PlaceContext placeContext) {
      return (Boolean)this.autoSwitch.getValue();
   }

   private boolean hudYVisibility(Double value) {
      return this.notifyMode.getValue() == MessageTarget.HUD;
   }

   private boolean hudXVisibility(Double value) {
      return this.notifyMode.getValue() == MessageTarget.HUD;
   }
}
