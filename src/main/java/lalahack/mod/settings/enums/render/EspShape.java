package lalahack.mod.settings.enums.render;

public enum EspShape {
   Box, Corners;
   private static final EspShape[] espShapeArray = getAllShapes();

   private static EspShape[] getAllShapes() {
      return new EspShape[]{Box, Corners};
   }
}
