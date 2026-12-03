package lalahack.util.misc.support;

import lalahack.mod.settings.enums.render.Interpolation;

// $VF: synthetic class
public class InterpolationSwitchMap {
   public static final int[] intArray = new int[Interpolation.values().length];

   static {
      try {
         intArray[Interpolation.NONE.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         intArray[Interpolation.EXPO.ordinal()] = 2;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[Interpolation.CUBIC.ordinal()] = 3;
      } catch (NoSuchFieldError caught) {
      }
   }
}
