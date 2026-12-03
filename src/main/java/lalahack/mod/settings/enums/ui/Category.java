package lalahack.mod.settings.enums.ui;

public enum Category {
   COMBAT("Combat"), MISC("Misc"), RENDER("Render"), MOVEMENT("Movement"), PLAYER("Player"), CLIENT("Client"), HUD("Hud");
   private final String label;
   private static final Category[] categoryArray = getAllCategories();

   private Category(String text) {
      this.label = text;
   }

   public String getLabel() {
      return this.label;
   }

   private static Category[] getAllCategories() {
      return new Category[]{COMBAT, MISC, RENDER, MOVEMENT, PLAYER, CLIENT, HUD};
   }
}
