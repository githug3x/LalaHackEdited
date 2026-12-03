package lalahack.mod.settings.enums.combat.rotation.rotation_mode;

import lalahack.util.domain.common.game_state.RotateMode;

public enum RotateMode2_0308 {
   NONE, SMOOTH, ONTICK, C06;
   private static final RotateMode2_0308[] rotateMode2_0308Array = getAllRotateModes();

   public RotateMode toRotateMode() {
      return this == SMOOTH ? RotateMode.SMOOTH : RotateMode.ONTICK;
   }

   private static RotateMode2_0308[] getAllRotateModes() {
      return new RotateMode2_0308[]{NONE, SMOOTH, ONTICK, C06};
   }
}
