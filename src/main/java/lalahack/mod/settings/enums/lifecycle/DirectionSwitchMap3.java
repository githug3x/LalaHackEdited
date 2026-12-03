package lalahack.mod.settings.enums.lifecycle;

import net.minecraft.util.math.Direction;

// $VF: synthetic class
public class DirectionSwitchMap3 {
   public static final int[] intArray = new int[Direction.values().length];

   static {
      try {
         intArray[Direction.DOWN.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         intArray[Direction.UP.ordinal()] = 2;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[Direction.NORTH.ordinal()] = 3;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[Direction.SOUTH.ordinal()] = 4;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[Direction.WEST.ordinal()] = 5;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[Direction.EAST.ordinal()] = 6;
      } catch (NoSuchFieldError caught) {
      }
   }
}
