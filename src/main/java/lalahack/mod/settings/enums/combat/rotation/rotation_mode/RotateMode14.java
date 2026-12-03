package lalahack.mod.settings.enums.combat.rotation.rotation_mode;

import lalahack.util.domain.common.game_state.RotateMode;

public enum RotateMode14 {
   DEFAULT, NONE, SMOOTH, ONTICK, C06;
   private static final RotateMode14[] rotateMode14Array = buildValuesArray();

   private RotateMode toRotateMode() {
      return switch (this) {
         case SMOOTH -> RotateMode.SMOOTH;
         case ONTICK -> RotateMode.ONTICK;
         case C06 -> RotateMode.C06;
         case DEFAULT, NONE -> RotateMode.NONE;
      };
   }

   private static RotateMode14[] buildValuesArray() {
      return new RotateMode14[]{DEFAULT, NONE, SMOOTH, ONTICK, C06};
   }
}
