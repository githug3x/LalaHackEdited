package lalahack.mod.settings.enums.combat.rotation.rotation_mode;

import lalahack.util.domain.common.game_state.RotateMode;

public enum RotateMode3_0625 {
   NONE, SMOOTH, ONTICK, C06;
   private static final RotateMode3_0625[] rotateMode3_0625Array = getValues();

   public RotateMode toRotateMode() {
      return switch (this) {
         case SMOOTH -> RotateMode.SMOOTH;
         case ONTICK -> RotateMode.ONTICK;
         case C06 -> RotateMode.C06;
         case NONE -> RotateMode.NONE;
      };
   }

   private static RotateMode3_0625[] getValues() {
      return new RotateMode3_0625[]{NONE, SMOOTH, ONTICK, C06};
   }
}
