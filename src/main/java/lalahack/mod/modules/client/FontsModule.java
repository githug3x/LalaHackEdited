package lalahack.mod.modules.client;

import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.render.FontFamily;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.render.cache.SizeMode;
import lalahack.util.types.settings.Setting;

public class FontsModule extends Module {
   public final Setting<FontFamily> modeSetting = this.addEnum("Mode", FontFamily.ONYX_LEXEND);
   public final Setting<SizeMode> sizeModeSetting = this.addEnum("SizeMode", SizeMode.CUSTOM);
   public final Setting<Double> customSizeSetting = this.addNumber("CustomSize", 7.0, 6.0, 18.0, 1.0);
   public final Setting<Double> offsetSetting = this.addNumber("Offset", 0.0, -5.0, 5.0, 0.5);
   public final Setting<Boolean> batchRenderingSetting = this.addBoolean("BatchRendering", false);

   public FontsModule() {
      super("Fonts", "Controls TrollHack Recode font preferences.", Category.CLIENT);
      this.customSizeSetting.setVisibility(this::customSizeVisibility);
   }

   private boolean customSizeVisibility(Double value) {
      return this.sizeModeSetting.getValue() == SizeMode.CUSTOM;
   }
}
