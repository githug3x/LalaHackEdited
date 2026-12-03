package lalahack.mod.settings.enums.combat.rotation.rotation_mode;

import lalahack.util.domain.common.game_state.RotateMode;

public enum RotateMode3 {
   DEFAULT, NONE, SMOOTH, ONTICK, C06;
   private static final RotateMode3[] rotateMode3Array = buildValuesArray();

   private RotateMode toRotateMode() {
      return this == SMOOTH ? RotateMode.SMOOTH : RotateMode.ONTICK;
   }

   private static RotateMode3[] buildValuesArray() {
      return new RotateMode3[]{DEFAULT, NONE, SMOOTH, ONTICK, C06};
   }
}
