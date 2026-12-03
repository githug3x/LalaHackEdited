package lalahack.mod.gui.hud;

import java.util.ArrayList;
import java.util.Comparator;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import lalahack.mod.gui.clickgui.ClickGuiPanel;
import lalahack.mod.gui.components.ClickGuiComponent;
import lalahack.mod.gui.components.ModuleButton;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.mod.settings.enums.ui.Configurable;
public class HudEditorScreen extends Screen {
   private static HudEditorScreen hudEditorScreen;
   private final ArrayList<ClickGuiPanel> listValue = new ArrayList<>();
   public DraggableHudElement draggableHudElement;
   public boolean flagValue;

   private HudEditorScreen() {
      super(Text.literal("oyvey-hudeditor"));
      this.initHudPanel();
   }

   private void initHudPanel() {
      ClickGuiPanel clickGuiPanel = new ClickGuiPanel("Hud", 50, 50, true);

      for (Module module : lalahack.LaLaHack.moduleManager.getModules()) {
         if (module.getCategory() == Category.HUD && !module.flagValue) {
            clickGuiPanel.addRow(new ModuleButton(module));
         }
      }

      this.listValue.add(clickGuiPanel);
      this.listValue.forEach(HudEditorScreen::sortPanelModules);
   }

   public void render(DrawContext context, int index, int index2, float value) {
      ClickGuiComponent.context = context;
      this.flagValue = false;
      this.listValue.forEach(panel -> renderPanel(context, index, index2, value, panel));
   }

   public boolean mouseClicked(Click click, boolean flag) {
      this.listValue.forEach(panel -> forwardMouseClicked(click, panel));
      return super.mouseClicked(click, flag);
   }

   public boolean mouseReleased(Click click) {
      this.listValue.forEach(panel -> forwardMouseReleased(click, panel));
      return super.mouseReleased(click);
   }

   public boolean mouseScrolled(double value, double value2, double value3, double value4) {
      if (value4 < 0.0) {
         this.listValue.forEach(HudEditorScreen::scrollPanelUp);
      } else if (value4 > 0.0) {
         this.listValue.forEach(HudEditorScreen::scrollPanelDown);
      }

      return super.mouseScrolled(value, value2, value3, value4);
   }

   public boolean keyPressed(KeyInput keyInput) {

      for (ClickGuiPanel clickGuiPanel : this.listValue) {
         if (clickGuiPanel.onKeyPressed(keyInput.getKeycode())) {
            return true;
         }
      }

      return super.keyPressed(keyInput);
   }

   public boolean charTyped(CharInput charInput) {
      this.listValue.forEach(panel -> forwardKeyTyped(charInput, panel));
      return super.charTyped(charInput);
   }

   public boolean shouldPause() {
      return false;
   }

   public void renderBackground(DrawContext context, int index, int index2, float value) {
   }

   public ArrayList<ClickGuiPanel> getListValue() {
      return this.listValue;
   }

   public static HudEditorScreen getInstance() {
      if (hudEditorScreen == null) {
         hudEditorScreen = new HudEditorScreen();
      }

      return hudEditorScreen;
   }

   private static void forwardKeyTyped(CharInput charInput, ClickGuiPanel clickGuiPanel) {
      clickGuiPanel.onKeyTyped(charInput.asString(), charInput.modifiers());
   }

   private static void scrollPanelDown(ClickGuiPanel clickGuiPanel) {
      clickGuiPanel.setCountValue2(clickGuiPanel.getCountValue2() + 10);
   }

   private static void scrollPanelUp(ClickGuiPanel clickGuiPanel) {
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

   private static void sortPanelModules(ClickGuiPanel clickGuiPanel) {
      clickGuiPanel.getListValue().sort(Comparator.comparing(Configurable::getName));
   }
}
