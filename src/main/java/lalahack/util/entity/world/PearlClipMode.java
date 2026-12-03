package lalahack.util.entity.world;

public enum PearlClipMode {
   PEARL;
   private static final PearlClipMode[] pearlClipModeArray = getAllValues();

   private static PearlClipMode[] getAllValues() {
      return new PearlClipMode[]{PEARL};
   }
}
