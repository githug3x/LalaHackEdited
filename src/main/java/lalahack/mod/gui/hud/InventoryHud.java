package lalahack.mod.gui.hud;

import java.awt.Color;
import net.minecraft.item.ItemStack;
import net.minecraft.client.gui.DrawContext;
import org.joml.Vector2f;
import lalahack.api.events.render.Render2DEvent;
import lalahack.mod.gui.render.RoundedBlurRenderer;
import lalahack.mod.gui.render.RoundedRectRenderer;
import lalahack.util.network.ProtocolStyle;
import lalahack.util.types.settings.Setting;

public final class InventoryHud extends DraggableHudElement {
   public final Setting<Boolean> backgroundSetting = this.addBoolean("Background", true);
   public final Setting<Color> bgColorSetting = this.addColor("BgColor", 0, 0, 0, 100);
   public final Setting<ProtocolStyle> modeSetting = this.addEnum("Mode", ProtocolStyle.LEGACY);
   public final Setting<Double> bgRadiusSetting = this.addNumber("BgRadius", Double.valueOf(6.0), Double.valueOf(0.0), Double.valueOf(16.0), Double.valueOf(0.5));
   public final Setting<Boolean> blurSetting = this.addBoolean("Blur", true);
   public final Setting<Integer> blurRadiusSetting = this.addNumber("BlurRadius", Integer.valueOf(1), Integer.valueOf(1), Integer.valueOf(20));
   public final Setting<Integer> blurStrengthSetting = this.addNumber("BlurStrength", Integer.valueOf(100), Integer.valueOf(0), Integer.valueOf(100));
   public final Setting<Boolean> outlineSetting = this.addBoolean("Outline", true);
   public final Setting<Color> outlineColorSetting = this.addColor("OutlineColor", 116, 222, 222, 255);

   public InventoryHud() {
      super("Inventory", "Displays the player inventory.", 166.0F, 58.0F);
      this.positionSetting.setValueSilently(new Vector2f(0.82604164F, 0.42407408F));
      this.bgColorSetting.setParent(this.backgroundSetting);
      this.bgRadiusSetting.setVisibility(this::bgRadiusVisible);
      this.blurRadiusSetting.setParent(this.blurSetting);
      this.blurStrengthSetting.setParent(this.blurSetting);
      this.outlineColorSetting.setParent(this.outlineSetting);
   }

   @Override
   protected void render(Render2DEvent event) {
      short value = 166;
      byte value2 = 58;
      this.setAmount3(166.0F);
      this.setAmount4(58.0F);
      super.render(event);
      if (!isNotInGame()) {
         int index = (int)this.getResolvedX();
         int index2 = (int)this.getResolvedY();
         DrawContext context = event.getContext();
         int index3 = this.backgroundSetting.getValue() ? ((Color)this.bgColorSetting.getValue()).getRGB() : 0;
         if ((Boolean)this.backgroundSetting.getValue() && this.modeSetting.getValue() == ProtocolStyle.MODERN) {
            float value3 = ((Double)this.bgRadiusSetting.getValue()).floatValue();
            if ((Boolean)this.blurSetting.getValue()) {
               RoundedBlurRenderer.drawRoundedBlurPanel(
                  context, (Integer)this.blurRadiusSetting.getValue(), (float)index, (float)index2, 166.0F, 58.0F, value3, value3, value3, value3, index3
               );
            } else {
               RoundedRectRenderer.drawRoundedRectCorners(context, (float)index, (float)index2, 166.0F, 58.0F, value3, value3, value3, value3, index3);
            }
         } else if ((Boolean)this.blurSetting.getValue()) {
            float value4 = (float)((Integer)this.blurStrengthSetting.getValue()).intValue() / 100.0F;
            RoundedBlurRenderer.drawBlurredRect(context, (Integer)this.blurRadiusSetting.getValue(), index, index2, value, value2, index3, value4);
         } else if ((Boolean)this.backgroundSetting.getValue()) {
            context.fill(index, index2, index + value, index2 + value2, index3);
         }

         if ((Boolean)this.outlineSetting.getValue()) {
            this.drawBorder(context, index, index2, value, value2, ((Color)this.outlineColorSetting.getValue()).getRGB());
         }

         for (int i = 0; i < 27; i++) {
            int index4 = index + 2 + i % 9 * 18 + 1;
            int index5 = index2 + 2 + i / 9 * 18 + 1;
            this.drawStack(event, mc.player.getInventory().getStack(i + 9), index4, index5);
         }
      }
   }

   private void drawStack(Render2DEvent event, ItemStack stack, int index, int index2) {
      if (!stack.isEmpty()) {
         event.getContext().drawItem(stack, index, index2);
         event.getContext().drawStackOverlay(mc.textRenderer, stack, index, index2);
      }
   }

   private void drawBorder(DrawContext context, int index, int index2, int index3, int index4, int index5) {
      context.fill(index, index2, index + index3, index2 + 1, index5);
      context.fill(index, index2 + index4 - 1, index + index3, index2 + index4, index5);
      context.fill(index, index2 + 1, index + 1, index2 + index4 - 1, index5);
      context.fill(index + index3 - 1, index2 + 1, index + index3, index2 + index4 - 1, index5);
   }

   private boolean bgRadiusVisible(Double value) {
      return this.modeSetting.getValue() == ProtocolStyle.MODERN && (Boolean)this.backgroundSetting.getValue();
   }
}
