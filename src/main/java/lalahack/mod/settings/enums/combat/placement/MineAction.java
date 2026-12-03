package lalahack.mod.settings.enums.combat.placement;

public enum MineAction {
   StealMine, Throw;
   private static final MineAction[] mineActionArray = getAllValues();

   private static MineAction[] getAllValues() {
      return new MineAction[]{StealMine, Throw};
   }
}
