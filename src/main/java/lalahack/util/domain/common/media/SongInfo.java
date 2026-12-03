package lalahack.util.domain.common.media;

public class SongInfo {
   private final long timeValue;
   private final String label;
   private final String title;
   private final String artists;
   private final String coverUrl;
   private final long durationMillis;
   private final String source;
   private final String pictureId;
   private final String lyricId;

   public SongInfo(long time, String text, String text2, String text3, long time2) {
      this(time, String.valueOf(time), text, text2, text3, time2, "netease", "", String.valueOf(time));
   }

   public SongInfo(long time, String text, String text2, String text3, long time2, String text4, String text5, String text6) {
      this(time, String.valueOf(time), text, text2, text3, time2, text4, text5, text6);
   }

   public SongInfo(
      long IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1lIl1,
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIllII,
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIl1,
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIl,
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIll,
      long IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1lIlI,
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIll1I,
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIllI1,
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIlI
   ) {
      this.timeValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1lIl1;
      this.label = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIllII;
      this.title = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIl1;
      this.artists = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIl;
      this.coverUrl = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIll;
      this.durationMillis = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1lIlI;
      this.source = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIll1I;
      this.pictureId = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIllI1;
      this.lyricId = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIlI;
   }

   public long getTimeValue() {
      return this.timeValue;
   }

   public String getLabel() {
      return this.label;
   }

   public String getLabel2() {
      return this.title;
   }

   public String getLabel3() {
      return this.artists;
   }

   public String getLabel4() {
      return this.coverUrl;
   }

   public long getTimeValue2() {
      return this.durationMillis;
   }

   public String getLabel5() {
      return this.source;
   }

   public String getLabel6() {
      return this.pictureId;
   }

   public String getLabel7() {
      return this.lyricId;
   }
}
