package lalahack.util.gui;

public class NotificationEntry {
   public final String label;
   public String iconGlyph;
   public final String title;
   public String message;
   public int countValue;
   public int messageColor;
   public final long timeValue;
   public long expiresAt;
   public boolean flagValue = false;
   public int counterValue = -1;
   public int previousCounterValue = -1;
   public float amount = 1.0F;

   public NotificationEntry(String text, String text2, String text3, String text4, int index, int index2, long time, long time2) {
      this.label = text;
      this.iconGlyph = text2;
      this.title = text3;
      this.message = text4;
      this.countValue = index;
      this.messageColor = index2;
      this.timeValue = time;
      this.expiresAt = time + time2;
   }
}
