package lalahack.mod.commands.client;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import lalahack.mod.commands.base.Command;
import lalahack.mod.gui.hud.BindListHud;
import lalahack.mod.modules.support.Module;
import lalahack.util.types.commands.ModuleArgumentType;
public class BindListHideCommand extends Command {
   public BindListHideCommand() {
      super(new String[]{"bindlist", "bl"});
      this.setLabel("Toggles whether a module is hidden from the BindList HUD");
   }

   @Override
   public void createArgumentBuilder(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(
         Command.literal("hide").then(Command.argument("module", ModuleArgumentType.createModuleArgumentType(true)).executes(this::executeToggleSearchToken))
      );
   }

   private int executeToggleSearchToken(CommandContext context) throws CommandSyntaxException {
      Module module = (Module)context.getArgument("module", Module.class);
      if (module == null) {
         return this.sendError("Module not found.", new Object[0]);
      } else {
         BindListHud bindListHud = BindListHud.bindListHud;
         if (bindListHud == null) {
            return this.sendError("BindList module is not loaded.", new Object[0]);
         } else {
            boolean flag = bindListHud.toggleSearchToken(module.getName());
            if (lalahack.LaLaHack.configManager != null) {
               lalahack.LaLaHack.configManager.saveModuleManager();
            }

            return flag
               ? this.showError("Module {green}%s{} is now {red}hidden{} from BindList.", new Object[]{module.getName()})
               : this.showError("Module {green}%s{} is now {green}shown{} in BindList.", new Object[]{module.getName()});
         }
      }
   }
}
