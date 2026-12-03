package lalahack.util.domain.common.game_state;

public enum RotateMode {
   NONE, SMOOTH, ONTICK, C06, DEFAULT;
   public RotateMode toRotateMode() {
      return this;
   }

   private static final RotateMode[] rotateModeArray = getAllRotateModes();

   private static RotateMode[] getAllRotateModes() {
      return new RotateMode[]{NONE, SMOOTH, ONTICK, C06, DEFAULT};
   }
}
