package lalahack.util.render.cache;

import java.awt.Color;
import lalahack.mod.modules.client.ClickGuiModule;
public class ThemeColor {
   private Color color = new Color(0, 0, 255, 180);

   public void syncWithClickGui() {
      ClickGuiModule clickGuiModule = ClickGuiModule.getClickGuiModule();
      this.setColor((Color)clickGuiModule.colorSetting.getValue());
   }

   public Color getColor() {
      return this.color;
   }

   public void setColor(Color color2) {
      this.color = color2;
   }

   public int getRgb() {
      return this.color.getRGB();
   }

   public int createColor() {
      return new Color(this.color.getRed(), this.color.getGreen(), this.color.getBlue(), 255).getRGB();
   }

   public int getAnimatedColor(float value, int index) {
      return ClickGuiModule.getClickGuiModule().rainbowSetting.getValue()
         ? RainbowColorUtil.getRainbowColor((int)(value / 10.0F * (float)((Integer)ClickGuiModule.getClickGuiModule().delaySetting.getValue()).intValue())).getRGB()
         : new Color(this.color.getRed(), this.color.getGreen(), this.color.getBlue(), index).getRGB();
   }
}
