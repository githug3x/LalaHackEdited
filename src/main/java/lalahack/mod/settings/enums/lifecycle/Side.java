package lalahack.mod.settings.enums.lifecycle;

public enum Side {
   CLIENT, SERVER;
   private static final Side[] sideArray = getAllValues();

   private static Side[] getAllValues() {
      return new Side[]{CLIENT, SERVER};
   }
}
