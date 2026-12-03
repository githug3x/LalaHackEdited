package lalahack.mod.modules.render;

import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;

public class WeatherModule extends Module {
   public final Setting<Boolean> booleanSetting = this.addSetting(new Setting<>("Snow", true, "Render snow instead of rain in every biome."));
   public final Setting<Integer> integerSetting = this.addSetting(new Setting<>("Height", 0, -64, 320, "Bottom Y level where weather columns stop rendering."));
   public final Setting<Float> floatSetting = this.addSetting(new Setting<>("Strength", 0.8F, 0.1F, 2.0F, "Opacity/intensity multiplier for the weather columns."));

   public WeatherModule() {
      super("Weather", "Controls rain and snow rendering", Category.RENDER);
   }
}
