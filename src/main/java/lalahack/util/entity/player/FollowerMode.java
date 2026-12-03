package lalahack.util.entity.player;

public enum FollowerMode {
   FOLLOW, CUSTOM;
   private static final FollowerMode[] followerModeArray = getFollowerModes();

   private static FollowerMode[] getFollowerModes() {
      return new FollowerMode[]{FOLLOW, CUSTOM};
   }
}
