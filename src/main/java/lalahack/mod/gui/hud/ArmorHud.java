package lalahack.mod.gui.hud;

import java.awt.Color;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import org.joml.Vector2f;
import lalahack.api.events.render.Render2DEvent;
import lalahack.util.gui.FontRendererUtil;
import lalahack.util.types.settings.Setting;

public final class ArmorHud extends DraggableHudElement {
   private static final EquipmentSlot[] equipmentSlotArray = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   public final Setting<Boolean> durabilitySetting = this.addBoolean("Durability", true);
   public final Setting<Boolean> shadowSetting = this.addBoolean("Shadow", true);

   public ArmorHud() {
      super("Armor", "Displays worn armor and durability.", 80.0F, 26.0F);
      super.positionSetting.setValueSilently(new Vector2f(0.515625F, 0.8785186F));
   }

   @Override
   protected void render(Render2DEvent event) {
      this.setAmount3(80.0F);
      this.setAmount4(this.durabilitySetting.getValue() ? 26.0F : 18.0F);
      super.render(event);
      if (!isNotInGame()) {
         int index = (int)this.getResolvedX();
         int index2 = (int)this.getResolvedY();

         for (int i = 0; i < equipmentSlotArray.length; i++) {
            ItemStack stack = mc.player.getEquippedStack(equipmentSlotArray[i]);
            if (!stack.isEmpty()) {
               int index3 = index + i * 20;
               event.getContext().drawItem(stack, index3, index2);
               event.getContext().drawStackOverlay(mc.textRenderer, stack, index3, index2);
               if ((Boolean)this.durabilitySetting.getValue() && stack.isDamageable()) {
                  int index4 = Math.round((float)(stack.getMaxDamage() - stack.getDamage()) * 100.0F / (float)stack.getMaxDamage());
                  float value = Math.max(0.0F, Math.min(1.0F, (float)index4 / 100.0F)) / 3.0F;
                  int index5 = Color.HSBtoRGB(value, 0.92F, 1.0F) | 0xFF000000;
                  FontRendererUtil.drawText(
                     event.getContext(), index4 + "%", (double)index3, (double)((float)index2 + 17.0F), index5, (Boolean)this.shadowSetting.getValue()
                  );
               }
            }
         }
      }
   }
}
