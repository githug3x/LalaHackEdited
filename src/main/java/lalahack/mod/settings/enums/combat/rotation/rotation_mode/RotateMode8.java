package lalahack.mod.settings.enums.combat.rotation.rotation_mode;

import lalahack.util.domain.common.game_state.RotateMode;

public enum RotateMode8 {
   DEFAULT, NONE, SMOOTH, ONTICK, C06;
   private static final RotateMode8[] rotateMode8Array = getAllModes();

   public RotateMode toRotateMode() { return switch (this) { case DEFAULT, NONE -> RotateMode.NONE; case SMOOTH -> RotateMode.SMOOTH; case ONTICK -> RotateMode.ONTICK; case C06 -> RotateMode.C06; }; }

   private static RotateMode8[] getAllModes() {
      return new RotateMode8[]{DEFAULT, NONE, SMOOTH, ONTICK, C06};
   }
}
