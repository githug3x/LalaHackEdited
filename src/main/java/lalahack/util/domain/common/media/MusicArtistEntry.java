package lalahack.util.domain.common.media;

public class MusicArtistEntry {
   private final long timeValue;
   private final String label;
   private final String avatarUrl;

   public MusicArtistEntry(
      long IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1II1l,
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllIl1,
      String IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllIlI
   ) {
      this.timeValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1II1l;
      this.label = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllIl1;
      this.avatarUrl = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllllIlI;
   }

   public long getTimeValue() {
      return this.timeValue;
   }

   public String getLabel() {
      return this.label;
   }

   public String getLabel2() {
      return this.avatarUrl;
   }
}
