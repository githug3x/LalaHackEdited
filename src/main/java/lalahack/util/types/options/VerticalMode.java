package lalahack.util.types.options;

public enum VerticalMode {
   NONE, MOVE, JUMP;
   private static final VerticalMode[] verticalModeArray = buildValuesArray();

   private static VerticalMode[] buildValuesArray() {
      return new VerticalMode[]{NONE, MOVE, JUMP};
   }
}
