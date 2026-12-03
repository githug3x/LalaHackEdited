package lalahack.mod.gui.components;

import java.awt.Color;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.sound.SoundEvents;
import lalahack.mod.gui.clickgui.ClickGuiPanel;
import lalahack.mod.gui.clickgui.ClickGuiScreen;
import lalahack.mod.gui.clickgui.DescriptionTooltip;
import lalahack.mod.modules.client.ClickGuiModule;
import lalahack.util.gui.FontRendererUtil;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.render.effects.RenderStyle;
import lalahack.util.types.settings.Setting;
public class ClickGuiRow extends ClickGuiComponent {
   private boolean flagValue;

   public ClickGuiRow(String text) {
      super(text);
      this.height = 12;
   }

   @Override
   public void drawScreen(DrawContext context, int index, int index2, float value) {
      boolean flag = this.isHovering(index, index2);
      ClickGuiModule clickGuiModule = ClickGuiModule.getClickGuiModule();
      Color color = clickGuiModule != null ? (Color)clickGuiModule.moduleColorSetting.getValue() : new Color(0, 0, 0, 0);
      int index3 = flag ? Math.min(255, color.getAlpha() + 30) : color.getAlpha();
      int index4 = this.withSearchAlpha(new Color(color.getRed(), color.getGreen(), color.getBlue(), index3).getRGB());
      Render2DUtil.drawRect(context, this.amount, this.y, this.amount + (float)this.countValue, this.y + (float)this.height - 0.5F, index4);
      if (this.getState() && clickGuiModule != null) {
         Color color2 = (Color)clickGuiModule.activeColorSetting.getValue();
         int index5 = flag ? Math.min(255, color2.getAlpha() + 25) : color2.getAlpha();
         if (clickGuiModule.renderModeSetting.getValue() == RenderStyle.FILL) {
            int index6 = this.withSearchAlpha(new Color(color2.getRed(), color2.getGreen(), color2.getBlue(), index5).getRGB());
            Render2DUtil.drawRect(
               context, this.amount, this.y, this.amount + (float)this.countValue, this.y + (float)this.height - 0.5F, index6
            );
         } else {
            Color color3 = new Color(color2.getRed(), color2.getGreen(), color2.getBlue(), index5);
            Color color4 = new Color(color2.getRed(), color2.getGreen(), color2.getBlue(), 0);
            float value2 = ((Double)clickGuiModule.fadeLengthSetting.getValue()).floatValue();
            float value3 = this.amount + (float)this.countValue * value2;
            Render2DUtil.drawVerticalGradientRect(context, this.amount, this.y, value3, this.y + (float)this.height - 0.5F, color3, color4);
            int index7 = Math.min(255, index5 + 40);
            int index8 = this.withSearchAlpha(new Color(color2.getRed(), color2.getGreen(), color2.getBlue(), index7).getRGB());
            Render2DUtil.drawRect(context, this.amount, this.y, this.amount + 1.5F, this.y + (float)this.height - 0.5F, index8);
         }
      }

      int index9;
      if (this.getState()) {
         index9 = clickGuiModule != null ? ((Color)clickGuiModule.enabledTextSetting.getValue()).getRGB() : -1;
      } else {
         index9 = clickGuiModule != null ? ((Color)clickGuiModule.disabledTextSetting.getValue()).getRGB() : (flag ? -3092272 : -7434605);
      }

      index9 = this.withSearchTextAlpha(index9);
      float value4;
      if (clickGuiModule != null && (Boolean)clickGuiModule.centerTextSetting.getValue()) {
         float value5 = (float)FontRendererUtil.getWidth(this.getName());
         value4 = this.amount + ((float)this.countValue - value5) / 2.0F;
      } else {
         value4 = this.amount + 3.5F;
      }

      this.drawText(this.getName(), (double)value4, (double)(this.y + 2.0F - (float)ClickGuiScreen.getInstance().getFontOffset() - 6.0F), index9);
   }

   protected int getSearchAlpha() {
      return 255;
   }

   protected int withSearchTextAlpha(int index) {
      return this.withSearchAlpha(index);
   }

   protected int withSearchAlpha(int index) {
      int index2 = (index >>> 24) * this.getSearchAlpha() / 255;
      return index & 16777215 | index2 << 24;
   }

   @Override
   public void mouseClicked(int index, int index2, int index3) {
      if (index3 == 0 && this.isHovering(index, index2)) {
         this.onRowClick();
      }
   }

   public void onRowClick() {
      this.flagValue = !this.flagValue;
      this.toggle();
      mc.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.UI_BUTTON_CLICK, 1.0F));
   }

   public void toggle() {
   }

   public boolean getState() {
      return this.flagValue;
   }

   protected final void updateTooltip(Setting setting, int index, int index2) {
      if (this.isHovering(index, index2)) {
         DescriptionTooltip.setTooltipText(setting.getDescriptionText());
      }
   }

   @Override
   public int getHeight() {
      return 12;
   }

   @Override
   public boolean isHovering(int index, int index2) {
      for (ClickGuiPanel clickGuiPanel : ClickGuiScreen.getInstance().getListValue()) {
         if (clickGuiPanel.flagValue) {
            return false;
         }
      }

      return (float)index >= this.getAmount()
         && (float)index <= this.getAmount() + (float)this.getCountValue()
         && (float)index2 >= this.getAmount2()
         && (float)index2 < this.getAmount2() + (float)this.height;
   }
}
