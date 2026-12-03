package lalahack.mod.commands.client;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import lalahack.mod.commands.base.Command;
import lalahack.mod.modules.support.Module;
import lalahack.util.types.commands.ModuleArgumentType;
public class ToggleCommand extends Command {
   public ToggleCommand() {
      super(new String[]{"toggle", "t"});
      this.setLabel("Toggles a module");
   }

   @Override
   public void createArgumentBuilder(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(Command.argument("module", ModuleArgumentType.createModuleArgumentType(true)).executes(this::executeToggle));
   }

   private int executeToggle(CommandContext context) throws CommandSyntaxException {
      Module module = ModuleArgumentType.getModule(context, "module");
      module.toggle();
      boolean flag = module.isEnabled();
      return this.showError("{gray} %s {reset} is now %s %s", new Object[]{module.getResolvedName(), flag ? "{green}" : "{red}", flag ? "enabled" : "disabled"});
   }
}
