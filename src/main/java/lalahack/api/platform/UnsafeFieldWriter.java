package lalahack.api.platform;

import java.lang.reflect.Field;
import sun.misc.Unsafe;
public class UnsafeFieldWriter {
   public static final Unsafe constantValue;

   public static void setFieldValue(Object object, String text, Object object2) {
      if (constantValue != null && object != null) {
         try {
            Class type = object.getClass();
            Field field = type.getDeclaredField(ZkmNameDecryptor.c(type, text));
            long time = constantValue.objectFieldOffset(field);
            constantValue.putObject(object, time, object2);
         } catch (Exception cause) {
            cause.printStackTrace();
         }
      }
   }

   static {
      Unsafe instance = null;
      try {
         Field field = Unsafe.class.getDeclaredField("theUnsafe");
         field.setAccessible(true);
         instance = (Unsafe)field.get(null);
      } catch (Exception ex) {
         ex.printStackTrace();
      }
      constantValue = instance;
   }
}
