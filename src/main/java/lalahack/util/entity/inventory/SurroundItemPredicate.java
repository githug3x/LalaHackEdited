package lalahack.util.entity.inventory;

import java.util.function.Predicate;
import net.minecraft.item.ItemStack;
import lalahack.mod.modules.combat.SurroundModule;
public class SurroundItemPredicate implements Predicate {
   final SurroundModule surroundModule;

   public SurroundItemPredicate(SurroundModule surroundModule2) {
      this.surroundModule = surroundModule2;
   }

   public boolean testSurroundItem(ItemStack stack) {
      return this.surroundModule.isSurroundMaterial(stack);
   }

   @Override
   public boolean test(Object object) {
      return this.testSurroundItem((ItemStack)object);
   }
}
