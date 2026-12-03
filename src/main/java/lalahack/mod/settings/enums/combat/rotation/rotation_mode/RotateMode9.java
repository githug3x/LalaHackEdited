package lalahack.mod.settings.enums.combat.rotation.rotation_mode;

import lalahack.util.domain.common.game_state.RotateMode;

public enum RotateMode9 {
   DEFAULT, NONE, SMOOTH, ONTICK, C06;
   private static final RotateMode9[] rotateMode9Array = getAllRotateModes();

   public RotateMode toRotateMode() {
      return switch (this) {
         case SMOOTH -> RotateMode.SMOOTH;
         case ONTICK -> RotateMode.ONTICK;
         case C06 -> RotateMode.C06;
         case DEFAULT, NONE -> RotateMode.NONE;
      };
   }

   private static RotateMode9[] getAllRotateModes() {
      return new RotateMode9[]{DEFAULT, NONE, SMOOTH, ONTICK, C06};
   }
}
