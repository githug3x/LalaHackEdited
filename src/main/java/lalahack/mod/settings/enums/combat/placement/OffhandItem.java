package lalahack.mod.settings.enums.combat.placement;

public enum OffhandItem {
   OFF, EMPTY, CRYSTAL, TOTEM;
   private static final OffhandItem[] offhandItemArray = getOffhandItems();

   private static OffhandItem[] getOffhandItems() {
      return new OffhandItem[]{OFF, EMPTY, CRYSTAL, TOTEM};
   }
}
