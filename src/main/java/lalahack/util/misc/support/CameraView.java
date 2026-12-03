package lalahack.util.misc.support;

public enum CameraView {
   VIEW, FEET;
   private static final CameraView[] cameraViewArray = buildValuesArray();

   private static CameraView[] buildValuesArray() {
      return new CameraView[]{VIEW, FEET};
   }
}
