package lalahack.util.misc.media;

public enum LhLanguage {
   ENGLISH, CHINESE;
   private static final LhLanguage[] lhLanguageArray = buildValuesArray();

   private static LhLanguage[] buildValuesArray() {
      return new LhLanguage[]{ENGLISH, CHINESE};
   }
}
