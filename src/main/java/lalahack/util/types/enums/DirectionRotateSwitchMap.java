package lalahack.util.types.enums;

import net.minecraft.util.math.Direction;
import lalahack.util.domain.common.game_state.RotateMode;

// $VF: synthetic class
public class DirectionRotateSwitchMap {
   public static final int[] intArray;
   public static final int[] rotateModeSwitchIds = new int[RotateMode.values().length];

   static {
      try {
         rotateModeSwitchIds[RotateMode.NONE.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         rotateModeSwitchIds[RotateMode.SMOOTH.ordinal()] = 2;
      } catch (NoSuchFieldError caught) {
      }

      try {
         rotateModeSwitchIds[RotateMode.ONTICK.ordinal()] = 3;
      } catch (NoSuchFieldError caught) {
      }

      try {
         rotateModeSwitchIds[RotateMode.C06.ordinal()] = 4;
      } catch (NoSuchFieldError caught) {
      }

      intArray = new int[Direction.values().length];

      try {
         intArray[Direction.UP.ordinal()] = 1;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[Direction.NORTH.ordinal()] = 2;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[Direction.SOUTH.ordinal()] = 3;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[Direction.WEST.ordinal()] = 4;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[Direction.EAST.ordinal()] = 5;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[Direction.DOWN.ordinal()] = 6;
      } catch (NoSuchFieldError caught) {
      }
   }
}
