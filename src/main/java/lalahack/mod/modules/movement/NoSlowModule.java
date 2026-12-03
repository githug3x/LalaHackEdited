package lalahack.mod.modules.movement;

import bichi.event.system.Subscribe;
import net.minecraft.item.ItemStack;
import net.minecraft.component.DataComponentTypes;
import lalahack.api.events.render.ItemSlowdownEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;
public class NoSlowModule extends Module {
   public final Setting<Boolean> swordSetting = this.addBoolean("Sword", true);
   public final Setting<Boolean> foodSetting = this.addBoolean("Food", true);

   public NoSlowModule() {
      super("NoSlow", "Disables consumable slowdown", Category.MOVEMENT);
   }

   @Subscribe
   public void onItemSlowdownEvent(ItemSlowdownEvent itemSlowdownEvent) {
      if (!isNotInGame() && mc.player.isUsingItem()) {
         ItemStack stack = mc.player.getActiveItem();
         boolean flag = stack.contains(DataComponentTypes.WEAPON);
         boolean flag2 = stack.contains(DataComponentTypes.FOOD);
         if (flag && (Boolean)this.swordSetting.getValue() || flag2 && (Boolean)this.foodSetting.getValue()) {
            itemSlowdownEvent.setAmount(1.0F);
         }
      }
   }
}
