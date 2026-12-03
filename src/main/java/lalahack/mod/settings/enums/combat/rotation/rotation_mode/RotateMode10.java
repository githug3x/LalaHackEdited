package lalahack.mod.settings.enums.combat.rotation.rotation_mode;

import lalahack.util.domain.common.game_state.RotateMode;

public enum RotateMode10 {
   DEFAULT, NONE, SMOOTH, ONTICK, C06;
   private static final RotateMode10[] rotateMode10Array = getRotateModes();

   public RotateMode toRotateMode() {
      return this == SMOOTH ? RotateMode.SMOOTH : RotateMode.ONTICK;
   }

   private static RotateMode10[] getRotateModes() {
      return new RotateMode10[]{DEFAULT, NONE, SMOOTH, ONTICK, C06};
   }
}
