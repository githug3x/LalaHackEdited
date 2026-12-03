package lalahack.util.types.enums;

public enum Axis {
   VERTICAL, HORIZONTAL;
   private static final Axis[] axisArray = getAxes();

   private static Axis[] getAxes() {
      return new Axis[]{VERTICAL, HORIZONTAL};
   }
}
