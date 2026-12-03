package lalahack.util.domain.common.game_state;

public enum MiningState {
   NONE, MINING;
   private static final MiningState[] miningStateArray = getAllValues();

   private static MiningState[] getAllValues() {
      return new MiningState[]{NONE, MINING};
   }
}
