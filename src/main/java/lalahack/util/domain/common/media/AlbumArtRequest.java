package lalahack.util.domain.common.media;

public class AlbumArtRequest {
   public final long timeValue;
   public volatile long requestedAtMillis;

   public AlbumArtRequest(long time) {
      this.timeValue = time;
      this.requestedAtMillis = System.currentTimeMillis();
   }
}
