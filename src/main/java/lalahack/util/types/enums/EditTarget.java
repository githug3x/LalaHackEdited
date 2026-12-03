package lalahack.util.types.enums;

public enum EditTarget {
   COLOR, ANIMATION;
   private static final EditTarget[] editTargetArray = buildValuesArray();

   private static EditTarget[] buildValuesArray() {
      return new EditTarget[]{COLOR, ANIMATION};
   }
}
