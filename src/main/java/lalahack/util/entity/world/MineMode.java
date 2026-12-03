package lalahack.util.entity.world;

public enum MineMode {
   NONE, WAIT_MINE_DELAY, MINE_REDSTONE;
   private static final MineMode[] mineModeArray = getAllModes();

   private static MineMode[] getAllModes() {
      return new MineMode[]{NONE, WAIT_MINE_DELAY, MINE_REDSTONE};
   }
}
