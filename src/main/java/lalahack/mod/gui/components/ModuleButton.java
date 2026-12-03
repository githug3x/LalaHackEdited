package lalahack.mod.gui.components;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.sound.SoundEvents;
import lalahack.mod.gui.clickgui.ClickGuiScreen;
import lalahack.mod.gui.clickgui.DescriptionTooltip;
import lalahack.mod.gui.text.ColorSettingComponent;
import lalahack.mod.modules.client.ClickGuiModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.general.EasingFunction2;
import lalahack.mod.settings.enums.render.Interpolation;
import lalahack.mod.settings.enums.ui.BooleanSettingRow;
import lalahack.mod.settings.enums.ui.Keybind;
import lalahack.mod.settings.enums.ui.KeybindSettingRow;
import lalahack.util.misc.support.AnimatedFloat;
import lalahack.util.render.graphics.ScissorStack;
import lalahack.util.types.settings.Setting;
public class ModuleButton extends ClickGuiRow {
   private final Module module;
   private List<ClickGuiComponent> listValue = new ArrayList<>();
   private final AnimatedFloat animatedFloat = new AnimatedFloat(EasingFunction2.OUT_CUBIC, 180.0F);
   private boolean flagValue;

   public ModuleButton(Module module2) {
      super(module2.getName());
      this.module = module2;
      this.rebuildSettingRows();
   }

   public void rebuildSettingRows() {
      ArrayList<ClickGuiComponent> list = new ArrayList<>();
      if (!this.module.getSettings().isEmpty()) {
         for (Setting setting : this.collectOrderedSettings()) {
            if (setting.getValue() instanceof Boolean && !setting.getName().equals("Enabled")) {
               list.add(new BooleanSettingRow(setting));
            }

            if (setting.getValue() instanceof Keybind && !setting.getName().equalsIgnoreCase("Keybind") && !this.module.getName().equalsIgnoreCase("Hud")) {
               list.add(new KeybindSettingRow(setting));
            }

            if (setting != this.module.bindMode) {
               if ((setting.getValue() instanceof String || setting.getValue() instanceof Character) && !setting.getName().equalsIgnoreCase("displayName")) {
                  list.add(new StringSettingComponent(setting));
               }

               if (setting.isColorValue()) {
                  list.add(new ColorSettingComponent(setting));
               } else if (setting.isNumberValue() && setting.isFlagValue()) {
                  list.add(new NumberSettingComponent(setting));
               } else if (setting.isEnumValue()) {
                  list.add(new EnumSettingComponent(setting));
               }
            }
         }
      }

      list.add(new KeybindSettingRow(this.module.findSetting("Keybind")));
      this.listValue = list;
   }

   private List<Setting> collectOrderedSettings() {
      ArrayList<Setting> list = new ArrayList<>();
      List<Setting<?>> list2 = this.module.getSettings();

      for (Setting setting : list2) {
         if (setting.getSetting() == null) {
            this.appendSettingTree(list, setting, list2);
         }
      }

      for (Setting setting2 : list2) {
         if (!list.contains(setting2)) {
            this.appendSettingTree(list, setting2, list2);
         }
      }

      return list;
   }

   private void appendSettingTree(List<Setting> list, Setting setting, List<Setting<?>> list2) {
      if (!list.contains(setting)) {
         list.add(setting);

         for (Setting setting2 : list2) {
            if (setting2.getSetting() == setting) {
               this.appendSettingTree(list, setting2, list2);
            }
         }
      }
   }

   @Override
   public String getName() {
      return this.module.getResolvedName();
   }

   @Override
   public void drawScreen(DrawContext context, int index, int index2, float value) {
      super.drawScreen(context, index, index2, value);
      if (this.isHovering(index, index2)) {
         DescriptionTooltip.setTooltipText(this.module.buildFormattedLabel());
      }

      ClickGuiModule clickGuiModule = ClickGuiModule.getClickGuiModule();
      if (clickGuiModule != null && (Boolean)clickGuiModule.subArrowSetting.getValue() && !this.listValue.isEmpty()) {
         int index3 = ((Color)clickGuiModule.subIndicatorColorSetting.getValue()).getRGB();
         this.drawText(
            this.flagValue ? "-" : "+",
            (double)(this.amount + (float)this.countValue - 6.5F),
            (double)(this.y + 2.0F - (float)ClickGuiScreen.getInstance().getFontOffset() - 6.0F),
            this.withSearchTextAlpha(index3)
         );
      }

      float value2 = this.calcSettingsHeight();
      float value3 = value2 * this.calcVisibleRatio();
      if (!(value3 <= 0.01F)) {
         int index4 = Math.round(this.y + 13.0F);
         int index5 = index4 + Math.max(1, Math.round(value3));
         ScissorStack.pushScissor(context, Math.round(this.amount), index4, Math.round(this.amount + (float)this.countValue), index5);

         try {
            for (ClickGuiComponent clickGuiComponent : this.listValue) {
               if (!clickGuiComponent.isFlagValue()) {
                  clickGuiComponent.drawScreen(context, index, index2, value);
               }
            }
         } finally {
            ScissorStack.popScissor(context);
         }
      }
   }

   @Override
   public void mouseClicked(int index, int index2, int index3) {
      if (index3 == 1 && this.isHovering(index, index2) && !this.listValue.isEmpty()) {
         this.flagValue = !this.flagValue;
         mc.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.UI_BUTTON_CLICK, 1.0F));
      } else {
         super.mouseClicked(index, index2, index3);
         if (this.flagValue && this.isMouseOverSettings(index, index2)) {
            this.calcSettingsHeight();

            for (ClickGuiComponent clickGuiComponent : this.listValue) {
               if (!clickGuiComponent.isFlagValue() && isMouseOverComponent(clickGuiComponent, index, index2)) {
                  clickGuiComponent.mouseClicked(index, index2, index3);
                  return;
               }
            }
         }
      }
   }

   @Override
   public void mouseReleased(int index, int index2, int index3) {
      super.mouseReleased(index, index2, index3);
      if (this.flagValue || !(this.calcVisibleRatio() <= 0.01F)) {
         for (ClickGuiComponent clickGuiComponent : this.listValue) {
            if (!clickGuiComponent.isFlagValue()) {
               clickGuiComponent.mouseReleased(index, index2, index3);
            }
         }
      }
   }

   @Override
   public void onKeyTyped(String text, int index) {
      super.onKeyTyped(text, index);
      if (this.flagValue) {
         for (ClickGuiComponent clickGuiComponent : this.listValue) {
            if (!clickGuiComponent.isFlagValue()) {
               clickGuiComponent.onKeyTyped(text, index);
            }
         }
      }
   }

   @Override
   public boolean onKeyPressed(int index) {
      if (super.onKeyPressed(index)) {
         return true;
      } else if (!this.flagValue) {
         return false;
      } else {
         for (ClickGuiComponent clickGuiComponent : this.listValue) {
            if (!clickGuiComponent.isFlagValue() && clickGuiComponent.onKeyPressed(index)) {
               return true;
            }
         }

         return false;
      }
   }

   @Override
   public int getHeight() {
      float value = this.calcSettingsHeight();
      return 12 + Math.round((1.0F + value) * this.calcVisibleRatio());
   }

   public Module getModule() {
      return this.module;
   }

   @Override
   protected int getSearchAlpha() {
      return ClickGuiScreen.getInstance().getSearchScore(this.module);
   }

   @Override
   protected int withSearchTextAlpha(int index) {
      return !ClickGuiScreen.getInstance().getLabel().trim().isEmpty() && this.getSearchAlpha() == 255 ? -1 : super.withSearchTextAlpha(index);
   }

   @Override
   public void toggle() {
      this.module.toggle();
   }

   @Override
   public boolean getState() {
      return this.module.isEnabled();
   }

   private float calcSettingsHeight() {
      float value = this.y + 13.0F;

      for (ClickGuiComponent clickGuiComponent : this.listValue) {
         clickGuiComponent.update();
         if (!clickGuiComponent.isFlagValue()) {
            clickGuiComponent.setPosition(this.amount + 2.0F, value);
            clickGuiComponent.setCountValue(this.countValue - 4);
            value += (float)clickGuiComponent.getHeight() + 0.5F;
         }
      }

      return Math.max(0.0F, value - (this.y + 13.0F));
   }

   private boolean isMouseOverSettings(int index, int index2) {
      float value = this.calcSettingsHeight() * this.calcVisibleRatio();
      return (float)index >= this.amount
         && (float)index <= this.amount + (float)this.countValue
         && (float)index2 >= this.y + 13.0F
         && (float)index2 < this.y + 13.0F + value;
   }

   private static boolean isMouseOverComponent(ClickGuiComponent clickGuiComponent, int index, int index2) {
      return (float)index >= clickGuiComponent.getAmount()
         && (float)index <= clickGuiComponent.getAmount() + (float)clickGuiComponent.getCountValue()
         && (float)index2 >= clickGuiComponent.getAmount2()
         && (float)index2 < clickGuiComponent.getAmount2() + (float)clickGuiComponent.getHeight();
   }

   private float calcVisibleRatio() {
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
}
