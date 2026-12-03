package lalahack.mod.modules.player;

import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;
public class GhostHandModule extends Module {
   private static GhostHandModule ghostHandModule;
   public final Setting<Boolean> entitySetting = this.addBoolean("Entity", true);
   public final Setting<Boolean> blockSetting = this.addBoolean("Block", true);
   public final Setting<Boolean> bedRockSetting = this.addBoolean("BedRock", true);
   public final Setting<Boolean> webSetting = this.addBoolean("Web", true);

   public GhostHandModule() {
      super("GhostHand", "Ignores selected targets during the crosshair raycast.", Category.PLAYER);
      ghostHandModule = this;
      this.bedRockSetting.setParent(this.blockSetting);
      this.webSetting.setParent(this.blockSetting);
   }

   public static boolean isGhostHandActive() {
      return ghostHandModule != null && ghostHandModule.isEnabled() && (Boolean)ghostHandModule.entitySetting.getValue();
   }

   public static boolean isBlockBypassActive() {
      return ghostHandModule != null
         && ghostHandModule.isEnabled()
         && (Boolean)ghostHandModule.blockSetting.getValue()
         && ((Boolean)ghostHandModule.bedRockSetting.getValue() || (Boolean)ghostHandModule.webSetting.getValue());
   }

   public static boolean shouldBypassBlock(BlockState state) {
      return !isBlockBypassActive()
         ? false
         : (Boolean)ghostHandModule.bedRockSetting.getValue() && state.isOf(Blocks.BEDROCK)
            || (Boolean)ghostHandModule.webSetting.getValue() && state.isOf(Blocks.COBWEB);
   }
}
