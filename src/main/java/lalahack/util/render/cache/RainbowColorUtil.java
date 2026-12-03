package lalahack.util.render.cache;

import java.awt.Color;
import lalahack.mod.modules.client.ClickGuiModule;
public class RainbowColorUtil {
   public static Color getRainbowColor(int now) {
      double now2 = Math.ceil((double)(System.currentTimeMillis() + (long)now) / 20.0);
      return Color.getHSBColor(
         (float)(now2 % 360.0 / 360.0),
         (Float)ClickGuiModule.getClickGuiModule().saturationSetting.getValue() / 255.0F,
         (Float)ClickGuiModule.getClickGuiModule().brightnessSetting.getValue() / 255.0F
      );
   }
}
