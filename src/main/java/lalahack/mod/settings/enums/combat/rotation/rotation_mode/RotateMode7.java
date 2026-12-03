package lalahack.mod.settings.enums.combat.rotation.rotation_mode;

import lalahack.util.domain.common.game_state.RotateMode;

public enum RotateMode7 {
   DEFAULT, NONE, SMOOTH, ONTICK, C06;
   private static final RotateMode7[] rotateMode7Array = getRotateModes();

   public RotateMode toRotateMode() {
      return switch (this) {
         case SMOOTH -> RotateMode.SMOOTH;
         case ONTICK -> RotateMode.ONTICK;
         case C06 -> RotateMode.C06;
         case DEFAULT, NONE -> RotateMode.NONE;
      };
   }

   private static RotateMode7[] getRotateModes() {
      return new RotateMode7[]{DEFAULT, NONE, SMOOTH, ONTICK, C06};
   }
}
