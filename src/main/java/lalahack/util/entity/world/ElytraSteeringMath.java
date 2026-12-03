package lalahack.util.entity.world;

import lalahack.util.domain.movement.InputRotation;

public final class ElytraSteeringMath {
   private ElytraSteeringMath() {
   }

   public static boolean isSteeringRequired(boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, boolean flag6) {
      return flag && flag2 && (!flag3 || !flag4 || flag5 && !flag6);
   }

   public static InputRotation computeInputRotation(
      float value, float value2, float value3, boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, boolean flag6
   ) {
      int index = (flag ? 1 : 0) - (flag2 ? 1 : 0);
      int index2 = (flag3 ? 1 : 0) - (flag4 ? 1 : 0);
      boolean flag7 = index != 0 || index2 != 0;
      float value4 = flag7 ? wrapDegrees(value + (float)Math.toDegrees(Math.atan2((double)(-index2), (double)index))) : value2;
      float value5 = flag7 ? (flag6 ? 45.0F : (flag5 ? -45.0F : -1.9F)) : (flag6 ? 89.0F : (flag5 ? -89.0F : value3));
      return new InputRotation(value4, value5);
   }

   public static double[] calcVelocityVector(double value, float value2, boolean flag) {
      if (!flag) {
         return new double[]{0.0, 0.0};
      } else {
         double value3 = Math.toRadians((double)value2);
         return new double[]{-Math.sin(value3) * value, Math.cos(value3) * value};
      }
   }

   private static float wrapDegrees(float value) {
      float value2 = value % 360.0F;
      if (value2 >= 180.0F) {
         value2 -= 360.0F;
      }

      if (value2 < -180.0F) {
         value2 += 360.0F;
      }

      return value2;
   }
}
