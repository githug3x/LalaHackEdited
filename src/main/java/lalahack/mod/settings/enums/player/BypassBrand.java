package lalahack.mod.settings.enums.player;

public enum BypassBrand {
   Phobos, TrollHack;
   private static final BypassBrand[] bypassBrandArray = buildValuesArray();

   private static BypassBrand[] buildValuesArray() {
      return new BypassBrand[]{Phobos, TrollHack};
   }
}
