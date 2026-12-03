package lalahack.util.types.enums;

import lalahack.mod.settings.enums.ui.Category;

// $VF: synthetic class
public class CategorySwitchMap {
   public static final int[] intArray = new int[Category.values().length];

   static {
      try {
         intArray[Category.COMBAT.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         intArray[Category.MOVEMENT.ordinal()] = 2;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[Category.RENDER.ordinal()] = 3;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[Category.PLAYER.ordinal()] = 4;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[Category.MISC.ordinal()] = 5;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[Category.CLIENT.ordinal()] = 6;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[Category.HUD.ordinal()] = 7;
      } catch (NoSuchFieldError caught) {
      }
   }
}
