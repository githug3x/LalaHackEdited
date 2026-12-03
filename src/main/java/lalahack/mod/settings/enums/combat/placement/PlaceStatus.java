package lalahack.mod.settings.enums.combat.placement;

public enum PlaceStatus {
   SKIPPED, PLACED, PENDING;
   private static final PlaceStatus[] placeStatusArray = getValues();

   private static PlaceStatus[] getValues() {
      return new PlaceStatus[]{SKIPPED, PLACED, PENDING};
   }
}
