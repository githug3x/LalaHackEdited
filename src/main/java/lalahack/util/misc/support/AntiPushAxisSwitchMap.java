package lalahack.util.misc.support;

import net.minecraft.util.math.Direction.Axis;
// $VF: synthetic class
public class AntiPushAxisSwitchMap {
   public static final int[] intArray = new int[net.minecraft.util.math.Direction.Axis.values().length];

   static {
      try {
         intArray[net.minecraft.util.math.Direction.Axis.X.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         intArray[net.minecraft.util.math.Direction.Axis.Y.ordinal()] = 2;
      } catch (NoSuchFieldError caught) {
      }

      try {
         intArray[net.minecraft.util.math.Direction.Axis.Z.ordinal()] = 3;
      } catch (NoSuchFieldError caught) {
      }
   }
}
