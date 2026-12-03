package lalahack.util.domain.common.game_state;

import lalahack.util.types.enums.SwitchMode;

// $VF: synthetic class
public class RotateModeSwitchMap {
   public static final int[] intArray;
   public static final int[] modeIds = new int[RotateMode.values().length];

   static {
      try {
         modeIds[RotateMode.SMOOTH.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         modeIds[RotateMode.ONTICK.ordinal()] = 2;
      } catch (NoSuchFieldError caught) {
      }

      try {
         modeIds[RotateMode.C06.ordinal()] = 3;
      } catch (NoSuchFieldError caught) {
      }

      try {
         modeIds[RotateMode.NONE.ordinal()] = 4;
      } catch (NoSuchFieldError caught) {
      }

      intArray = new int[SwitchMode.values().length];

      try {
         intArray[SwitchMode.INVENTORY.ordinal()] = 1;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[SwitchMode.NORMAL.ordinal()] = 2;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[SwitchMode.SILENT.ordinal()] = 3;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[SwitchMode.NONE.ordinal()] = 4;
      } catch (NoSuchFieldError caught) {
      }
   }
}
