package lalahack.api.network;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.MutableText;
import lalahack.util.domain.ui.ChatUtil;

public final class PacketLogger {
   private static final DateTimeFormatter constantValue = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss", Locale.ROOT);
   private final String label;
   private final AtomicLong atomicLong = new AtomicLong();
   private final Object objectValue = new Object();
   private volatile boolean flagValue;
   private volatile BufferedWriter bufferedWriter;
   private volatile Path path;
   private volatile long timeValue = System.nanoTime();

   public PacketLogger(String text) {
      this.label = text;
   }

   public void beginLogging(boolean now, boolean now2) {
      this.closeWriter();
      this.atomicLong.set(0L);
      this.timeValue = System.nanoTime();
      this.flagValue = now;
      if (now2) {
         this.createLogFile();
      }

      this.writeLogLine("LOG", "opened" + (this.path == null ? "" : " -> " + this.path));
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public void closeWriter() {
      Object object = this.objectValue;
      synchronized (this.objectValue){} // $VF: monitorenter 
      boolean flag = false /* VF: Semaphore variable */;

      try {
         flag = true;
         BufferedWriter bufferedWriter2 = this.bufferedWriter;
         this.bufferedWriter = null;
         if (bufferedWriter2 != null) {
            try {
               bufferedWriter2.write("--- closed ---");
               bufferedWriter2.newLine();
               bufferedWriter2.flush();
               bufferedWriter2.close();
            } catch (IOException iOException) {
            }
         }

         // $VF: monitorexit
         flag = false;
      } finally {
         if (flag) {
            // $VF: monitorexit
         }
      }

      this.flagValue = false;
   }

   public void markSection(String now) {
      this.timeValue = System.nanoTime();
      this.atomicLong.set(0L);
      this.writeLogLine("MARK", "===== " + now + " =====");
   }

   public boolean isLoggingActive() {
      return this.flagValue || this.bufferedWriter != null;
   }

   public Path getPath() {
      return this.path;
   }

   public void writeLogLine(String text, String text2) {
      if (this.isLoggingActive()) {
         long time = this.atomicLong.incrementAndGet();
         double now = (double)(System.nanoTime() - this.timeValue) / 1.0E9;
         String text3 = String.format(Locale.ROOT, "[%+07.3fs #%03d] %-5s %s", now, time, text, text2);
         this.appendRawLine(text3);
         if (this.flagValue) {
            this.showLogInChat(time, text, text3);
         }
      }
   }

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void appendRawLine(String text) {
      Object object = this.objectValue;
      synchronized (this.objectValue){} // $VF: monitorenter 

      try {
         BufferedWriter bufferedWriter2 = this.bufferedWriter;
         if (bufferedWriter2 == null) {
            // $VF: monitorexit
         } else {
            try {
               bufferedWriter2.write(text);
               bufferedWriter2.newLine();
               bufferedWriter2.flush();
            } catch (IOException iOException) {
            }

            // $VF: monitorexit
         }
      } finally {
         // $VF: monitorexit
      }
   }

   private void showLogInChat(long time, String text, String text2) {
      MinecraftClient client = MinecraftClient.getInstance();
      if (client != null) {
         MutableText message = Text.literal(text2).setStyle(Style.EMPTY.withColor(getCategoryColor(text)));
         client.execute(() -> this.removeStatusMessage(message, time));
      }
   }

   private long computeLogHash(long time) {
      return (long)this.label.hashCode() << 32 ^ time;
   }

   private static Formatting getCategoryColor(String text) {

      return switch (text) {
         case "MARK" -> Formatting.GOLD;
         case "RECV" -> Formatting.AQUA;
         case "SEND" -> Formatting.GREEN;
         case "DROP" -> Formatting.RED;
         case "STATE" -> Formatting.LIGHT_PURPLE;
         default -> Formatting.GRAY;
      };
   }

   private void createLogFile() {
      try {
         Path path2 = FabricLoader.getInstance().getGameDir().resolve("lalahack").resolve("packetlog");
         Files.createDirectories(path2);
         Path path3 = path2.resolve(this.label + "-" + LocalDateTime.now().format(constantValue) + ".log");
         synchronized (this.objectValue) {
            this.bufferedWriter = Files.newBufferedWriter(path3, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            this.path = path3;
         }
      } catch (Throwable cause) {
         synchronized (this.objectValue) {
            this.bufferedWriter = null;
            this.path = null;
         }
      }
   }

   private void removeStatusMessage(MutableText message, long time) {
      ChatUtil.removeMessage(message, HashedMessageKey.ofLong(this.computeLogHash(time)));
   }
}
