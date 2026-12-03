package lalahack.mod.modules.client;

import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.misc.media.LhLanguage;
import lalahack.util.types.settings.Setting;

public final class DescModule extends Module {
   private static DescModule descModule;
   public final Setting<LhLanguage> lhLanguageSetting = this.addEnum("LhLanguage", LhLanguage.ENGLISH);

   public DescModule() {
      super("Desc", "Shows descriptions for hovered ClickGui modules and settings.", Category.CLIENT);
      descModule = this;
   }

   public static LhLanguage getLanguage() {
      return descModule == null ? LhLanguage.ENGLISH : (LhLanguage)descModule.lhLanguageSetting.getValue();
   }
}
