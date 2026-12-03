package lalahack.util.network;

public enum ChatPrefixStyle {
   LALAH4CK(" \u23d0 \u029f\u1d00\u029f\u1d00\u029c4\u1d04\u1d0b"), LALAHACK(" \u23d0 \u029f\u1d00\u029f\u1d00\u029c\u1d00\u1d04\u1d0b"), OYVEY(" \u23d0 \u1d0f\u028f\u1d20\u1d07\u028f"), CURRENCY(" \u23d0 \u2c60a\u2c60a\u2c474\u20b5\u20ad"), GOTHIC(" \u23d0 \ud835\udd77\ud835\udd86\ud835\udd77\ud835\udd86\ud835\udd73\ud835\udd86\ud835\udd88\ud835\udd90"), CURSIVE(" \u23d0 \u2112\uab7f\u2112\uab7f\u210b\uab7f\u263e\uabb6");
   private final String label;
   private static final ChatPrefixStyle[] chatPrefixStyleArray = buildValuesArray();

   private ChatPrefixStyle(String text) {
      this.label = text;
   }

   public String getLabel() {
      return this.label;
   }

   private static ChatPrefixStyle[] buildValuesArray() {
      return new ChatPrefixStyle[]{LALAH4CK, LALAHACK, OYVEY, CURRENCY, GOTHIC, CURSIVE};
   }
}
