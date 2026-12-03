package lalahack.mod.settings.enums.player;

public enum VanillaMode2 {
   Vanilla, Custom;
   private static final VanillaMode2[] vanillaMode2Array = getAllValues();

   private static VanillaMode2[] getAllValues() {
      return new VanillaMode2[]{Vanilla, Custom};
   }
}
