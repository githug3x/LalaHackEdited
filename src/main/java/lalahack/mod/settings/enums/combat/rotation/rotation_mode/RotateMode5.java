package lalahack.mod.settings.enums.combat.rotation.rotation_mode;

public enum RotateMode5 {
   DEFAULT, NONE, SMOOTH, ONTICK, C06;
   private static final RotateMode5[] rotateMode5Array = getRotateModes();

   private static RotateMode5[] getRotateModes() {
      return new RotateMode5[]{DEFAULT, NONE, SMOOTH, ONTICK, C06};
   }
}
