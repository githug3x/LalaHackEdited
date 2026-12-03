package lalahack.mod.gui.text;

import java.awt.Color;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import lalahack.mod.gui.clickgui.ClickGuiPanel;
import lalahack.mod.gui.clickgui.ClickGuiScreen;
import lalahack.mod.gui.components.ClickGuiRow;
import lalahack.mod.modules.client.ClickGuiModule;
import lalahack.util.gui.FontRendererUtil;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.settings.Setting;
public class ColorSettingComponent extends ClickGuiRow {
   private final Setting setting;
   private boolean flagValue = false;
   private boolean hueBarHovered = false;
   private boolean saturationBrightnessHovered = false;
   private boolean alphaBarHovered = false;
   private boolean copyButtonHovered = false;
   private boolean pasteButtonHovered = false;
   private boolean draggingHue = false;
   private boolean draggingSaturationBrightness = false;
   private boolean draggingAlpha = false;
   private float[] floatArray;

   public ColorSettingComponent(Setting setting2) {
      super(setting2.getDisplayName());
      this.setting = setting2;
      this.countValue = 15;
      this.floatArray = Color.RGBtoHSB(((Color)setting2.getValue()).getRed(), ((Color)setting2.getValue()).getGreen(), ((Color)setting2.getValue()).getBlue(), null);
   }

   @Override
   public void drawScreen(DrawContext context, int index, int index2, float value) {
      this.updateTooltip(this.setting, index, index2);
      Color color = (Color)this.setting.getValue();
      Color color2 = Color.BLACK;
      Color color3 = Color.getHSBColor(this.floatArray[0], 1.0F, 1.0F);
      Render2DUtil.drawRect(
         context,
         this.amount,
         this.y,
         this.amount + (float)this.countValue + 7.4F,
         this.y + (float)this.height - 0.5F,
         !this.isHovering(index, index2) ? 290805077 : -2007673515
      );
      Render2DUtil.drawRect(
         context,
         this.amount + (float)this.countValue - 12.0F,
         this.y + 3.0F,
         this.amount + (float)this.countValue - 3.0F,
         this.y + (float)this.height - 2.5F,
         new Color(color.getRGB(), false).getRGB()
      );
      this.drawText(
         this.setting.getDisplayName(), (double)(this.amount + 2.3F), (double)(this.y - 1.7F - (float)ClickGuiScreen.getInstance().getFontOffset()), -1
      );
      this.drawText(
         this.flagValue ? "-" : "+",
         (double)(this.amount + (float)this.countValue + 0.7F),
         (double)(this.y - 1.7F - (float)ClickGuiScreen.getInstance().getFontOffset()),
         -1
      );
      if (this.flagValue) {
         float value2 = (float)(this.height + 1);
         int index3 = this.countValue + 3;
         int index4 = Math.min(84, index3);
         float value3 = this.amount + 2.0F;
         int index5 = MathHelper.clamp(index - (int)value3, 0, index4);
         int index6 = MathHelper.clamp(index2 - (int)(this.getAmount2() + value2), 0, index4);
         float value4 = Math.max((float)index4 * this.floatArray[0] - 0.5F, 1.0F);
         float value5 = Math.max((float)index4 * this.floatArray[1] - 1.0F, 2.0F);
         float value6 = Math.max((float)index4 * (1.0F - this.floatArray[2]) - 1.0F, 2.0F);
         float value7 = Math.max((float)index4 * ((float)color.getAlpha() / 255.0F) - 0.5F, 1.0F);
         Render2DUtil.drawVerticalGradientRect(context, value3, this.y + value2, value3 + (float)index4, this.y + value2 + (float)index4, Color.WHITE, color3);
         Render2DUtil.drawHorizontalGradientRect(
            context, value3, this.y + value2, value3 + (float)index4, this.y + value2 + (float)index4, new Color(0, 0, 0, 0), Color.BLACK
         );
         Render2DUtil.drawBorder(context, value3, this.y + value2, value3 + (float)index4, this.y + value2 + (float)index4, color2.getRGB(), 1.0F);
         this.saturationBrightnessHovered = this.isHoverBlocked(index, index2, value3, this.y + value2, value3 + (float)index4, this.y + value2 + (float)index4);
         if (value5 < (float)index4 && value6 < (float)index4) {
            Render2DUtil.drawRect(
               context, value3 + value5 - 2.5F, this.y + value2 + value6 - 2.5F, value3 + value5 + 0.5F, this.y + value2 + value6 + 0.5F, color2.getRGB()
            );
            Render2DUtil.drawRect(
               context,
               value3 + value5 - 1.5F,
               this.y + value2 + value6 - 1.5F,
               value3 + value5 - 0.5F,
               this.y + value2 + value6 - 0.5F,
               Color.WHITE.getRGB()
            );
         }

         if (this.draggingSaturationBrightness) {
            this.floatArray[1] = (float)index5 / (float)index4;
            this.floatArray[2] = 1.0F - (float)index6 / (float)index4;
            this.applyHsbColor(this.floatArray);
         }

         value2 += (float)(index4 + 2);
         Render2DUtil.drawVerticalGradientRect(
            context,
            value3,
            this.y + value2,
            value3 + (float)index4,
            this.y + value2 + 8.0F,
            new Color(color.getRed(), color.getGreen(), color.getBlue(), 0),
            new Color(color.getRed(), color.getGreen(), color.getBlue(), 255)
         );
         Render2DUtil.drawBorder(context, value3, this.y + value2, value3 + (float)index4, this.y + value2 + 8.0F, color2.getRGB(), 1.0F);
         this.alphaBarHovered = this.isHoverBlocked(index, index2, value3, this.y + value2, value3 + (float)index4, this.y + value2 + 8.0F);
         Render2DUtil.drawRect(context, value3 + value7 - 1.5F, this.y + value2 - 1.0F, value3 + value7 + 1.5F, this.y + value2 + 9.0F, color2.getRGB());
         Render2DUtil.drawRect(context, value3 + value7 - 0.5F, this.y + value2, value3 + value7 + 0.5F, this.y + value2 + 8.0F, Color.WHITE.getRGB());
         if (this.draggingAlpha) {
            this.setHsbColor(this.floatArray, (int)(255.0F * (float)index5 / (float)index4));
         }

         value2 += 10.0F;

         for (float amount3 = 0.0F; amount3 < (float)index4; amount3 += 0.5F) {
            Render2DUtil.drawRect(
               context,
               value3 + amount3,
               this.y + value2,
               value3 + amount3 + 0.5F,
               this.y + value2 + 8.0F,
               Color.getHSBColor(amount3 / (float)index4, 1.0F, 1.0F).getRGB()
            );
         }

         Render2DUtil.drawBorder(context, value3, this.y + value2, value3 + (float)index4, this.y + value2 + 8.0F, color2.getRGB(), 1.0F);
         this.hueBarHovered = this.isHoverBlocked(index, index2, value3, this.y + value2, value3 + (float)index4, this.y + value2 + 8.0F);
         if (value4 < (float)index4) {
            Render2DUtil.drawRect(context, value3 + value4 - 1.5F, this.y + value2 - 1.0F, value3 + value4 + 1.5F, this.y + value2 + 9.0F, color2.getRGB());
            Render2DUtil.drawRect(context, value3 + value4 - 0.5F, this.y + value2, value3 + value4 + 0.5F, this.y + value2 + 8.0F, Color.WHITE.getRGB());
         }

         if (this.draggingHue) {
            this.floatArray[0] = (float)index5 / (float)index4;
            this.applyHsbColor(this.floatArray);
         }

         value2 += 10.0F;
         int index7 = index3 / 2;
         Render2DUtil.drawRect(
            context,
            value3,
            this.y + value2,
            value3 + (float)index7,
            this.y + value2 + 14.0F,
            this.copyButtonHovered ? lalahack.LaLaHack.themeColor.getAnimatedColor(this.y, ((Color)ClickGuiModule.getClickGuiModule().topColorSetting.getValue()).getAlpha()) : 290805077
         );
         this.drawText(
            "Copy", (double)value3 + (double)index7 / 2.0 - (double)FontRendererUtil.getWidth("Copy") / 2.0, (double)(this.y + value2 + 3.0F), -1
         );
         this.copyButtonHovered = this.isHoverBlocked(index, index2, value3, this.y + value2, value3 + (float)index7, this.y + value2 + 14.0F);
         Render2DUtil.drawRect(
            context,
            value3 + (float)index7 + 1.0F,
            this.y + value2,
            value3 + (float)(index7 * 2) + 1.0F,
            this.y + value2 + 14.0F,
            this.pasteButtonHovered ? lalahack.LaLaHack.themeColor.getAnimatedColor(this.y, ((Color)ClickGuiModule.getClickGuiModule().topColorSetting.getValue()).getAlpha()) : 290805077
         );
         this.drawText(
            "Paste",
            (double)(value3 + (float)index7) + (double)index7 / 2.0 - (double)FontRendererUtil.getWidth("Paste") / 2.0 + 1.0,
            (double)(this.y + value2 + 3.0F),
            -1
         );
         this.pasteButtonHovered = this.isHoverBlocked(
            index, index2, value3 + (float)index7 + 1.0F, this.y + value2, value3 + (float)(index7 * 2) + 1.0F, this.y + value2 + 14.0F
         );
      }
   }

   @Override
   public void mouseClicked(int index, int index2, int index3) {
      if (this.isHovering(index, index2) && index3 == 1) {
         this.flagValue = !this.flagValue;
         mc.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.UI_BUTTON_CLICK, 1.0F));
      }

      if (index3 == 0) {
         if (this.hueBarHovered) {
            this.draggingHue = true;
         }

         if (this.saturationBrightnessHovered) {
            this.draggingSaturationBrightness = true;
         }

         if (this.alphaBarHovered) {
            this.draggingAlpha = true;
         }

         if (this.copyButtonHovered) {
            ClickGuiScreen.setAccentColor((Color)this.setting.getValue());
            mc.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.UI_BUTTON_CLICK, 1.0F));
         }

         if (this.pasteButtonHovered && ClickGuiScreen.getColor() != null) {
            this.setting.setValue(ClickGuiScreen.getColor());
            this.floatArray = Color.RGBtoHSB(
               ((Color)this.setting.getValue()).getRed(),
               ((Color)this.setting.getValue()).getGreen(),
               ((Color)this.setting.getValue()).getBlue(),
               null
            );
            mc.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.UI_BUTTON_CLICK, 1.0F));
         }
      }
   }

   @Override
   public void mouseReleased(int index, int index2, int index3) {
      if (index3 == 0) {
         this.draggingHue = false;
         this.draggingSaturationBrightness = false;
         this.draggingAlpha = false;
      }
   }

   @Override
   public void update() {
      this.setExpanded(!this.setting.isVisible());
   }

   @Override
   public int getHeight() {
      if (!this.flagValue) {
         return 14;
      } else {
         int index = Math.min(84, this.countValue + 3);
         return 14 + index + 8 + 8 + 14 + 8;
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
         && (float)index <= this.getAmount() + (float)this.getCountValue() + 8.0F
         && (float)index2 >= this.getAmount2()
         && (float)index2 < this.getAmount2() + (float)this.height;
   }

   private boolean isHoverBlocked(int index, int index2, float value, float value2, float value3, float value4) {
      for (ClickGuiPanel clickGuiPanel : ClickGuiScreen.getInstance().getListValue()) {
         if (clickGuiPanel.flagValue) {
            return false;
         }
      }

      return value <= (float)index && value2 <= (float)index2 && value3 > (float)index && value4 > (float)index2;
   }

   private void applyHsbColor(float[] values) {
      this.setHsbColor(values, ((Color)this.setting.getValue()).getAlpha());
   }

   private void setHsbColor(float[] values, int index) {
      Color color = new Color(Color.HSBtoRGB(values[0], values[1], values[2]));
      this.setting.setValue(new Color(color.getRed(), color.getGreen(), color.getBlue(), index));
   }
}
