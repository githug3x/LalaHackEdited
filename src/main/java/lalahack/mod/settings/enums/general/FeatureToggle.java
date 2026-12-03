package lalahack.mod.settings.enums.general;

public enum FeatureToggle {
   MAIN, ROTATION, BREAK, PLACE, FACEPLACE, PAUSE, RENDER;
   private static final FeatureToggle[] featureToggleArray = buildValuesArray();

   private static FeatureToggle[] buildValuesArray() {
      return new FeatureToggle[]{MAIN, ROTATION, BREAK, PLACE, FACEPLACE, PAUSE, RENDER};
   }
}
