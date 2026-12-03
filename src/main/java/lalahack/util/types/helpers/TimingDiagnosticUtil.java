package lalahack.util.types.helpers;

public final class TimingDiagnosticUtil {
   private TimingDiagnosticUtil() {
   }

   public static long getElapsedMillis(long time) {
      return (System.nanoTime() - time) / 1000000L;
   }

   public static String getStageMessage(Throwable cause) {
      String text = cause.getMessage();
      return text != null && text.startsWith("CLD2 stage=") ? text : cause.getClass().getSimpleName();
   }
}
