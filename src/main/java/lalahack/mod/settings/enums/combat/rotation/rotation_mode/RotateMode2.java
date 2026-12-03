package lalahack.mod.settings.enums.combat.rotation.rotation_mode;

public enum RotateMode2 {
   DEFAULT, NONE, SMOOTH, ONTICK, C06;
   private static final RotateMode2[] rotateMode2Array = getAllValues();

   private static RotateMode2[] getAllValues() {
      return new RotateMode2[]{DEFAULT, NONE, SMOOTH, ONTICK, C06};
   }
}
