package lalahack.mod.gui.hud;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.joml.Vector2f;
import lalahack.api.events.render.Render2DEvent;
import lalahack.util.gui.FontRendererUtil;

public final class TotemCountHud extends DraggableHudElement {
   public TotemCountHud() {
      super("Totem", "Displays the number of totems in inventory and offhand.", 18.0F, 18.0F);
      super.positionSetting.setValueSilently(new Vector2f(0.490625F, 0.8962963F));
   }

   @Override
   protected void render(Render2DEvent event) {
      this.setAmount3(18.0F);
      this.setAmount4(18.0F);
      super.render(event);
      if (!isNotInGame()) {
         int index = (int)this.getResolvedX();
         int index2 = (int)this.getResolvedY();
         ItemStack stack = new ItemStack(Items.TOTEM_OF_UNDYING);
         event.getContext().drawItem(stack, index, index2);
         String text = Integer.toString(this.countTotems());
         float value = (float)index + 19.0F - (float)FontRendererUtil.getWidth(text);
         float value2 = (float)index2 + 11.0F;
         FontRendererUtil.drawText(event.getContext(), text, (double)value, (double)value2, -1, true);
      }
   }

   private int countTotems() {
      int index = mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING) ? mc.player.getOffHandStack().getCount() : 0;

      for (int i = 0; i < 36; i++) {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (stack.isOf(Items.TOTEM_OF_UNDYING)) {
            index += stack.getCount();
         }
      }

      return index;
   }
}
