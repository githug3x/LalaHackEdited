package lalahack.mod.modules.player;

import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.misc.security.FeatureAccessGate;

public class MultiTaskModule extends Module {
   private static MultiTaskModule multiTaskModule;

   public MultiTaskModule() {
      super("MultiTask", "Allows mining while using an item.", Category.PLAYER);
      multiTaskModule = this;
   }

   @Override
   public void onEnable() {
      if (!FeatureAccessGate.isFeatureAllowed("multitask")) {
         this.syncState();
      }
   }

   public static boolean isMultiTaskActive() {
      return multiTaskModule != null && multiTaskModule.isEnabled();
   }
}
