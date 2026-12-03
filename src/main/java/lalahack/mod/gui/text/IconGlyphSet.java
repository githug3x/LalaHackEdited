package lalahack.mod.gui.text;

public final class IconGlyphSet {
   public static final String label = createString(58343);
   public static final String flameGlyph = createString(59406);
   public static final String flareGlyph = createString(58340);
   public static final String equalizerGlyph = createString(57781);
   public static final String speedGlyph = createString(59876);
   public static final String starsGlyph = createString(59602);
   public static final String shieldGlyph = createString(58154);
   public static final String infinityGlyph = createString(59998);
   public static final String previewGlyph = createString(58409);
   public static final String lagbackGlyph = createString(58952);
   public static final String deathGlyph = createString(59389);
   public static final String totemGlyph = createString(59448);
   public static final String enabledGlyph = createString(59500);
   public static final String disabledGlyph = createString(58829);

   private IconGlyphSet() {
   }

   private static String createString(int index) {
      return new String(Character.toChars(index));
   }
}
