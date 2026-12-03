package lalahack.mod.gui.text;

public final class IconGlyphConstants {
   public static final String label = createString(57399);
   public static final String playGlyph = createString(57396);
   public static final String previousTrackGlyph = createString(57413);
   public static final String nextTrackGlyph = createString(57412);
   public static final String repeatGlyph = createString(57408);
   public static final String repeatOneGlyph = createString(57409);
   public static final String volumeOnGlyph = createString(57424);
   public static final String volumeMuteGlyph = createString(57423);
   public static final String searchGlyph = createString(59574);
   public static final String closeGlyph = createString(58829);
   public static final String favouriteGlyph = createString(59517);
   public static final String exploreGlyph = createString(59514);
   public static final String dailyRecommendGlyph = createString(59615);
   public static final String personalFmGlyph = createString(58654);
   public static final String podcastGlyph = createString(61512);
   public static final String loggedInGlyph = createString(59389);
   public static final String loggedOutGlyph = createString(60023);
   public static final String sharedSourceGlyph = createString(58373);
   public static final String settingsGlyph = createString(60427);
   public static final String refreshGlyph = createString(58837);

   private IconGlyphConstants() {
   }

   private static String createString(int index) {
      return new String(Character.toChars(index));
   }

   static {
      createString(57411);
      createString(59834);
   }
}
