package lalahack.util.domain.movement;

public enum RotationMode {
   OFF, NORMAL, SILENT;
   private static final RotationMode[] rotationModeArray = getRotationModes();

   private static RotationMode[] getRotationModes() {
      return new RotationMode[]{OFF, NORMAL, SILENT};
   }
}
