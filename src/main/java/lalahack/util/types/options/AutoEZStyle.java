package lalahack.util.types.options;

public enum AutoEZStyle {
   CUSTOM, COUNT, CATGIRL, GENTLEMAN, CLASSICAL, REPORT, SYSTEM, OFFICE, REVIEW, NSFW, RANDOM;
   private static final AutoEZStyle[] autoEZStyleArray = getStyles();

   private static AutoEZStyle[] getStyles() {
      return new AutoEZStyle[]{CUSTOM, COUNT, CATGIRL, GENTLEMAN, CLASSICAL, REPORT, SYSTEM, OFFICE, REVIEW, NSFW, RANDOM};
   }
}
