package lalahack.mod.settings.enums.combat.placement;

public enum PlaceSide {
   OUTSIDE, INSIDE;
   private static final PlaceSide[] placeSideArray = buildValuesArray();

   private static PlaceSide[] buildValuesArray() {
      return new PlaceSide[]{OUTSIDE, INSIDE};
   }
}
