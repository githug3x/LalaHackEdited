package lalahack.util.domain.movement;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import java.util.Map.Entry;
import lalahack.api.runtime.Globals;
public class RotationUtil implements Globals {
   private static final Random constantValue = new Random();

   public static int randomInt(int index, int index2) {
      return index + constantValue.nextInt(index2 - index + 1);
   }

   public static double clamp(double value, double value2) {
      return MathHelper.clamp(value + constantValue.nextDouble() * value2, value, value2);
   }

   public static float clamp(float value, float value2) {
      return MathHelper.clamp(value + constantValue.nextFloat() * value2, value, value2);
   }

   public static int clampInt(int index, int index2, int index3) {
      return index < index2 ? index2 : Math.min(index, index3);
   }

   public static float clampFloat(float value, float value2, float value3) {
      return value < value2 ? value2 : Math.min(value, value3);
   }

   public static double clampDouble(double value, double value2, double value3) {
      return value < value2 ? value2 : Math.min(value, value3);
   }

   public static float sin(float value) {
      return MathHelper.sin((double)value);
   }

   public static float cos(float value) {
      return MathHelper.cos((double)value);
   }

   public static float wrapDegrees(float value) {
      return MathHelper.wrapDegrees(value);
   }

   public static double wrapDegrees(double value) {
      return MathHelper.wrapDegrees(value);
   }

   public static Vec3d createVec3d(Vec3d vec, int index) {
      return new Vec3d(roundFloor(vec.x, index), roundFloor(vec.y, index), roundFloor(vec.z, index));
   }

   public static double square(double value) {
      return value * value;
   }

   public static double roundFloor(double value, int index) {
      if (index < 0) {
         throw new IllegalArgumentException();
      } else {
         BigDecimal bigDecimal = BigDecimal.valueOf(value);
         bigDecimal = bigDecimal.setScale(index, RoundingMode.FLOOR);
         return bigDecimal.doubleValue();
      }
   }

   public static float wrapDegreesTo180(float value) {
      float value2 = value % 360.0F;
      if (value2 >= 180.0F) {
         value2 -= 360.0F;
      }

      if (value2 < -180.0F) {
         value2 += 360.0F;
      }

      return value2;
   }

   public static Vec3d createVec3d(float value) {
      return new Vec3d(Math.cos(toRadians((double)(value + 90.0F))), 0.0, Math.sin(toRadians((double)(value + 90.0F))));
   }

   public static float floorToPrecision(float value, int index) {
      if (index < 0) {
         throw new IllegalArgumentException();
      } else {
         BigDecimal bigDecimal = BigDecimal.valueOf((double)value);
         bigDecimal = bigDecimal.setScale(index, RoundingMode.FLOOR);
         return bigDecimal.floatValue();
      }
   }

   public static <K, V extends Comparable<? super V>> Map<K, V> sortMapByValue(Map<K, V> list, boolean list2) {
      LinkedList<Entry<K, V>> list3 = new LinkedList<>(list.entrySet());
      if (list2) {
         list3.sort(Entry.comparingByValue(Comparator.reverseOrder()));
      } else {
         list3.sort(Entry.comparingByValue());
      }

      LinkedHashMap<K, V> map = new LinkedHashMap<>();

      for (Entry<K, V> entry : list3) {
         map.put(entry.getKey(), entry.getValue());
      }

      return map;
   }

   public static String getTimeOfDayGreeting() {
      Calendar calendar = Calendar.getInstance();
      int index = calendar.get(11);
      if (index < 12) {
         return "Good Morning ";
      } else if (index < 16) {
         return "Good Afternoon ";
      } else {
         return index < 21 ? "Good Evening " : "Good Night ";
      }
   }

   public static double toDegrees(double value) {
      return value * 57.295780181884766;
   }

   public static double toRadians(double value) {
      return value * 0.01745329238474369;
   }

   public static double roundToNearest(double value, double value2) {
      double value3 = 1.0 / value2;
      return (double)Math.round(value * value3) / value3;
   }

   public static double[] calcMovementRotation(double value) {
      float value2 = mc.player.input.getMovementInput().y;
      float value3 = mc.player.input.getMovementInput().x;
      float value4 = mc.player.lastYaw
         + (mc.player.getYaw() - mc.player.lastYaw) * mc.getRenderTickCounter().getTickProgress(false);
      if (value2 != 0.0F) {
         if (value3 > 0.0F) {
            value4 += (float)(value2 > 0.0F ? -45 : 45);
         } else if (value3 < 0.0F) {
            value4 += (float)(value2 > 0.0F ? 45 : -45);
         }

         value3 = 0.0F;
         if (value2 > 0.0F) {
            value2 = 1.0F;
         } else if (value2 < 0.0F) {
            value2 = -1.0F;
         }
      }

      double value5 = Math.sin(Math.toRadians((double)(value4 + 90.0F)));
      double value6 = Math.cos(Math.toRadians((double)(value4 + 90.0F)));
      double value7 = (double)value2 * value * value6 + (double)value3 * value * value5;
      double value8 = (double)value2 * value * value5 - (double)value3 * value * value6;
      return new double[]{value7, value8};
   }

   public static List getEntityCorners(Entity list) {
      ArrayList list2 = new ArrayList();
      Box box = list.getBoundingBox();
      double value = list.getY();
      double value2 = roundFloor(box.minX, 0);
      double value3 = roundFloor(box.minZ, 0);
      double value4 = roundFloor(box.maxX, 0);
      double value5 = roundFloor(box.maxZ, 0);
      if (value2 != value4) {
         list2.add(new Vec3d(value2, value, value3));
         list2.add(new Vec3d(value4, value, value3));
         if (value3 != value5) {
            list2.add(new Vec3d(value2, value, value5));
            list2.add(new Vec3d(value4, value, value5));
            return list2;
         }
      } else if (value3 != value5) {
         list2.add(new Vec3d(value2, value, value3));
         list2.add(new Vec3d(value2, value, value5));
         return list2;
      }

      list2.add(list.getEntityPos());
      return list2;
   }

   public static boolean isSameBlockColumn(Vec3d vec, Vec3d vec2) {
      return isSameBlockPos(vec, vec2);
   }

   public static boolean isSameBlockPos(Vec3d vec, Vec3d vec2) {
      BlockPos pos = BlockPos.ofFloored(vec);
      BlockPos pos2 = BlockPos.ofFloored(vec2.x, vec.y, vec2.z);
      return pos.equals(pos2);
   }

   public static float[] calcRotationToVec(Vec3d vec, Vec3d vec2) {
      double value = vec2.x - vec.x;
      double value2 = (vec2.y - vec.y) * -1.0;
      double value3 = vec2.z - vec.z;
      double value4 = Math.sqrt(value * value + value3 * value3);
      return new float[]{
         (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(value3, value)) - 90.0), (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(value2, value4)))
      };
   }

   public static Vec3d createVec3d(Vec3d vec, Box box) {
      return new Vec3d(
         clampDouble(vec.x, box.minX, box.maxX),
         clampDouble(vec.y, box.minY, box.maxY),
         clampDouble(vec.z, box.minZ, box.maxZ)
      );
   }
}
