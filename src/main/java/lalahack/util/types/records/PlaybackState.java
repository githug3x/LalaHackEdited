package lalahack.util.types.records;

public enum PlaybackState {
   IDLE, LOADING, PLAYING, ERROR;
   private static final PlaybackState[] playbackStateArray = getAllValues();

   private static PlaybackState[] getAllValues() {
      return new PlaybackState[]{IDLE, LOADING, PLAYING, ERROR};
   }
}
