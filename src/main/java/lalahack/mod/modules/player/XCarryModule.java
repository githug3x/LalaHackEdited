package lalahack.mod.modules.player;

import bichi.event.system.Subscribe;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.registry.entry.RegistryEntry.Reference;
import net.minecraft.registry.Registries;
import net.minecraft.component.DataComponentTypes;
import lalahack.api.events.lifecycle.ClientTickEvent;
import lalahack.api.events.world.PacketSendEvent;
import lalahack.mod.gui.clickgui.ClickGuiScreen;
import lalahack.mod.modules.combat.AutoRegearModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.misc.game.KitItem;
import lalahack.util.misc.security.FeatureAccessGate;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public class XCarryModule extends Module {
   public static XCarryModule INSTANCE;
   private Screen previousScreen = null;
   public final Setting<Boolean> sorterSetting = this.addBoolean("Sorter", true);
   public final Setting<Integer> delaySetting = this.addNumber("Delay", 50, 0, 500);
   public final Setting<Boolean> useKitPositionSetting = this.addBoolean("UseKitPosition", false);
   public final Setting<String> stringSetting = new Setting<>("KitName", "default");
   public final Setting<Boolean> slot1Setting = this.addBoolean("Slot1", true);
   public final Setting<KitItem> slot1ItemSetting = this.addEnum("Slot1Item", KitItem.Crystal);
   public final Setting<Integer> slot1AmountSetting = this.addNumber("Slot1Amount", 4, 0, 10);
   public final Setting<Boolean> slot2Setting = this.addBoolean("Slot2", true);
   public final Setting<KitItem> slot2ItemSetting = this.addEnum("Slot2Item", KitItem.TurtlePotion);
   public final Setting<Integer> slot2AmountSetting = this.addNumber("Slot2Amount", 4, 0, 10);
   public final Setting<Boolean> slot3Setting = this.addBoolean("Slot3", true);
   public final Setting<KitItem> slot3ItemSetting = this.addEnum("Slot3Item", KitItem.Totem);
   public final Setting<Integer> slot3AmountSetting = this.addNumber("Slot3Amount", 2, 0, 10);
   public final Setting<Boolean> slot4Setting = this.addBoolean("Slot4", true);
   public final Setting<KitItem> slot4ItemSetting = this.addEnum("Slot4Item", KitItem.NetheriteHelmet);
   public final Setting<Integer> slot4AmountSetting = this.addNumber("Slot4Amount", 2, 0, 10);
   private final StopwatchTimer stopwatch = new StopwatchTimer();
   private final Map<Integer, Item> mapValue = new HashMap();
   private String label = "";

   public XCarryModule() {
      super("XCarry", "Stores items in crafting slots and auto-sorts inventory.", Category.PLAYER);
      INSTANCE = this;
      this.delaySetting.setParent(this.sorterSetting);
      this.useKitPositionSetting.setParent(this.sorterSetting);
      this.stringSetting.setParent(this.useKitPositionSetting);
      this.slot1ItemSetting.setParent(this.slot1Setting);
      this.slot1AmountSetting.setParent(this.slot1Setting);
      this.slot2ItemSetting.setParent(this.slot2Setting);
      this.slot2AmountSetting.setParent(this.slot2Setting);
      this.slot3ItemSetting.setParent(this.slot3Setting);
      this.slot3AmountSetting.setParent(this.slot3Setting);
      this.slot4ItemSetting.setParent(this.slot4Setting);
      this.slot4AmountSetting.setParent(this.slot4Setting);
   }

   @Override
   public void onEnable() {
      if (!FeatureAccessGate.isFeatureAllowed("xcarry")) {
         this.syncState();
      }
   }

   @Override
   public void onDisable() {
      this.previousScreen = null;
      this.mapValue.clear();
      this.label = "";
   }

   @Subscribe
   public void onClientTickEvent(ClientTickEvent event) {
      if (!isNotInGame()) {
         if (mc.currentScreen != null
            && !(mc.currentScreen instanceof GameMenuScreen)
            && !(mc.currentScreen instanceof ChatScreen)
            && !(mc.currentScreen instanceof ClickGuiScreen)) {
            this.previousScreen = mc.currentScreen;
         }

         if ((Boolean)this.sorterSetting.getValue()) {
            if (mc.player.currentScreenHandler == mc.player.playerScreenHandler) {
               if ((Boolean)this.useKitPositionSetting.getValue()) {
                  String text = (String)this.stringSetting.getValue();
                  if (!text.equals(this.label)) {
                     this.loadKitFromFile(text);
                     this.label = text;
                  }
               }

               if (this.stopwatch.hasElapsed((long)((Integer)this.delaySetting.getValue()).intValue()) && this.isSlotConfigValid()) {
                  this.stopwatch.reset();
               }
            }
         }
      }
   }

   @Subscribe
   public void onPacketSendEvent(PacketSendEvent event) {
      if (!isNotInGame()) {
         if (this.previousScreen instanceof InventoryScreen && event.getPacket() instanceof CloseHandledScreenC2SPacket) {
            event.cancel();
         }
      }
   }

   private void loadKitFromFile(String text) {
      this.mapValue.clear();
      if (text != null && !text.isEmpty()) {
         Path path = AutoRegearModule.resolveKitPath(text);
         if (path != null && Files.isRegularFile(path)) {
            String text2;
            try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(Files.newInputStream(path), StandardCharsets.UTF_8))) {
               while ((text2 = bufferedReader.readLine()) != null) {
                  text2 = text2.trim();
                  if (!text2.isEmpty()) {
                     String[] names = text2.split(":");
                     if (names.length >= 3) {
                        try {
                           int index = Integer.parseInt(names[0].trim());
                           if (index >= 0 && index < 36) {
                              String text3 = names[1].trim() + ":" + names[2].trim();
                              Identifier id = Identifier.of(text3);
                              Item item = Registries.ITEM.getEntry(id).<Item>map(net.minecraft.registry.entry.RegistryEntry.Reference::value).orElse(Items.AIR);
                              if (item != Items.AIR) {
                                 this.mapValue.put(index, item);
                              }
                           }
                        } catch (NumberFormatException numberFormatException) {
                        }
                     }
                  }
               }
            } catch (Exception cause) {
               cause.printStackTrace();
            }
         }
      }
   }

   private boolean isSlotConfigValid() {
      Setting[] value = new Setting[]{this.slot1Setting, this.slot2Setting, this.slot3Setting, this.slot4Setting};
      Setting[] value2 = new Setting[]{this.slot1ItemSetting, this.slot2ItemSetting, this.slot3ItemSetting, this.slot4ItemSetting};
      Setting[] value3 = new Setting[]{this.slot1AmountSetting, this.slot2AmountSetting, this.slot3AmountSetting, this.slot4AmountSetting};

      for (int i = 0; i < 4; i++) {
         if ((Boolean)value[i].getValue()) {
            int index = i + 1;
            KitItem kitItem = (KitItem)value2[i].getValue();
            int index2 = (Integer)value3[i].getValue();
            if (this.ensureKitItemCount(index, kitItem, index2)) {
               return true;
            }
         }
      }

      return false;
   }

   private boolean ensureKitItemCount(int slot, KitItem kitItem, int amount) {
      return switch (kitItem) {
         case Crystal -> this.ensureStackedItemInSlot(slot, Items.END_CRYSTAL, amount);
         case ExpBottle -> this.ensureStackedItemInSlot(slot, Items.EXPERIENCE_BOTTLE, amount);
         case Cobweb -> this.ensureStackedItemInSlot(slot, Items.COBWEB, amount);
         case Totem -> this.ensureResistancePotionInSlot(slot, amount);
         case TurtlePotion -> this.ensureTotemInSlot(slot, amount);
         case NetheriteHelmet -> this.ensureArmorInSlot(slot, Items.NETHERITE_HELMET, amount);
         case NetheriteChestplate -> this.ensureArmorInSlot(slot, Items.NETHERITE_CHESTPLATE, amount);
         case NetheriteLeggings -> this.ensureArmorInSlot(slot, Items.NETHERITE_LEGGINGS, amount);
         case NetheriteBoots -> this.ensureArmorInSlot(slot, Items.NETHERITE_BOOTS, amount);
         case ShulkerBox -> this.ensureShulkerBoxInSlot(slot, amount);
      };
   }
   private boolean findKitSlot(int index, Item item) {
      if ((Boolean)this.useKitPositionSetting.getValue() && !this.mapValue.isEmpty()) {
         for (Entry<Integer, Item> entry : this.mapValue.entrySet()) {
            if (entry.getValue() == item) {
               int index2 = this.toInventorySlotIndex((Integer)entry.getKey());
               if (index2 != -1 && mc.player.playerScreenHandler.getSlot(index2).getStack().isEmpty()) {
                  this.transferSlotStack(index, index2);
                  return true;
               }
            }
         }

         this.quickMoveSlot(index);
         return true;
      } else {
         this.quickMoveSlot(index);
         return true;
      }
   }

   private boolean ensureArmorInSlot(int index, Item item, int index2) {
      ItemStack stack = this.getSlotStack(index);
      int index3 = this.getArmorSlotIndex(item);
      if (index3 == -1) {
         return false;
      } else {
         if (index3 == 6) {
            int index4 = this.hasChestArmorEquipped();
            if (index4 == 0) {
               int index5 = this.findItemSlot(item);
               if (index5 != -1) {
                  this.moveSlotStack(index5, index3);
                  return true;
               }

               if (stack.isOf(item)) {
                  this.moveSlotStack(index, index3);
                  return true;
               }

               if (!stack.isEmpty()) {
                  this.quickMoveSlot(index);
                  return true;
               }

               return false;
            }
         } else {
            int index6 = this.countItemsInSlotRange(item, 5, 8);
            if (index6 == 0) {
               int index7 = this.findItemSlot(item);
               if (index7 != -1) {
                  this.moveSlotStack(index7, index3);
                  return true;
               }

               if (stack.isOf(item)) {
                  this.moveSlotStack(index, index3);
                  return true;
               }

               if (!stack.isEmpty()) {
                  this.quickMoveSlot(index);
                  return true;
               }

               return false;
            }
         }

         int index8 = this.countItemsInSlotRange(item, 9, 44);
         if (index2 == 0) {
            if (index8 > 0) {
               if (!stack.isEmpty() && !stack.isOf(item)) {
                  this.quickMoveSlot(index);
                  return true;
               }

               if (stack.isEmpty()) {
                  int index9 = this.findItemSlot(item);
                  if (index9 != -1) {
                     this.swapSlots(index9, index);
                     return true;
                  }
               }
            } else if (!stack.isEmpty() && !stack.isOf(item)) {
               this.quickMoveSlot(index);
               return true;
            }
         } else if (index8 < index2) {
            if (stack.isOf(item)) {
               return this.findKitSlot(index, item);
            }

            if (!stack.isEmpty()) {
               this.quickMoveSlot(index);
               return true;
            }
         } else if (index8 > index2) {
            if (!stack.isEmpty() && !stack.isOf(item)) {
               this.quickMoveSlot(index);
               return true;
            }

            if (stack.isEmpty()) {
               int index10 = this.findItemSlot(item);
               if (index10 != -1) {
                  this.swapSlots(index10, index);
                  return true;
               }
            }
         } else if (!stack.isEmpty() && !stack.isOf(item)) {
            this.quickMoveSlot(index);
            return true;
         }

         return false;
      }
   }

   private boolean isChestArmorItem(Item item) {
      return item == Items.LEATHER_CHESTPLATE
         || item == Items.CHAINMAIL_CHESTPLATE
         || item == Items.IRON_CHESTPLATE
         || item == Items.GOLDEN_CHESTPLATE
         || item == Items.DIAMOND_CHESTPLATE
         || item == Items.NETHERITE_CHESTPLATE
         || item == Items.ELYTRA;
   }

   private int hasChestArmorEquipped() {
      ItemStack stack = mc.player.playerScreenHandler.getSlot(6).getStack();
      return this.isChestArmorItem(stack.getItem()) ? 1 : 0;
   }

   private int getArmorSlotIndex(Item item) {
      if (item == Items.LEATHER_HELMET
         || item == Items.CHAINMAIL_HELMET
         || item == Items.IRON_HELMET
         || item == Items.GOLDEN_HELMET
         || item == Items.DIAMOND_HELMET
         || item == Items.NETHERITE_HELMET
         || item == Items.TURTLE_HELMET) {
         return 5;
      } else if (this.isChestArmorItem(item)) {
         return 6;
      } else if (item == Items.LEATHER_LEGGINGS
         || item == Items.CHAINMAIL_LEGGINGS
         || item == Items.IRON_LEGGINGS
         || item == Items.GOLDEN_LEGGINGS
         || item == Items.DIAMOND_LEGGINGS
         || item == Items.NETHERITE_LEGGINGS) {
         return 7;
      } else {
         return item != Items.LEATHER_BOOTS
               && item != Items.CHAINMAIL_BOOTS
               && item != Items.IRON_BOOTS
               && item != Items.GOLDEN_BOOTS
               && item != Items.DIAMOND_BOOTS
               && item != Items.NETHERITE_BOOTS
            ? -1
            : 8;
      }
   }

   private void moveSlotStack(int index, int index2) {
      int index3 = mc.player.playerScreenHandler.syncId;
      mc.interactionManager.clickSlot(index3, index, 0, SlotActionType.PICKUP, mc.player);
      mc.interactionManager.clickSlot(index3, index2, 0, SlotActionType.PICKUP, mc.player);
   }

   private boolean ensureStackedItemInSlot(int index, Item item, int index2) {
      int index3 = index2 * 64;
      int index4 = this.countItemInInventory(item);
      ItemStack stack = this.getSlotStack(index);
      if (index4 < index3) {
         if (stack.isOf(item)) {
            return this.findKitSlot(index, item);
         }

         if (!stack.isEmpty()) {
            this.quickMoveSlot(index);
            return true;
         }
      } else if (index4 > index3) {
         if (!stack.isEmpty() && !stack.isOf(item)) {
            this.quickMoveSlot(index);
            return true;
         }

         if (stack.isEmpty()) {
            int index5 = this.findPartialStackSlot(item, index4, index3);
            if (index5 != -1) {
               this.swapSlots(index5, index);
               return true;
            }
         } else if (stack.getCount() < stack.getMaxCount()) {
            int index6 = this.findStackSlotWithRoom(item, index4, index3, stack);
            if (index6 != -1) {
               this.swapSlotsWithTemp(index6, index);
               return true;
            }
         }
      } else if (!stack.isEmpty() && !stack.isOf(item)) {
         this.quickMoveSlot(index);
         return true;
      }

      return false;
   }

   private boolean ensureResistancePotionInSlot(int index, int index2) {
      int index3 = this.countResistancePotions();
      ItemStack stack = this.getSlotStack(index);
      boolean flag = this.isResistancePotion(stack);
      if (index3 < index2) {
         if (flag) {
            return this.findKitSlot(index, Items.POTION);
         }

         if (!stack.isEmpty()) {
            this.quickMoveSlot(index);
            return true;
         }
      } else if (index3 > index2) {
         if (!stack.isEmpty() && !flag) {
            this.quickMoveSlot(index);
            return true;
         }

         if (stack.isEmpty()) {
            int index4 = this.findResistancePotionSlot();
            if (index4 != -1) {
               this.swapSlots(index4, index);
               return true;
            }
         }
      } else if (!stack.isEmpty() && !flag) {
         this.quickMoveSlot(index);
         return true;
      }

      return false;
   }

   private boolean ensureTotemInSlot(int index, int index2) {
      int index3 = this.countItemsInSlotRange(Items.TOTEM_OF_UNDYING, 9, 44);
      ItemStack stack = this.getSlotStack(index);
      boolean flag = stack.isOf(Items.TOTEM_OF_UNDYING);
      if (index3 < index2) {
         if (flag) {
            return this.findKitSlot(index, Items.TOTEM_OF_UNDYING);
         }

         if (!stack.isEmpty()) {
            this.quickMoveSlot(index);
            return true;
         }
      } else if (index3 > index2) {
         if (!stack.isEmpty() && !flag) {
            this.quickMoveSlot(index);
            return true;
         }

         if (stack.isEmpty()) {
            int index4 = this.findItemSlot(Items.TOTEM_OF_UNDYING);
            if (index4 != -1) {
               this.swapSlots(index4, index);
               return true;
            }
         }
      } else if (!stack.isEmpty() && !flag) {
         this.quickMoveSlot(index);
         return true;
      }

      return false;
   }

   private boolean ensureShulkerBoxInSlot(int index, int index2) {
      int index3 = this.countShulkerBoxes();
      ItemStack stack = this.getSlotStack(index);
      boolean flag = this.isShulkerBoxItem(stack.getItem());
      if (index3 < index2) {
         if (flag) {
            return this.findKitSlot(index, stack.getItem());
         }

         if (!stack.isEmpty()) {
            this.quickMoveSlot(index);
            return true;
         }
      } else if (index3 > index2) {
         if (!stack.isEmpty() && !flag) {
            this.quickMoveSlot(index);
            return true;
         }

         if (stack.isEmpty()) {
            int index4 = this.findShulkerBoxSlot();
            if (index4 != -1) {
               this.swapSlots(index4, index);
               return true;
            }
         }
      } else if (!stack.isEmpty() && !flag) {
         this.quickMoveSlot(index);
         return true;
      }

      return false;
   }

   private int toInventorySlotIndex(int index) {
      if (index < 0 || index > 35) {
         return -1;
      } else {
         return index < 9 ? 36 + index : index;
      }
   }

   private void transferSlotStack(int index, int index2) {
      int index3 = mc.player.playerScreenHandler.syncId;
      mc.interactionManager.clickSlot(index3, index, 0, SlotActionType.PICKUP, mc.player);
      mc.interactionManager.clickSlot(index3, index2, 0, SlotActionType.PICKUP, mc.player);
   }

   private ItemStack getSlotStack(int index) {
      return mc.player.playerScreenHandler.getSlot(index).getStack();
   }

   private void quickMoveSlot(int index) {
      mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, index, 0, SlotActionType.QUICK_MOVE, mc.player);
   }

   private void swapSlots(int index, int index2) {
      int index3 = mc.player.playerScreenHandler.syncId;
      mc.interactionManager.clickSlot(index3, index, 0, SlotActionType.PICKUP, mc.player);
      mc.interactionManager.clickSlot(index3, index2, 0, SlotActionType.PICKUP, mc.player);
   }

   private void swapSlotsWithTemp(int index, int index2) {
      int index3 = mc.player.playerScreenHandler.syncId;
      mc.interactionManager.clickSlot(index3, index, 0, SlotActionType.PICKUP, mc.player);
      mc.interactionManager.clickSlot(index3, index2, 0, SlotActionType.PICKUP, mc.player);
      mc.interactionManager.clickSlot(index3, index, 0, SlotActionType.PICKUP, mc.player);
   }

   private int countItemInInventory(Item item) {
      int count = 0;

      for (int i = 9; i <= 44; i++) {
         ItemStack stack = mc.player.playerScreenHandler.getSlot(i).getStack();
         if (stack.isOf(item)) {
            count += stack.getCount();
         }
      }

      return count;
   }

   private int countItemsInSlotRange(Item item, int count, int count2) {
      int count3 = 0;

      for (int i = count; i <= count2; i++) {
         if (mc.player.playerScreenHandler.getSlot(i).getStack().isOf(item)) {
            count3++;
         }
      }

      return count3;
   }

   private int countResistancePotions() {
      int count = 0;

      for (int i = 9; i <= 44; i++) {
         if (this.isResistancePotion(mc.player.playerScreenHandler.getSlot(i).getStack())) {
            count++;
         }
      }

      return count;
   }

   private int countShulkerBoxes() {
      int count = 0;

      for (int i = 9; i <= 44; i++) {
         if (this.isShulkerBoxItem(mc.player.playerScreenHandler.getSlot(i).getStack().getItem())) {
            count++;
         }
      }

      return count;
   }

   private int findItemSlot(Item item) {

      for (int i = 9; i <= 44; i++) {
         if (mc.player.playerScreenHandler.getSlot(i).getStack().isOf(item)) {
            return i;
         }
      }

      return -1;
   }

   private int findResistancePotionSlot() {

      for (int i = 9; i <= 44; i++) {
         if (this.isResistancePotion(mc.player.playerScreenHandler.getSlot(i).getStack())) {
            return i;
         }
      }

      return -1;
   }

   private int findShulkerBoxSlot() {

      for (int i = 9; i <= 44; i++) {
         if (this.isShulkerBoxItem(mc.player.playerScreenHandler.getSlot(i).getStack().getItem())) {
            return i;
         }
      }

      return -1;
   }

   private int findPartialStackSlot(Item item, int index, int index2) {
      return this.findStackSlotWithRoom(item, index, index2, null);
   }

   private int findStackSlotWithRoom(Item item, int count, int count2, ItemStack stack) {
      int count3 = -1;
      int count4 = -1;

      for (int i = 9; i <= 44; i++) {
         ItemStack stack2 = mc.player.playerScreenHandler.getSlot(i).getStack();
         if (stack2.isOf(item) && this.isStackCompatible(stack2, stack) && count - stack2.getCount() >= count2 && stack2.getCount() > count4) {
            count4 = stack2.getCount();
            count3 = i;
         }
      }

      return count3;
   }

   private boolean isStackCompatible(ItemStack stack, ItemStack stack2) {
      return stack2 == null || stack2.isEmpty() || ItemStack.areItemsAndComponentsEqual(stack, stack2);
   }

   private boolean isResistancePotion(ItemStack stack) {
      if (stack.isEmpty()) {
         return false;
      } else if (!stack.isOf(Items.POTION) && !stack.isOf(Items.SPLASH_POTION) && !stack.isOf(Items.LINGERING_POTION)) {
         return false;
      } else {
         PotionContentsComponent potionContentsComponent = (PotionContentsComponent)stack.get(DataComponentTypes.POTION_CONTENTS);
         if (potionContentsComponent == null) {
            return false;
         } else {
            for (StatusEffectInstance statusEffectInstance : potionContentsComponent.getEffects()) {
               if (statusEffectInstance.getEffectType() == StatusEffects.RESISTANCE || statusEffectInstance.getEffectType().value() == StatusEffects.RESISTANCE.value()) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   private boolean isShulkerBoxItem(Item item) {
      if (item instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock) {
         return true;
      }

      return false;
   }
}
