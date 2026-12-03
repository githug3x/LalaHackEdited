package lalahack.mod.settings.enums.render;

public enum FontFamily {
   ONYX_JURA("jura-light.ttf"), ONYX_LEXEND("lexenddeca-regular.ttf"), MISANS("next/mi-sans-regular.ttf"), GOOGLE_SANS("next/google-sans-regular.ttf"), GOOGLE_SANS_MEDIUM("next/google-sans-medium.ttf"), GOOGLE_SANS_SEMI_BOLD("next/google-sans-semibold.ttf"), GOOGLE_SANS_BOLD("next/google-sans-bold.ttf"), HARMONY("next/harmony.ttf"), LIRA("next/lira.ttf"), REGULAR("next/regular.otf"), REGULAR_MEDIUM("next/regular_medium.otf"), REGULAR_SEMI("next/regular_semi.otf"), REGULAR_BOLD("next/regular_bold.otf"), MINECRAFT_REGULAR("next/minecraft-regular.ttf"), MINECRAFT_BOLD("next/minecraft-bold.otf"), MINECRAFT_ITALIC("next/minecraft-italic.otf");
   private final String label;
   private static final FontFamily[] fontFamilyArray = getAllValues();

   private FontFamily(String text) {
      this.label = text;
   }

   public String getLabel() {
      return this.label;
   }

   private static FontFamily[] getAllValues() {
      return new FontFamily[]{
         ONYX_JURA,
         ONYX_LEXEND,
         MISANS,
         GOOGLE_SANS,
         GOOGLE_SANS_MEDIUM,
         GOOGLE_SANS_SEMI_BOLD,
         GOOGLE_SANS_BOLD,
         HARMONY,
         LIRA,
         REGULAR,
         REGULAR_MEDIUM,
         REGULAR_SEMI,
         REGULAR_BOLD,
         MINECRAFT_REGULAR,
         MINECRAFT_BOLD,
         MINECRAFT_ITALIC
      };
   }
}
