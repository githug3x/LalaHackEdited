package lalahack.mod.settings.enums.combat.placement;

public enum OffhandItem2 {
   OFF, EMPTY, CRYSTAL, TOTEM;
   private static final OffhandItem2[] offhandItem2Array = getAllModes();

   private static OffhandItem2[] getAllModes() {
      return new OffhandItem2[]{OFF, EMPTY, CRYSTAL, TOTEM};
   }
}
