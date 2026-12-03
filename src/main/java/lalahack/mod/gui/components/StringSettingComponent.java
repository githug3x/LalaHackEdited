package lalahack.mod.gui.components;

import java.awt.Color;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.util.Formatting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.sound.SoundEvents;
import lalahack.mod.gui.clickgui.ClickGuiScreen;
import lalahack.mod.gui.text.TextBuffer;
import lalahack.mod.modules.client.ClickGuiModule;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.helpers.StopwatchTimer;
import lalahack.util.types.settings.Setting;
public class StringSettingComponent extends ClickGuiRow {
   private static final StopwatchTimer stopwatch = new StopwatchTimer();
   private static boolean flagValue;
   private final Setting setting;
   public boolean editing;
   private TextBuffer textBuffer = new TextBuffer("");

   public StringSettingComponent(Setting setting2) {
      super(setting2.getDisplayName());
      this.setting = setting2;
      this.countValue = 15;
   }

   public static String removeLastChar(String text) {
      String text2 = "";
      if (text != null && !text.isEmpty()) {
         text2 = text.substring(0, text.length() - 1);
      }

      return text2;
   }

   @Override
   public void drawScreen(DrawContext context, int index, int index2, float value) {
      this.updateTooltip(this.setting, index, index2);
      Render2DUtil.drawRect(
         context,
         this.amount,
         this.y,
         this.amount + (float)this.countValue + 7.4F,
         this.y + (float)this.height - 0.5F,
         this.getState()
            ? (
               !this.isHovering(index, index2)
                  ? lalahack.LaLaHack.themeColor.getAnimatedColor(this.y, ((Color)ClickGuiModule.getClickGuiModule().colorSetting.getValue()).getAlpha())
                  : lalahack.LaLaHack.themeColor.getAnimatedColor(this.y, ((Color)ClickGuiModule.getClickGuiModule().topColorSetting.getValue()).getAlpha())
            )
            : (!this.isHovering(index, index2) ? 290805077 : -2007673515)
      );
      if (this.editing) {
         this.drawText(
            this.textBuffer.getLabel() + getCursorBlink(),
            (double)(this.amount + 2.3F),
            (double)(this.y - 1.7F - (float)ClickGuiScreen.getInstance().getFontOffset()),
            this.getState() ? -1 : -5592406
         );
      } else {
         this.drawText(
            (
                  this.setting.getName().equals("Buttons")
                     ? "Buttons "
                     : (this.setting.getName().equals("Prefix") ? "Prefix  " + Formatting.GRAY : "")
               )
               + (String)this.setting.getValue(),
            (double)(this.amount + 2.3F),
            (double)(this.y - 1.7F - (float)ClickGuiScreen.getInstance().getFontOffset()),
            this.getState() ? -1 : -5592406
         );
      }
   }

   @Override
   public void mouseClicked(int index, int index2, int index3) {
      super.mouseClicked(index, index2, index3);
      if (this.isHovering(index, index2)) {
         mc.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.UI_BUTTON_CLICK, 1.0F));
      }
   }

   @Override
   public void onKeyTyped(String text, int index) {
      if (this.editing) {
         this.setTextBuffer(this.textBuffer.getLabel() + text);
      }
   }

   @Override
   public boolean onKeyPressed(int index) {
      if (!this.editing) {
         return false;
      } else {
         switch (index) {
            case 257:
               this.commitValue();
            case 259:
               this.setTextBuffer(removeLastChar(this.textBuffer.getLabel()));
            default:
               return true;
         }
      }
   }

   @Override
   public void update() {
      this.setExpanded(!this.setting.isVisible());
   }

   private void commitValue() {
      if (this.textBuffer.getLabel().isEmpty()) {
         this.setting.setValue((String)this.setting.getDefaultValue());
      } else {
         this.setting.setValue(this.textBuffer.getLabel());
      }

      this.setTextBuffer("");
      this.onRowClick();
   }

   @Override
   public void toggle() {
      this.editing = !this.editing;
   }

   @Override
   public boolean getState() {
      return !this.editing;
   }

   public void setTextBuffer(String text) {
      this.textBuffer = new TextBuffer(text);
   }

   public static String getCursorBlink() {
      if (stopwatch.hasElapsed(500L)) {
         flagValue = !flagValue;
         stopwatch.reset();
      }

      return flagValue ? "_" : "";
   }
}
