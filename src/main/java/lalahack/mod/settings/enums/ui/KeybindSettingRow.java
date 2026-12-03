package lalahack.mod.settings.enums.ui;

import java.awt.Color;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.sound.SoundEvents;
import org.lwjgl.glfw.GLFW;
import lalahack.mod.gui.clickgui.ClickGuiScreen;
import lalahack.mod.gui.components.ClickGuiRow;
import lalahack.mod.modules.client.ClickGuiModule;
import lalahack.mod.modules.support.Module;
import lalahack.util.render.effects.Render2DUtil;
import lalahack.util.types.helpers.KeybindUtil;
import lalahack.util.types.options.BindMode;
import lalahack.util.types.settings.Setting;
public class KeybindSettingRow extends ClickGuiRow {
   private final Setting setting;
   public boolean flagValue;

   public KeybindSettingRow(Setting setting2) {
      super(setting2.getDisplayName());
      this.setting = setting2;
      this.countValue = 15;
   }

   @Override
   public void drawScreen(DrawContext context, int index, int index2, float value) {
      this.updateTooltip(this.setting, index, index2);
      ((Color)ClickGuiModule.getClickGuiModule().colorSetting.getValue()).getRGB();
      Render2DUtil.drawRect(
         context,
         this.amount,
         this.y,
         this.amount + (float)this.countValue + 7.4F,
         this.y + (float)this.height - 0.5F,
         this.getState()
            ? (!this.isHovering(index, index2) ? 290805077 : -2007673515)
            : (
               !this.isHovering(index, index2)
                  ? lalahack.LaLaHack.themeColor.getAnimatedColor(this.y, ((Color)ClickGuiModule.getClickGuiModule().colorSetting.getValue()).getAlpha())
                  : lalahack.LaLaHack.themeColor.getAnimatedColor(this.y, ((Color)ClickGuiModule.getClickGuiModule().topColorSetting.getValue()).getAlpha())
            )
      );
      boolean flag = this.handleKeyPress(index, index2);
      if (this.flagValue) {
         this.drawText(
            "Press a Key...", (double)(this.amount + 2.3F), (double)(this.y - 1.7F - (float)ClickGuiScreen.getInstance().getFontOffset()), -1
         );
      } else if (flag) {
         Module module = this.setting.getOwner() instanceof Module module2 ? module2 : null;
         if (module == null) {
            this.drawText(
               this.setting.getDisplayName(),
               (double)(this.amount + 2.3F),
               (double)(this.y - 1.7F - (float)ClickGuiScreen.getInstance().getFontOffset()),
               -1
            );
         } else {
            int index3 = module.getBindMode() == BindMode.TOGGLE ? -1 : -8947849;
            int index4 = module.getBindMode() == BindMode.HOLD ? -1 : -8947849;
            this.drawText("Toggle", (double)(this.amount + 2.3F), (double)(this.y - 1.7F - (float)ClickGuiScreen.getInstance().getFontOffset()), index3);
            this.drawText("Hold", (double)(this.amount + 38.0F), (double)(this.y - 1.7F - (float)ClickGuiScreen.getInstance().getFontOffset()), index4);
         }
      } else {
         String text = KeybindUtil.getKeybindName((Keybind)this.setting.getValue());
         this.drawText(
            this.setting.getDisplayName() + " " + text,
            (double)(this.amount + 2.3F),
            (double)(this.y - 1.7F - (float)ClickGuiScreen.getInstance().getFontOffset()),
            this.getState() ? -1 : -5592406
         );
      }
   }

   @Override
   public void update() {
      this.setExpanded(!this.setting.isVisible());
   }

   @Override
   public void mouseClicked(int index, int index2, int index3) {
      if (index3 == 0 && !this.flagValue && this.handleKeyPress(index, index2) && this.setting.getOwner() instanceof Module module) {
         float value = this.amount + Math.max(32.0F, (float)this.countValue * 0.5F);
         module.bindMode.setValue((float)index < value ? BindMode.TOGGLE : BindMode.HOLD);
         mc.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.UI_BUTTON_CLICK, 1.0F));
      } else {
         super.mouseClicked(index, index2, index3);
         if (this.flagValue) {
            if (index3 != 0 && index3 != 1) {
               this.setting.setValue(new Keybind(-index3 - 2));
               this.onRowClick();
            }
         } else if (this.isHovering(index, index2)) {
            mc.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.UI_BUTTON_CLICK, 1.0F));
         }
      }
   }

   @Override
   public boolean onKeyPressed(int index) {
      if (!this.flagValue) {
         return false;
      } else {
         Keybind keybind = new Keybind(index);
         if (index == 261 || index == 259 || index == 256) {
            keybind = new Keybind(-1);
         }

         this.setting.setValue(keybind);
         this.onRowClick();
         return true;
      }
   }

   @Override
   public void toggle() {
      this.flagValue = !this.flagValue;
   }

   @Override
   public boolean getState() {
      return !this.flagValue;
   }

   private boolean handleKeyPress(int index, int index2) {
      if (this.setting.getOwner() instanceof Module module
         && this.setting == module.keybind
         && this.isHovering(index, index2)
         && (GLFW.glfwGetKey(mc.getWindow().getHandle(), 340) == 1 || GLFW.glfwGetKey(mc.getWindow().getHandle(), 344) == 1)) {
         return true;
      }

      return false;
   }
}
