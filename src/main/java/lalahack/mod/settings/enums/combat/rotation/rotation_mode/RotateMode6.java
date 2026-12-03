package lalahack.mod.settings.enums.combat.rotation.rotation_mode;

public enum RotateMode6 {
   DEFAULT, NONE, SMOOTH, ONTICK, C06;
   private static final RotateMode6[] rotateMode6Array = getAllModes();

   private static RotateMode6[] getAllModes() {
      return new RotateMode6[]{DEFAULT, NONE, SMOOTH, ONTICK, C06};
   }
}
