package lalahack.mod.settings.enums.combat.rotation.switching.rotation;

import lalahack.util.domain.common.game_state.RotateMode;

// $VF: synthetic class
public class RotateModeSwitchMap42 {
   public static final int[] intArray = new int[RotateMode.values().length];

   static {
      try {
         intArray[RotateMode.C06.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         intArray[RotateMode.SMOOTH.ordinal()] = 2;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[RotateMode.ONTICK.ordinal()] = 3;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[RotateMode.NONE.ordinal()] = 4;
      } catch (NoSuchFieldError caught) {
      }
   }
}
