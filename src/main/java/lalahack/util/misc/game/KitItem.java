package lalahack.util.misc.game;

public enum KitItem {
   Crystal, TurtlePotion, ExpBottle, Cobweb, Totem, NetheriteHelmet, NetheriteChestplate, NetheriteLeggings, NetheriteBoots, ShulkerBox;
   private static final KitItem[] kitItemArray = getAllItems();

   private static KitItem[] getAllItems() {
      return new KitItem[]{
         Crystal, TurtlePotion, ExpBottle, Cobweb, Totem, NetheriteHelmet, NetheriteChestplate, NetheriteLeggings, NetheriteBoots, ShulkerBox
      };
   }
}
