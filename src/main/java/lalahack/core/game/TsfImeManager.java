package lalahack.core.game;

import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.management.HotSpotDiagnosticMXBean;
import java.io.InputStream;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Locale;
import lalahack.api.platform.Imm32Native;
import lalahack.api.platform.ProcessorFeatureNative;
import lalahack.api.platform.TsfNativeLibrary;
import lalahack.util.gui.ImeCompositionData;

public final class TsfImeManager {
   private static Memory sharedBuffer;
   private static TsfNativeLibrary tsf;
   private static volatile boolean initialized;
   private static Pointer savedContext;
   private static boolean imeAllowed = true;

   private TsfImeManager() {
   }

   public static boolean isAvailable() {
      return tsf != null;
   }

   public static void startImeMonitor() {
      if (tsf != null && !initialized) {
         try {
            initialized = tsf.TSF_Init() != 0;
         } catch (Throwable cause) {
            initialized = false;
         }
      }
   }

   public static void stopImeMonitor() {
      if (tsf != null && initialized) {
         try {
            tsf.TSF_Cleanup();
         } catch (Throwable cause) {
            initialized = false;
            return;
         }

         initialized = false;
      }
   }

   public static void setImeAllowed(boolean flag) {
      if (isWindows() && flag != imeAllowed) {
         try {
            Pointer pointer = Imm32Native.USER32.GetForegroundWindow();
            if (pointer == null) {
               return;
            }

            if (flag) {
               if (savedContext != null) {
                  Imm32Native.IMM32.ImmAssociateContext(pointer, savedContext);
               }

               imeAllowed = true;
               return;
            }

            Pointer pointer2 = Imm32Native.IMM32.ImmGetContext(pointer);
            if (pointer2 != null) {
               savedContext = pointer2;
               Imm32Native.IMM32.ImmReleaseContext(pointer, pointer2);
            }

            Imm32Native.IMM32.ImmAssociateContext(pointer, Pointer.NULL);
            imeAllowed = false;
         } catch (Throwable cause) {
         }
      }
   }

   public static ImeCompositionData getImeData() {
      ImeCompositionData imeCompositionData = new ImeCompositionData();
      Memory memory = sharedBuffer;
      if (initialized && tsf != null && memory != null) {
         try {
            int index = tsf.TSF_GetComposition(memory, 1024);
            if (index > 0) {
               imeCompositionData.composition = new String(memory.getCharArray(0L, Math.min(index, 1024)));
            }

            int index2 = Math.min(tsf.TSF_GetCandidateCount(), 9);

            for (int i = 0; i < index2; i++) {
               int index3 = tsf.TSF_GetCandidate(i, memory, 1024);
               if (index3 > 0) {
                  imeCompositionData.candidates.add(i + 1 + ". " + new String(memory.getCharArray(0L, Math.min(index3, 1024))));
               }
            }
         } catch (Throwable cause) {
         }

         return imeCompositionData;
      } else {
         return imeCompositionData;
      }
   }

   private static TsfNativeLibrary loadNative() {
      try {
         byte[] data;
         try (InputStream stream = TsfImeManager.class.getClassLoader().getResourceAsStream("assets/lalahack/win/TsfImeFix.dll")) {
            if (stream == null) {
               return null;
            }

            data = stream.readAllBytes();
         }

         Path path = Path.of(System.getProperty("java.io.tmpdir"), "lalahack-native");
         Files.createDirectories(path);
         Path path2 = path.resolve("TsfImeFix-" + digest(data) + ".dll");
         if (!Files.isRegularFile(path2) || Files.size(path2) != (long)data.length) {
            Path path3 = Files.createTempFile(path, "TsfImeFix-", ".tmp");

            try {
               Files.write(path3, data);
               Files.move(path3, path2, StandardCopyOption.ATOMIC_MOVE);
            } catch (Throwable cause) {
               Files.deleteIfExists(path3);
               if (!Files.isRegularFile(path2)) {
                  return null;
               }
            }
         }

         return (TsfNativeLibrary)Native.load(path2.toAbsolutePath().toString(), TsfNativeLibrary.class);
      } catch (Throwable caught) {
         return null;
      }
   }

   private static String digest(byte[] data) throws Exception {
      return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data), 0, 8);
   }

   private static boolean isWindows() {
      return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
   }

   private static boolean isAvx2Supported() {
      try {
         HotSpotDiagnosticMXBean hotSpotDiagnosticMXBean = ManagementFactory.getPlatformMXBean(HotSpotDiagnosticMXBean.class);
         if (hotSpotDiagnosticMXBean != null) {
            return Integer.parseInt(hotSpotDiagnosticMXBean.getVMOption("UseAVX").getValue().trim()) >= 2;
         }
      } catch (Throwable cause) {
      }

      try {
         return ProcessorFeatureNative.INSTANCE.IsProcessorFeaturePresent(40);
      } catch (Throwable caught) {
         return false;
      }
   }

   static {
      if (isWindows() && isAvx2Supported()) {
         tsf = loadNative();
         if (tsf != null) {
            try {
               sharedBuffer = new Memory(2048L);
            } catch (Throwable cause) {
               tsf = null;
            }
         }
      }
   }
}
