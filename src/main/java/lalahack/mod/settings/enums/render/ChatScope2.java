package lalahack.mod.settings.enums.render;

public enum ChatScope2 {
   Public, Single, Friend;
   private static final ChatScope2[] chatScope2Array = getAllValues();

   private static ChatScope2[] getAllValues() {
      return new ChatScope2[]{Public, Single, Friend};
   }
}
