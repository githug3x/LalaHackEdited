package lalahack.util.entity.world;

public enum PlaceContext {
   ITEM, INSIDE_BLOCK;
   private static final PlaceContext[] placeContextArray = buildValuesArray();

   private static PlaceContext[] buildValuesArray() {
      return new PlaceContext[]{ITEM, INSIDE_BLOCK};
   }
}
