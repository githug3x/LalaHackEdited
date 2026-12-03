package lalahack.mod.gui.clickgui;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.sound.SoundEvents;
import lalahack.mod.gui.components.ClickGuiComponent;
import lalahack.mod.gui.components.ClickGuiRow;
import lalahack.mod.gui.render.RoundedBlurRenderer;
import lalahack.mod.modules.client.ClickGuiModule;
import lalahack.mod.settings.enums.general.EasingFunction2;
import lalahack.mod.settings.enums.render.Interpolation;
import lalahack.mod.settings.enums.ui.Configurable;
import lalahack.util.gui.FontRendererUtil;
import lalahack.util.misc.support.AnimatedFloat;
import lalahack.util.misc.support.InterpolationSwitchMap;
import lalahack.util.render.cache.RainbowColorUtil;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.render.graphics.ScissorStack;
public class ClickGuiPanel extends Configurable {
   protected DrawContext context;
   private final List<ClickGuiComponent> listValue = new ArrayList<>();
   public boolean flagValue;
   private int countValue;
   private int posY;
   private int dragStartX;
   private int dragStartY;
   private int panelWidth;
   private int headerHeight;
   private boolean expanded;
   private boolean manuallyExpanded = false;
   private final AnimatedFloat animatedFloat = new AnimatedFloat(EasingFunction2.OUT_CUBIC, 220.0F);

   public ClickGuiPanel(String text, int index, int index2, boolean flag) {
      super(text);
      this.countValue = index;
      this.posY = index2;
      this.panelWidth = 90;
      this.headerHeight = 13;
      this.expanded = flag;
   }

   private void updatePosition(int index, int index2) {
      if (this.flagValue) {
         this.countValue = this.dragStartX + index;
         this.posY = this.dragStartY + index2;
      }
   }

   public void render(DrawContext context2, int index, int index2, float value) {
      this.context = context2;
      this.updatePosition(index, index2);
      ClickGuiModule clickGuiModule = ClickGuiModule.getClickGuiModule();
      float value2 = this.getContentHeight();
      float value3 = this.calcAnimationProgress(clickGuiModule);
      float value4 = value2 * value3;
      int index3 = Math.max(1, Math.round((float)this.headerHeight + value4));
      if (value4 > 0.01F) {
         int index4 = ((Color)clickGuiModule.backgroundColorSetting.getValue()).getRGB();
         if ((Boolean)clickGuiModule.blurSetting.getValue()) {
            RoundedBlurRenderer.drawBlurredRect(
               context2,
               (Integer)clickGuiModule.blurRadiusSetting.getValue(),
               this.countValue,
               this.posY,
               this.panelWidth,
               index3,
               index4,
               (float)((Integer)clickGuiModule.blurStrengthSetting.getValue()).intValue() / 100.0F
            );
         } else {
            Render2DUtil.drawRect(
               context2, (float)this.countValue, (float)this.posY, (float)(this.countValue + this.panelWidth), (float)(this.posY + index3), index4
            );
         }
      }

      int index5 = clickGuiModule.rainbowSetting.getValue()
         ? RainbowColorUtil.getRainbowColor((Integer)clickGuiModule.delaySetting.getValue()).getRGB()
         : ((Color)clickGuiModule.topColorSetting.getValue()).getRGB();
      Render2DUtil.drawRect(
         context2, (float)this.countValue, (float)this.posY, (float)(this.countValue + this.panelWidth), (float)(this.posY + this.headerHeight), index5
      );
      float value5 = (float)this.countValue + 4.0F;
      if ((Boolean)clickGuiModule.centerTextSetting.getValue()) {
         float value6 = (float)FontRendererUtil.getWidth(this.getName());
         value5 = (float)this.countValue + ((float)this.panelWidth - value6) / 2.0F;
      }

      this.drawText(this.getName(), (double)value5, (double)((float)this.posY + 2.0F - (float)ClickGuiScreen.getInstance().getFontOffset() - 6.0F), -1);
      if (this.isClientPanel() && value4 > 0.01F) {
         int index6 = this.posY + this.headerHeight + 1;
         int index7 = ClickGuiScreen.getInstance().isFlagValue() ? -1439682492 : 1998594091;
         Render2DUtil.drawRect(context2, (float)(this.countValue + 2), (float)index6, (float)(this.countValue + this.panelWidth - 2), (float)(index6 + 14 - 1), index7);
         String text = ClickGuiScreen.getInstance().getLabel();
         String text2 = text.isEmpty() ? "Search..." : text;
         int index8 = text.isEmpty() ? -7829361 : -1;
         this.drawText(text2, (double)(this.countValue + 5), (double)((float)index6 + 2.0F - (float)ClickGuiScreen.getInstance().getFontOffset() - 6.0F), index8);
         if (ClickGuiScreen.getInstance().isFlagValue()) {
            int index9 = this.countValue + 5 + FontRendererUtil.getWidth(text2);
            Render2DUtil.drawRect(
               context2, (float)index9, (float)(index6 + 3), (float)(index9 + 1), (float)(index6 + 14 - 3), ((Color)clickGuiModule.colorSetting.getValue()).getRGB()
            );
         }
      }

      if (value4 > 0.01F) {
         int index10 = this.posY + this.headerHeight;
         int index11 = index10 + Math.max(1, Math.round(value4));
         int index12 = index10 - Math.max(2, ClickGuiScreen.getInstance().getFontOffset());
         ScissorStack.pushScissor(context2, this.countValue, index12, this.countValue + this.panelWidth, index11);

         for (ClickGuiComponent clickGuiComponent : this.getListValue()) {
            if (!clickGuiComponent.isFlagValue()) {
               clickGuiComponent.drawScreen(context2, index, index2, value);
            }
         }

         ScissorStack.popScissor(context2);
      }

      if (value4 > 0.01F && (Boolean)clickGuiModule.outlineSetting.getValue()) {
         Render2DUtil.drawBorder(
            context2,
            (float)this.countValue,
            (float)this.posY,
            (float)(this.countValue + this.panelWidth),
            (float)(this.posY + index3),
            ((Color)clickGuiModule.outlineColorSetting.getValue()).getRGB(),
            1.0F
         );
      }
   }

   public void onMouseClicked(int index, int index2, int index3) {
      if (index3 == 0 && this.isMouseOverHeader(index, index2)) {
         this.dragStartX = this.countValue - index;
         this.dragStartY = this.posY - index2;
         ClickGuiScreen.getInstance().getListValue().forEach(ClickGuiPanel::resetDragState);
         this.flagValue = true;
      } else if (index3 == 1 && this.isMouseOverHeader(index, index2)) {
         this.expanded = !this.expanded;
         mc.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.UI_BUTTON_CLICK, 1.0F));
      } else if (this.expanded) {
         if (this.isOverContentArea(index, index2)) {
            this.getContentHeight();

            for (ClickGuiComponent clickGuiComponent : this.getListValue()) {
               if (!clickGuiComponent.isFlagValue() && isMouseOverComponent(clickGuiComponent, index, index2)) {
                  clickGuiComponent.mouseClicked(index, index2, index3);
                  return;
               }
            }
         }
      }
   }

   public void onMouseReleased(int index, int index2, int index3) {
      if (index3 == 0) {
         this.flagValue = false;
      }

      if (this.expanded) {
         this.getListValue().forEach(component -> forwardMouseReleased(index, index2, index3, component));
      }
   }

   public void onKeyTyped(String text, int index) {
      if (this.expanded) {
         this.getListValue().forEach(component -> forwardKeyTyped(text, index, component));
      }
   }

   public boolean onKeyPressed(int index) {
      if (!this.expanded) {
         return false;
      } else {
         for (ClickGuiComponent clickGuiComponent : this.getListValue()) {
            if (!clickGuiComponent.isFlagValue() && clickGuiComponent.onKeyPressed(index)) {
               return true;
            }
         }

         return false;
      }
   }

   public void addRow(ClickGuiRow clickGuiRow) {
      this.listValue.add(clickGuiRow);
   }

   public int getCountValue() {
      return this.countValue;
   }

   public void setCountValue(int index) {
      this.countValue = index;
   }

   public int getCountValue2() {
      return this.posY;
   }

   public void setCountValue2(int index) {
      this.posY = index;
   }

   public int getCountValue5() {
      return this.panelWidth;
   }

   public void setCountValue5(int index) {
      this.panelWidth = index;
   }

   public int getCountValue6() {
      return this.headerHeight;
   }

   public void setCountValue6(int index) {
      this.headerHeight = index;
   }

   public boolean isFlagValue3() {
      return this.manuallyExpanded;
   }

   public void setFlagValue3(boolean flag) {
      this.manuallyExpanded = flag;
   }

   public boolean isFlagValue2() {
      return this.expanded;
   }

   public void setFlagValue2(boolean flag) {
      this.expanded = flag;
   }

   public final List<ClickGuiComponent> getListValue() {
      return this.listValue;
   }

   public boolean isMouseOverHeader(int index, int index2) {
      return index >= this.getCountValue()
         && index <= this.getCountValue() + this.getCountValue5()
         && index2 >= this.getCountValue2()
         && index2 <= this.getCountValue2() + this.getCountValue6();
   }

   public boolean isClientPanel() {
      return "Client".equalsIgnoreCase(this.getName());
   }

   public boolean isOverSearchBar(int index, int index2) {
      if (this.isClientPanel() && this.expanded) {
         int index3 = this.posY + this.headerHeight + 1;
         return index >= this.countValue + 2 && index <= this.countValue + this.panelWidth - 2 && index2 >= index3 && index2 < index3 + 14;
      } else {
         return false;
      }
   }

   private int getSearchHeightOffset() {
      return this.isClientPanel() && this.expanded ? 14 : 0;
   }

   private float getContentHeight() {
      float value = (float)(this.getCountValue2() + this.getCountValue6()) + 1.0F + (float)this.getSearchHeightOffset();

      for (ClickGuiComponent clickGuiComponent : this.getListValue()) {
         clickGuiComponent.update();
         if (!clickGuiComponent.isFlagValue()) {
            clickGuiComponent.setPosition((float)this.countValue + 1.5F, value);
            clickGuiComponent.setCountValue(this.getCountValue5() - 3);
            value += (float)clickGuiComponent.getHeight() + 0.5F;
         }
      }

      return Math.max(0.0F, value - (float)(this.getCountValue2() + this.getCountValue6()));
   }

   private boolean isOverContentArea(int index, int index2) {
      float value = this.getContentHeight() * this.calcAnimationProgress(ClickGuiModule.getClickGuiModule());
      int index3 = this.posY + this.headerHeight;
      return index >= this.countValue && index <= this.countValue + this.panelWidth && index2 >= index3 && (float)index2 < (float)index3 + value;
   }

   private static boolean isMouseOverComponent(ClickGuiComponent clickGuiComponent, int index, int index2) {
      return (float)index >= clickGuiComponent.getAmount()
         && (float)index <= clickGuiComponent.getAmount() + (float)clickGuiComponent.getCountValue()
         && (float)index2 >= clickGuiComponent.getAmount2()
         && (float)index2 < clickGuiComponent.getAmount2() + (float)clickGuiComponent.getHeight();
   }

   private float calcAnimationProgress(ClickGuiModule clickGuiModule) {
      float value = this.expanded ? 1.0F : 0.0F;
      switch (InterpolationSwitchMap.intArray[((Interpolation)clickGuiModule.animationSetting.getValue()).ordinal()]) {
         case 1:
            this.animatedFloat.setValueImmediate(value);
            return value;
         case 2:
            this.animatedFloat.setEasingFunction2(EasingFunction2.OUT_EXPO);
            break;
         case 3:
            this.animatedFloat.setEasingFunction2(EasingFunction2.OUT_CUBIC);
      }

      return this.animatedFloat.updateTargetAndGet(value);
   }

   protected void drawText(String text, double value, double value2, Color color) {
      this.drawText(text, value, value2, color.hashCode());
   }

   protected void drawText(String text, double value, double value2, int index) {
      FontRendererUtil.drawText(this.context, text, value, value2, index, false);
   }

   private static void forwardKeyTyped(String text, int index, ClickGuiComponent clickGuiComponent) {
      clickGuiComponent.onKeyTyped(text, index);
   }

   private static void forwardMouseReleased(int index, int index2, int index3, ClickGuiComponent clickGuiComponent) {
      clickGuiComponent.mouseReleased(index, index2, index3);
   }

   private static void resetDragState(ClickGuiPanel clickGuiPanel) {
      if (clickGuiPanel.flagValue) {
         clickGuiPanel.flagValue = false;
      }
   }
}
