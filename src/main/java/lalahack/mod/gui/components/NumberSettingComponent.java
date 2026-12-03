package lalahack.mod.gui.components;

import java.awt.Color;
import net.minecraft.util.Formatting;
import net.minecraft.client.gui.DrawContext;
import lalahack.mod.gui.clickgui.ClickGuiPanel;
import lalahack.mod.gui.clickgui.ClickGuiScreen;
import lalahack.mod.modules.client.ClickGuiModule;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.settings.Setting;
public class NumberSettingComponent extends ClickGuiRow {
   private final Number number;
   private final Number maxValue;
   private final double ratio;
   public Setting setting;
   private boolean flagValue;
   private boolean dragging;
   private String label = "";

   public NumberSettingComponent(Setting setting2) {
      super(setting2.getDisplayName());
      this.setting = setting2;
      this.number = (Number)setting2.getEffectiveMin();
      this.maxValue = (Number)setting2.getEffectiveMax();
      this.ratio = this.maxValue.doubleValue() - this.number.doubleValue();
      this.height = 11;
   }

   @Override
   public void drawScreen(DrawContext context, int index, int index2, float value) {
      this.updateTooltip(this.setting, index, index2);
      if (!this.flagValue && this.dragging) {
         this.handleMouseDrag(index);
      }

      boolean flag = this.isHovering(index, index2);
      Render2DUtil.drawRect(
         context,
         this.amount,
         this.y,
         this.amount + (float)this.countValue,
         this.y + (float)this.height - 0.5F,
         flag ? 587202559 : 184549375
      );
      float value2 = ((Number)this.setting.getValue()).floatValue() <= this.number.floatValue() ? 0.0F : (float)this.countValue * this.clamp();
      int index3 = lalahack.LaLaHack.themeColor.getAnimatedColor(this.y, ((Color)ClickGuiModule.getClickGuiModule().colorSetting.getValue()).getAlpha());
      Render2DUtil.drawRect(
         context, this.amount, this.y, this.amount + value2, this.y + (float)this.height - 0.5F, index3 & 16777215 | 855638016
      );
      if (value2 > 1.0F) {
         Render2DUtil.drawRect(context, this.amount + value2 - 1.0F, this.y, this.amount + value2, this.y + (float)this.height - 0.5F, index3);
      }

      String text = this.flagValue
         ? this.label + StringSettingComponent.getCursorBlink()
         : String.valueOf(this.setting.getValue() instanceof Float ? this.setting.getValue() : ((Number)this.setting.getValue()).doubleValue());
      this.drawText(
         this.setting.getDisplayName() + " " + Formatting.GRAY + text,
         (double)(this.amount + 3.0F),
         (double)(this.y + 1.5F - (float)ClickGuiScreen.getInstance().getFontOffset() - 6.0F),
         -1
      );
   }

   @Override
   public int getHeight() {
      return 11;
   }

   @Override
   public void mouseClicked(int index, int index2, int index3) {
      if (index3 == 1 && this.isHovering(index, index2)) {
         this.dragging = false;
         this.flagValue = true;
         this.label = String.valueOf(this.setting.getValue());
      } else {
         if (index3 == 0 && !this.flagValue && this.isHovering(index, index2)) {
            this.dragging = true;
            this.setValueFromMouseX(index);
         }
      }
   }

   @Override
   public void mouseReleased(int index, int index2, int index3) {
      if (index3 == 0) {
         this.dragging = false;
      }
   }

   @Override
   public void onKeyTyped(String text, int index) {
      if (this.flagValue && text.length() == 1 && "0123456789+-.eE".indexOf(text.charAt(0)) >= 0) {
         this.label = this.label + text;
      }
   }

   @Override
   public boolean onKeyPressed(int index) {
      if (!this.flagValue) {
         return false;
      } else {
         if (index != 257 && index != 335) {
            if (index == 259) {
               if (!this.label.isEmpty()) {
                  this.label = this.label.substring(0, this.label.length() - 1);
               }
            } else if (index == 256) {
               this.flagValue = false;
            }
         } else {
            if (this.label.isBlank()) {
               this.setting.reset();
               this.flagValue = false;
               return true;
            }

            try {
               this.applyValue(Double.parseDouble(this.label), false);
               this.flagValue = false;
            } catch (NumberFormatException numberFormatException) {
            }
         }

         return true;
      }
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

   @Override
   public void update() {
      this.setExpanded(!this.setting.isVisible());
   }

   private void handleMouseDrag(int index) {
      this.setValueFromMouseX(index);
   }

   private void setValueFromMouseX(int index) {
      double value = Math.max(0.0, Math.min(1.0, ((double)index - (double)this.amount) / (double)this.countValue));
      double value2 = this.number.doubleValue() + this.ratio * value;
      this.applyValue(value2, true);
   }

   private void applyValue(double value, boolean flag) {
      double value2 = flag ? this.snapToStep(value) : value;
      if (this.setting.getValue() instanceof Double) {
         this.setting.setValue(value2);
      } else if (this.setting.getValue() instanceof Float) {
         this.setting.setValue((float)value2);
      } else if (this.setting.getValue() instanceof Integer) {
         this.setting.setValue((int)Math.round(value2));
      } else if (this.setting.getValue() instanceof Long) {
         this.setting.setValue(Math.round(value2));
      } else if (this.setting.getValue() instanceof Short) {
         this.setting.setValue((short)((int)Math.round(value2)));
      } else if (this.setting.getValue() instanceof Byte) {
         this.setting.setValue((byte)((int)Math.round(value2)));
      }
   }

   private double snapToStep(double value) {
      Number number3 = (Number)this.setting.getStep();
      if (number3 != null && !(number3.doubleValue() <= 0.0)) {
         double value2 = this.number.doubleValue();
         double value3 = this.maxValue.doubleValue();
         double value4 = value2 + (double)Math.round((value - value2) / number3.doubleValue()) * number3.doubleValue();
         return Math.max(value2, Math.min(value3, value4));
      } else {
         return (double)Math.round(10.0 * value) / 10.0;
      }
   }

   private float getSliderRange() {
      return this.maxValue.floatValue() - this.number.floatValue();
   }

   private float getRelativeValue() {
      return ((Number)this.setting.getValue()).floatValue() - this.number.floatValue();
   }

   private float clamp() {
      return Math.clamp(this.getRelativeValue() / this.getSliderRange(), 0.0F, 1.0F);
   }
}
