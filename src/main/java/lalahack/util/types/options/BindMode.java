package lalahack.util.types.options;

public enum BindMode {
   TOGGLE, HOLD;
   private static final BindMode[] bindModeArray = getAllModes();

   private static BindMode[] getAllModes() {
      return new BindMode[]{TOGGLE, HOLD};
   }
}
