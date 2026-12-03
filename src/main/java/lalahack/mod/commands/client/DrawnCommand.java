package lalahack.mod.commands.client;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import lalahack.mod.commands.base.Command;
import lalahack.mod.modules.support.Module;
import lalahack.util.types.commands.ModuleArgumentType;
public class DrawnCommand extends Command {
   public DrawnCommand() {
      super(new String[]{"drawn"});
      this.setLabel("Sets a module to be drawn to the arraylist or not");
   }

   @Override
   public void createArgumentBuilder(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(Command.argument("module", ModuleArgumentType.createModuleArgumentType()).executes(this::toggleModuleCommand));
   }

   private int toggleModuleCommand(CommandContext context) throws CommandSyntaxException {
      Module module = ModuleArgumentType.getModule(context, "module");
      module.setDrawn(!module.isDrawn());
      boolean flag = module.isDrawn();
      return this.showError("{gray} %s {reset} is now %s %s", new Object[]{module.getResolvedName(), flag ? "{green}" : "{red}", flag ? "drawn" : "hidden"});
   }
}
