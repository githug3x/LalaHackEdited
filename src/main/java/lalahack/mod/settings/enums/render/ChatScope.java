package lalahack.mod.settings.enums.render;

public enum ChatScope {
   PUBLIC, PRIVATE;
   private static final ChatScope[] chatScopeArray = getAllScopes();

   private static ChatScope[] getAllScopes() {
      return new ChatScope[]{PUBLIC, PRIVATE};
   }
}
