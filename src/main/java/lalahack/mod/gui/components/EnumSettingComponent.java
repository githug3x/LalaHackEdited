package lalahack.mod.gui.components;

import java.awt.Color;
import java.util.Locale;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.util.Formatting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.sound.SoundEvents;
import lalahack.mod.gui.clickgui.ClickGuiPanel;
import lalahack.mod.gui.clickgui.ClickGuiScreen;
import lalahack.mod.modules.client.ClickGuiModule;
import lalahack.mod.settings.enums.general.EasingFunction2;
import lalahack.mod.settings.enums.render.Interpolation;
import lalahack.util.misc.support.AnimatedFloat;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.render.graphics.ScissorStack;
import lalahack.util.types.settings.Setting;
public class EnumSettingComponent extends ClickGuiRow {
   public final Setting setting;
   private final AnimatedFloat animatedFloat = new AnimatedFloat(EasingFunction2.OUT_CUBIC, 180.0F);
   private boolean flagValue;

   public EnumSettingComponent(Setting setting2) {
      super(setting2.getDisplayName());
      this.setting = setting2;
      this.height = 11;
   }

   @Override
   public void drawScreen(DrawContext context, int index, int index2, float value) {
      this.updateTooltip(this.setting, index, index2);
      boolean flag = this.isHovering(index, index2);
      Render2DUtil.drawRect(
         context,
         this.amount,
         this.y,
         this.amount + (float)this.countValue,
         this.y + (float)this.height - 0.5F,
         flag ? 587202559 : 184549375
      );
      this.drawText(
         this.setting.getDisplayName() + " " + Formatting.GRAY + this.setting.getEnumName(),
         (double)(this.amount + 3.0F),
         (double)(this.y + 1.5F - (float)ClickGuiScreen.getInstance().getFontOffset() - 6.0F),
         -1
      );
      ClickGuiModule clickGuiModule = ClickGuiModule.getClickGuiModule();
      int index3 = clickGuiModule != null ? ((Color)clickGuiModule.subIndicatorColorSetting.getValue()).getRGB() : -3618616;
      this.drawText(
         this.flagValue ? "-" : "+",
         (double)(this.amount + (float)this.countValue - 6.5F),
         (double)(this.y + 1.5F - (float)ClickGuiScreen.getInstance().getFontOffset() - 6.0F),
         index3
      );
      float value2 = this.getTotalHeight();
      if (!(value2 <= 0.01F)) {
         int index4 = Math.round(this.y + 11.0F);
         int index5 = index4 + Math.max(1, Math.round(value2));
         ScissorStack.pushScissor(context, Math.round(this.amount), index4, Math.round(this.amount + (float)this.countValue), index5);

         try {
            Enum value3 = (Enum)this.setting.getValue();
            float value4 = this.y + 11.0F;

            for (Enum value5 : this.getEnumConstants()) {
               boolean flag2 = value5 == value3;
               boolean flag3 = this.isOptionHovered(index, index2, value4, value2);
               int index6 = flag2 ? 637534207 : (flag3 ? 452984831 : 134217727);
               Render2DUtil.drawRect(context, this.amount, value4, this.amount + (float)this.countValue, value4 + 11.0F - 0.5F, index6);
               if (flag2) {
                  int index7 = lalahack.LaLaHack.themeColor.getAnimatedColor(value4, ((Color)ClickGuiModule.getClickGuiModule().colorSetting.getValue()).getAlpha());
                  Render2DUtil.drawRect(context, this.amount, value4, this.amount + 1.5F, value4 + 11.0F - 0.5F, index7);
               }

               this.drawText(
                  this.formatEnumName(value5),
                  (double)(this.amount + 4.5F),
                  (double)(value4 + 1.5F - (float)ClickGuiScreen.getInstance().getFontOffset() - 6.0F),
                  flag2 ? -1 : -8750464
               );
               value4 += 11.0F;
            }
         } finally {
            ScissorStack.popScissor(context);
         }
      }
   }

   @Override
   public void update() {
      boolean flag = this.setting.isVisible();
      this.setExpanded(!flag);
      if (!flag) {
         this.flagValue = false;
      }
   }

   @Override
   public void mouseClicked(int index, int index2, int index3) {
      float value = this.getTotalHeight();
      if (this.flagValue && index3 == 0 && this.isRowHovered(index, index2, value)) {
         int index4 = (int)(((float)index2 - (this.y + 11.0F)) / 11.0F);
         Enum[] value2 = this.getEnumConstants();
         if (index4 >= 0 && index4 < value2.length) {
            this.setting.setValue(value2[index4]);
            this.flagValue = false;
            this.playClickSound();
         }
      } else if (this.isHovering(index, index2)) {
         if (index3 == 0) {
            this.setting.cycleEnum();
            this.playClickSound();
         } else if (index3 == 1) {
            this.flagValue = !this.flagValue;
            this.playClickSound();
         }
      }
   }

   @Override
   public int getHeight() {
      return 11 + Math.round(this.getTotalHeight());
   }

   @Override
   public boolean getState() {
      return true;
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

   private float getTotalHeight() {
      return (float)(this.getEnumConstants().length * 11) * this.getAnimatedProgress();
   }

   private float getAnimatedProgress() {
      float value = this.flagValue ? 1.0F : 0.0F;
      ClickGuiModule clickGuiModule = ClickGuiModule.getClickGuiModule();
      if (clickGuiModule != null && clickGuiModule.animationSetting.getValue() != Interpolation.NONE) {
         this.animatedFloat.setEasingFunction2(clickGuiModule.animationSetting.getValue() == Interpolation.EXPO ? EasingFunction2.OUT_EXPO : EasingFunction2.OUT_CUBIC);
         return this.animatedFloat.updateTargetAndGet(value);
      } else {
         this.animatedFloat.setValueImmediate(value);
         return value;
      }
   }

   private boolean isRowHovered(int index, int index2, float value) {
      return (float)index >= this.amount
         && (float)index <= this.amount + (float)this.countValue
         && (float)index2 >= this.y + 11.0F
         && (float)index2 < this.y + 11.0F + value;
   }

   private boolean isOptionHovered(int index, int index2, float value, float value2) {
      return this.isRowHovered(index, index2, value2) && (float)index2 >= value && (float)index2 < value + 11.0F;
   }

   private Enum[] getEnumConstants() {
      Enum value = (Enum)this.setting.getValue();
      return value == null ? new Enum[0] : (Enum[])value.getDeclaringClass().getEnumConstants();
   }

   private String formatEnumName(Enum value) {
      String text = value.name().toLowerCase(Locale.ROOT).replace('_', ' ');
      StringBuilder stringBuilder = new StringBuilder(text.length());
      boolean flag = true;

      for (int i = 0; i < text.length(); i++) {
         char ch = text.charAt(i);
         stringBuilder.append(flag ? Character.toUpperCase(ch) : ch);
         flag = ch == ' ';
      }

      return stringBuilder.toString();
   }

   private void playClickSound() {
      mc.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.UI_BUTTON_CLICK, 1.0F));
   }
}
