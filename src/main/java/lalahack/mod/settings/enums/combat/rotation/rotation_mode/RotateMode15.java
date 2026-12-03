package lalahack.mod.settings.enums.combat.rotation.rotation_mode;

import lalahack.util.domain.common.game_state.RotateMode;

public enum RotateMode15 {
   DEFAULT, NONE, SMOOTH, ONTICK, C06;
   private static final RotateMode15[] rotateMode15Array = getValues();

   public RotateMode toRotateMode() {
      return switch (this) {
         case SMOOTH -> RotateMode.SMOOTH;
         case ONTICK -> RotateMode.ONTICK;
         case C06 -> RotateMode.C06;
         case DEFAULT, NONE -> RotateMode.NONE;
      };
   }

   private static RotateMode15[] getValues() {
      return new RotateMode15[]{DEFAULT, NONE, SMOOTH, ONTICK, C06};
   }
}
