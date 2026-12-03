package lalahack.util.gui;

import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.NativeLibrary;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import java.awt.Window;

public final class WindowBlurUtil {
   private WindowBlurUtil() {
   }

   public static boolean apply(Window window) {
      if (Platform.isWindows() && window.isDisplayable()) {
         try {
            Pointer pointer = Native.getWindowPointer(window);

            try {
               Memory memory = new Memory(4L);

               try {
                  memory.setInt(0L, 1);
                  NativeLibrary.getInstance("dwmapi").getFunction("DwmSetWindowAttribute", 63).invokeInt(new Object[]{pointer, 33, memory, 4});
               } catch (Throwable cause) {
                  try {
                     memory.close();
                  } catch (Throwable caught) {
                     cause.addSuppressed(caught);
                  }

                  throw cause;
               }

               memory.close();
            } catch (RuntimeException | LinkageError linkageError) {
            }

            int index = Native.POINTER_SIZE == 8 ? 8 : 4;
            Memory memory2 = new Memory(16L);

            boolean flag;
            try {
               Memory memory3 = new Memory((long)index + (long)Native.POINTER_SIZE * 2L);

               try {
                  memory2.clear();
                  memory3.clear();
                  memory2.setInt(0L, 3);
                  memory2.setInt(4L, 2);
                  memory3.setInt(0L, 19);
                  memory3.setPointer((long)index, memory2);
                  if (Native.POINTER_SIZE == 8) {
                     memory3.setLong((long)(index + Native.POINTER_SIZE), 16L);
                  } else {
                     memory3.setInt((long)(index + Native.POINTER_SIZE), 16);
                  }

                  flag = NativeLibrary.getInstance("user32").getFunction("SetWindowCompositionAttribute", 63).invokeInt(new Object[]{pointer, memory3}) != 0;
               } catch (Throwable caught2) {
                  try {
                     memory3.close();
                  } catch (Throwable caught3) {
                     caught3.addSuppressed(caught3);
                  }

                  throw caught2;
               }

               memory3.close();
            } catch (Throwable caught4) {
               try {
                  memory2.close();
               } catch (Throwable caught5) {
                  caught5.addSuppressed(caught5);
               }

               throw caught4;
            }

            memory2.close();
            return flag;
         } catch (RuntimeException | LinkageError linkageError2) {
            return false;
         }
      } else {
         return false;
      }
   }
}
