package lalahack.mod.commands.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import lalahack.core.client.LhCommandManager;
import lalahack.mod.commands.base.Command;
public class PrefixCommand extends Command {
   public PrefixCommand() {
      super(new String[]{"prefix", "setprefix"});
      this.setLabel("Sets the command prefix");
   }

   @Override
   public void createArgumentBuilder(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(Command.argument("prefix", StringArgumentType.word()).executes(this::applyPrefixArgument));
   }

   private int applyPrefixArgument(CommandContext context) throws CommandSyntaxException {
      String text = StringArgumentType.getString(context, "prefix");
      if (text != null && !text.isEmpty()) {
         ((LhCommandManager)context.getSource()).setLabel(text);
         return this.showError("Prefix changed to {green} %s", new Object[]{text});
      } else {
         return this.sendError("Prefix must contain more than one character", new Object[0]);
      }
   }
}
