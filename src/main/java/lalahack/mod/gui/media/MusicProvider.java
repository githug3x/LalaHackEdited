package lalahack.mod.gui.media;

public enum MusicProvider {
   NETEASE, KUWO, JOOX;
   private static final MusicProvider[] musicProviderArray = buildValuesArray();

   private static MusicProvider[] buildValuesArray() {
      return new MusicProvider[]{NETEASE, KUWO, JOOX};
   }
}
