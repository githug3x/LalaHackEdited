package lalahack.util.entity.inventory;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import lalahack.api.runtime.Globals;

public final class EnchantmentUtil implements Globals {
   private EnchantmentUtil() {
      throw new IllegalArgumentException();
   }

   public static int getEnchantLevel(RegistryKey registryKey, ItemStack stack) {
      if (stack.isEmpty()) {
         return 0;
      } else {
         for (Object2IntMap.Entry entry : stack.getEnchantments().getEnchantmentEntries()) {
            if (((RegistryEntry)entry.getKey()).matchesKey(registryKey)) {
               return entry.getIntValue();
            }
         }

         return 0;
      }
   }

   public static int getEnchantLevel(RegistryKey registryKey, EquipmentSlot slotType, LivingEntity entity) {
      return getEnchantLevel(registryKey, entity.getEquippedStack(slotType));
   }

   public static int getEquipmentEnchantLevel(RegistryKey registryKey, EquipmentSlot slotType) {
      return getEnchantLevel(registryKey, slotType, mc.player);
   }

   public static boolean hasEnchantmentOnStack(RegistryKey registryKey, ItemStack stack) {
      return getEnchantLevel(registryKey, stack) > 0;
   }

   public static boolean hasEquipmentEnchantment(RegistryKey registryKey, EquipmentSlot slotType, LivingEntity entity) {
      return getEnchantLevel(registryKey, slotType, entity) > 0;
   }

   public static boolean hasEquippedEnchantment(RegistryKey registryKey, EquipmentSlot slotType) {
      return getEquipmentEnchantLevel(registryKey, slotType) > 0;
   }
}
