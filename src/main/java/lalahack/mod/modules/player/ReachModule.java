package lalahack.mod.modules.player;

import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;

public class ReachModule extends Module {
   private static ReachModule reachModule;
   public final Setting<Double> blockRangeSetting = this.addNumber("BlockRange", 4.0, 0.0, 15.0, 0.1);
   public final Setting<Double> entityRangeSetting = this.addNumber("EntityRange", 4.0, 0.0, 15.0, 0.1);

   public ReachModule() {
      super("Reach", "Extends client-side block and entity interaction range.", Category.PLAYER);
      reachModule = this;
   }

   public static ReachModule getReachModule() {
      return reachModule;
   }
}
