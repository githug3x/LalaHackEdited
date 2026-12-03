package lalahack.mod.settings.enums.player;

public enum ItemAction {
   FLY, DROP;
   private static final ItemAction[] itemActionArray = getAllValues();

   private static ItemAction[] getAllValues() {
      return new ItemAction[]{FLY, DROP};
   }
}
