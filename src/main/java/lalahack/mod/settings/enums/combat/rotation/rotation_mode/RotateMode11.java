package lalahack.mod.settings.enums.combat.rotation.rotation_mode;

public enum RotateMode11 {
   DEFAULT, NONE, SMOOTH, ONTICK, C06;
   private static final RotateMode11[] rotateMode11Array = getValues();

   private static RotateMode11[] getValues() {
      return new RotateMode11[]{DEFAULT, NONE, SMOOTH, ONTICK, C06};
   }
}
