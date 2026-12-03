package lalahack.mod.settings.enums.ui;

public enum BindSource {
   KEY, MOVE, OTHER;
   private static final BindSource[] bindSourceArray = getSources();

   private static BindSource[] getSources() {
      return new BindSource[]{KEY, MOVE, OTHER};
   }
}
