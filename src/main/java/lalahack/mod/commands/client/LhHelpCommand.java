package lalahack.mod.commands.client;

import com.google.common.collect.Iterables;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.text.ClickEvent.SuggestCommand;
import net.minecraft.text.Text;
import net.minecraft.text.Texts;
import net.minecraft.text.Style;
import net.minecraft.text.MutableText;
import lalahack.core.client.LhCommandManager;
import lalahack.mod.commands.base.Command;
import lalahack.util.domain.ui.ChatUtil;
import lalahack.util.gui.TextFormatter;
import lalahack.util.misc.render.LhColors;
import lalahack.util.types.commands.CommandArgumentType;
import lalahack.util.types.commands.NumberArgumentType;
public class LhHelpCommand extends Command {
   public LhHelpCommand() {
      super(new String[]{"help", "commands", "h", "cmds"});
      this.setLabel("Displays all executable commands and additional information");
   }

   @Override
   public void createArgumentBuilder(LiteralArgumentBuilder literalArgumentBuilder) {
      ((LiteralArgumentBuilder)((LiteralArgumentBuilder)literalArgumentBuilder.then(
               Command.argument("page", NumberArgumentType.createNumberArgumentType(Integer.class)).executes(this::executeShowPage)
            ))
            .then(Command.argument("command_name", CommandArgumentType.createCommandArgumentType()).executes(this::showUsages)))
         .executes(this::executeShowFirstPage);
   }

   private int showUsages(CommandContext context) {
      Command command = CommandArgumentType.getCommandArgument(context, "command_name");
      MutableText message = Text.empty();
      message.append(ChatUtil.formattedChatText("Usages for %s:\n", new Object[]{command.getName()}));
      ParseResults parseResults = ((LhCommandManager)context.getSource()).getCommandDispatcher().parse(command.getName(), (LhCommandManager)context.getSource());
      if (parseResults.getContext().getNodes().isEmpty()) {
         message.append(ChatUtil.literalChatText("No usages available"));
      } else {
         Map<?, String> map = ((LhCommandManager)context.getSource())
            .getCommandDispatcher()
            .getSmartUsage(((ParsedCommandNode)Iterables.getLast(parseResults.getContext().getNodes())).getNode(), (LhCommandManager)context.getSource());
         ArrayList<Text> list = new ArrayList<>();

         for (String text : map.values()) {
            list.add(TextFormatter.format("   {gray}.%s %s", new Object[]{command.getName(), text}));
         }

         message.append(Texts.join(list, Text.literal("\n")));
      }

      ChatUtil.removeMessage(message, LhColors.constantValue);
      return this.getSuccessCode();
   }

   private int showCommandList(CommandContext context, int index) {
      List<Command> list = ((LhCommandManager)context.getSource()).getListValue().stream().filter(Command::isAlwaysAvailable).toList();
      int index2 = index;
      int size = (int)Math.ceil((double)list.size() / 5.0);
      if (index > size) {
         index2 = 1;
      }

      List<Command> list2 = list.subList((index2 - 1) * 5, Math.min(list.size(), index2 * 5));
      MutableText message = Text.empty();
      message.append(ChatUtil.formattedChatText("Commands (%s): \n", new Object[]{list.size()}));

      for (Command command : list2) {
         String text = String.join(", ", command.getStringArray());
         String text2 = command.getLabel();
         message.append(ChatUtil.formattedChatText("{dark_gray} %s: {reset}\n   %s\n", new Object[]{text, text2}));
      }

      message.append(buildPageText(index2, size));
      ChatUtil.removeMessage(message, LhColors.constantValue);
      return this.getSuccessCode();
   }

   private static Text buildPageText(int index, int index2) {
      String text = lalahack.LaLaHack.commandManager.getLabel() + "help ";
      MutableText message = ChatUtil.emptyChatText();
      boolean flag = index2 > 1;
      if (flag && index != 1) {
         message.append(applySuggestStyle(Text.literal(" <"), text + (index - 1)));
      }

      message.append(TextFormatter.format(" Page %d/%d", new Object[]{index, index2}));
      if (flag && index != index2) {
         message.append(applySuggestStyle(Text.literal(" > "), text + (index + 1)));
      }

      return message;
   }

   private static Text applySuggestStyle(MutableText message, String text) {
      return message.styled(style -> withSuggestClickEvent(text, style));
   }

   private static Style withSuggestClickEvent(String text, Style style) {
      return style.withClickEvent(new net.minecraft.text.ClickEvent.SuggestCommand(text.formatted()));
   }

   private int executeShowFirstPage(CommandContext context) throws CommandSyntaxException {
      return this.showCommandList(context, 1);
   }

   private int executeShowPage(CommandContext context) throws CommandSyntaxException {
      return this.showCommandList(context, (Integer)NumberArgumentType.getNumberArgument(Integer.class, context, "page"));
   }
}
