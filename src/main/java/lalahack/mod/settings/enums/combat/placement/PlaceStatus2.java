package lalahack.mod.settings.enums.combat.placement;

public enum PlaceStatus2 {
   SKIPPED, PLACED, PENDING;
   private static final PlaceStatus2[] placeStatus2Array = getAllValues();

   private static PlaceStatus2[] getAllValues() {
      return new PlaceStatus2[]{SKIPPED, PLACED, PENDING};
   }
}
