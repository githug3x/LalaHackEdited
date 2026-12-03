package lalahack.mod.gui.clickgui;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import lalahack.mod.gui.components.ClickGuiComponent;
import lalahack.mod.gui.components.ModuleButton;
import lalahack.mod.modules.client.ClickGuiModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.player.Toggleable;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.mod.settings.enums.ui.Configurable;
public class ClickGuiScreen extends Screen implements Toggleable {
   private static ClickGuiScreen clickGuiScreen = new ClickGuiScreen();
   private static Color color = null;
   private final ArrayList<ClickGuiPanel> listValue = new ArrayList<>();
   private String label = "";
   private boolean flagValue;

   public ClickGuiScreen() {
      super(Text.literal("OyVey"));
      this.markAsActiveScreen();
      this.initializePanels();
   }

   public static ClickGuiScreen getClickGuiInstance() {
      if (clickGuiScreen == null) {
         clickGuiScreen = new ClickGuiScreen();
      }

      return clickGuiScreen;
   }

   public static ClickGuiScreen getInstance() {
      return getClickGuiInstance();
   }

   private void markAsActiveScreen() {
      clickGuiScreen = this;
   }

   private void initializePanels() {
      Category[] value = new Category[]{Category.COMBAT, Category.MISC, Category.RENDER, Category.MOVEMENT, Category.CLIENT, Category.PLAYER};
      int[] values = new int[]{6, 95, 184, 273, 362, 451};

      for (int i = 0; i < value.length; i++) {
         Category category = value[i];
         ClickGuiPanel clickGuiPanel = new ClickGuiPanel(category.getLabel(), values[i], 14, true);

         for (Module module : lalahack.LaLaHack.moduleManager.getModules()) {
            if (module.getCategory() == category && !module.flagValue) {
               clickGuiPanel.addRow(new ModuleButton(module));
            }
         }

         this.listValue.add(clickGuiPanel);
      }

      this.listValue.forEach(ClickGuiScreen::sortPanelEntries);
   }

   @Override
   public String getFileName() {
      return "clickgui.json";
   }

   @Override
   public JsonElement toJson() {
      JsonObject json = new JsonObject();

      for (ClickGuiPanel clickGuiPanel : this.listValue) {
         JsonObject json2 = new JsonObject();
         json2.addProperty("X", clickGuiPanel.getCountValue());
         json2.addProperty("Y", clickGuiPanel.getCountValue2());
         json2.addProperty("Open", clickGuiPanel.isFlagValue2());
         json.add(clickGuiPanel.getName(), json2);
      }

      return json;
   }

   @Override
   public void fromJson(JsonElement element) {
      if (element != null && element.isJsonObject()) {
         JsonObject json = element.getAsJsonObject();

         for (ClickGuiPanel clickGuiPanel : this.listValue) {
            JsonElement element2 = json.get(clickGuiPanel.getName());
            if (element2 != null && element2.isJsonObject()) {
               JsonObject json2 = element2.getAsJsonObject();
               if (json2.has("X")) {
                  clickGuiPanel.setCountValue(json2.get("X").getAsInt());
               }

               if (json2.has("Y")) {
                  clickGuiPanel.setCountValue2(json2.get("Y").getAsInt());
               }

               if (json2.has("Open")) {
                  clickGuiPanel.setFlagValue2(json2.get("Open").getAsBoolean());
               }
            }
         }
      }
   }

   private void saveConfigsOnClose() {
      if (lalahack.LaLaHack.configManager != null) {
         lalahack.LaLaHack.configManager.saveAllConfigs();
      }
   }

   public String getLabel() {
      return this.label;
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public int getSearchScore(Module module) {
      String text = this.label.trim().toLowerCase(Locale.ROOT);
      if (text.isEmpty()) {
         return 255;
      } else {
         String text2 = (module.getName() + " " + module.getResolvedName() + " " + module.buildFormattedLabel()).toLowerCase(Locale.ROOT);
         return text2.contains(text) ? 255 : 76;
      }
   }

   private boolean handleMouseClick(int index, int index2, int index3) {

      for (ClickGuiPanel clickGuiPanel : this.listValue) {
         if (clickGuiPanel.isClientPanel() && clickGuiPanel.isOverSearchBar(index, index2)) {
            if (index3 == 0) {
               this.flagValue = true;
               return true;
            }

            if (index3 == 1) {
               this.label = "";
               this.flagValue = true;
               return true;
            }
         }
      }

      this.flagValue = false;
      return false;
   }

   public void render(DrawContext context, int index, int index2, float value) {
      ClickGuiComponent.context = context;
      ClickGuiModule clickGuiModule = ClickGuiModule.getClickGuiModule();
      if (clickGuiModule != null && (Boolean)clickGuiModule.darkenScreenSetting.getValue()) {
         context.fill(0, 0, context.getScaledWindowWidth(), context.getScaledWindowHeight(), new Color(0, 0, 0, 120).hashCode());
      }

      DescriptionTooltip.updateState();
      this.listValue.forEach(panel -> renderPanel(context, index, index2, value, panel));
      DescriptionTooltip.renderTooltip(context, index, index2);
   }

   public boolean mouseClicked(Click click, boolean flag) {
      if (this.handleMouseClick((int)click.x(), (int)click.y(), click.button())) {
         return true;
      } else {
         this.listValue.forEach(panel -> forwardMouseClicked(click, panel));
         return super.mouseClicked(click, flag);
      }
   }

   public boolean mouseReleased(Click click) {
      this.listValue.forEach(panel -> forwardMouseReleased(click, panel));
      this.saveConfigsOnClose();
      return super.mouseReleased(click);
   }

   public boolean mouseScrolled(double value, double value2, double value3, double value4) {
      if (value4 < 0.0) {
         this.listValue.forEach(ClickGuiScreen::collapsePanel);
      } else if (value4 > 0.0) {
         this.listValue.forEach(ClickGuiScreen::expandPanel);
      }

      this.saveConfigsOnClose();
      return super.mouseScrolled(value, value2, value3, value4);
   }

   public boolean keyPressed(KeyInput keyInput) {
      if (this.flagValue) {
         int index = keyInput.getKeycode();
         if (index == 256 || index == 257) {
            this.flagValue = false;
            return true;
         } else if (index != 259 && index != 261) {
            return true;
         } else {
            if (!this.label.isEmpty()) {
               int index2 = this.label.offsetByCodePoints(this.label.length(), -1);
               this.label = this.label.substring(0, index2);
            }

            return true;
         }
      } else {
         for (ClickGuiPanel clickGuiPanel : this.listValue) {
            if (clickGuiPanel.onKeyPressed(keyInput.getKeycode())) {
               return true;
            }
         }

         return super.keyPressed(keyInput);
      }
   }

   public boolean charTyped(CharInput charInput) {
      if (this.flagValue && charInput.isValidChar()) {
         if (this.label.codePointCount(0, this.label.length()) < 32) {
            this.label = this.label + charInput.asString();
         }

         return true;
      } else {
         this.listValue.forEach(panel -> forwardKeyTyped(charInput, panel));
         return super.charTyped(charInput);
      }
   }

   public boolean shouldPause() {
      return false;
   }

   public void renderBackground(DrawContext context, int index, int index2, float value) {
   }

   public final ArrayList<ClickGuiPanel> getListValue() {
      return this.listValue;
   }

   public int getFontOffset() {
      ClickGuiModule clickGuiModule = ClickGuiModule.getClickGuiModule();
      return clickGuiModule == null ? -6 : (Integer)clickGuiModule.fontOffset.getValue();
   }

   public static Color getColor() {
      return color;
   }

   public static void setAccentColor(Color color2) {
      color = color2;
   }

   private static void forwardKeyTyped(CharInput charInput, ClickGuiPanel clickGuiPanel) {
      clickGuiPanel.onKeyTyped(charInput.asString(), charInput.modifiers());
   }

   private static void expandPanel(ClickGuiPanel clickGuiPanel) {
      clickGuiPanel.setCountValue2(clickGuiPanel.getCountValue2() + 10);
   }

   private static void collapsePanel(ClickGuiPanel clickGuiPanel) {
      clickGuiPanel.setCountValue2(clickGuiPanel.getCountValue2() - 10);
   }

   private static void forwardMouseReleased(Click click, ClickGuiPanel clickGuiPanel) {
      clickGuiPanel.onMouseReleased((int)click.x(), (int)click.y(), click.button());
   }

   private static void forwardMouseClicked(Click click, ClickGuiPanel clickGuiPanel) {
      clickGuiPanel.onMouseClicked((int)click.x(), (int)click.y(), click.button());
   }

   private static void renderPanel(DrawContext context, int index, int index2, float value, ClickGuiPanel clickGuiPanel) {
      clickGuiPanel.render(context, index, index2, value);
   }

   private static void sortPanelEntries(ClickGuiPanel clickGuiPanel) {
      clickGuiPanel.getListValue().sort(Comparator.comparing(Configurable::getName));
   }
}
