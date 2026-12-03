package lalahack.util.types.enums;

public enum VelocityMode {
   MOTION, SYNC, SILENT;
   private static final VelocityMode[] velocityModeArray = getValues();

   private static VelocityMode[] getValues() {
      return new VelocityMode[]{MOTION, SYNC, SILENT};
   }
}
