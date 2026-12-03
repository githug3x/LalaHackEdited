package lalahack.mod.settings.enums.combat.rotation.rotation_mode;

import lalahack.util.domain.common.game_state.RotateMode;

public enum RotateMode4 {
   DEFAULT, NONE, SMOOTH, ONTICK, C06;
   private static final RotateMode4[] rotateMode4Array = getAllValues();

   public RotateMode toRotateMode() {
      return this == SMOOTH ? RotateMode.SMOOTH : RotateMode.ONTICK;
   }

   private static RotateMode4[] getAllValues() {
      return new RotateMode4[]{DEFAULT, NONE, SMOOTH, ONTICK, C06};
   }
}
