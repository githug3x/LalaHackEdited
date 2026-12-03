package lalahack.mod.gui.media;

import lalahack.mod.gui.text.IconGlyphConstants;

public enum MusicSource {
   EXPLORE(
      IconGlyphConstants.exploreGlyph, "\u63a2\u7d22", false, "\u8f93\u5165\u5173\u952e\u8bcd\u540e\u56de\u8f66\u641c\u7d22"
   ),
   DAILY(
      IconGlyphConstants.dailyRecommendGlyph, "\u6bcf\u65e5\u63a8\u8350", true, "\u4eca\u5929\u6ca1\u6709\u63a8\u8350"
   ),
   FM(
      IconGlyphConstants.personalFmGlyph, "\u79c1\u4eba\u6f2b\u6e38", true, "\u7535\u53f0\u6ca1\u6709\u8fd4\u56de\u6b4c\u66f2"
   ),
   PODCAST(IconGlyphConstants.podcastGlyph, "\u64ad\u5ba2", true, "\u6ca1\u6709\u8ba2\u9605\u7684\u64ad\u5ba2"),
   LIKED(IconGlyphConstants.favouriteGlyph, "\u6211\u559c\u6b22", true, "\u6536\u85cf\u662f\u7a7a\u7684");
   public static final MusicSource[] musicSourceArray = values();
   public final String label;
   public final String displayName;
   public final boolean flagValue;
   public final String emptyMessage;

   private MusicSource(String text, String text2, boolean flag, String text3) {
      this.label = text;
      this.displayName = text2;
      this.flagValue = flag;
      this.emptyMessage = text3;
   }

}
