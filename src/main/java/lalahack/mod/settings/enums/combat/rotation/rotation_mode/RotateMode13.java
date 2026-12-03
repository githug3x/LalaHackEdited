package lalahack.mod.settings.enums.combat.rotation.rotation_mode;

import lalahack.util.domain.common.game_state.RotateMode;

public enum RotateMode13 {
   DEFAULT, NONE, SMOOTH, ONTICK, C06;
   private static final RotateMode13[] rotateMode13Array = getAllRotateModes();

   private RotateMode toRotateMode() {
      return switch (this) {
         case SMOOTH -> RotateMode.SMOOTH;
         case ONTICK -> RotateMode.ONTICK;
         case C06 -> RotateMode.C06;
         case DEFAULT, NONE -> RotateMode.NONE;
      };
   }

   private static RotateMode13[] getAllRotateModes() {
      return new RotateMode13[]{DEFAULT, NONE, SMOOTH, ONTICK, C06};
   }
}
