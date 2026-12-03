package lalahack.util.entity.inventory;

import net.minecraft.entity.EquipmentSlot;

// $VF: synthetic class
public class EquipmentSlotSwitchMap {
   public static final int[] intArray = new int[EquipmentSlot.values().length];

   static {
      try {
         intArray[EquipmentSlot.HEAD.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         intArray[EquipmentSlot.CHEST.ordinal()] = 2;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[EquipmentSlot.LEGS.ordinal()] = 3;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[EquipmentSlot.FEET.ordinal()] = 4;
      } catch (NoSuchFieldError caught) {
      }
   }
}
