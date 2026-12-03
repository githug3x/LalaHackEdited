package lalahack.util.types.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandExceptionType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import lalahack.api.runtime.SuggestionMatcher;
import lalahack.mod.commands.base.Command;

public final class CommandArgumentType implements ArgumentType, CommandExceptionType {
   public Command parseCommand(StringReader stringReader) throws CommandSyntaxException {
      String text = stringReader.readString().toLowerCase();

      for (String text2 : lalahack.LaLaHack.commandManager.getCommandNames()) {
         if (text.equalsIgnoreCase(text2)) {
            return lalahack.LaLaHack.commandManager.getCommand(text2);
         }
      }

      throw CommandExceptionFactory.createSimpleCommandExceptionType("Invalid command", new Object[0]).createWithContext(stringReader);
   }

   public CompletableFuture listSuggestions(CommandContext context, SuggestionsBuilder suggestionsBuilder) {
      return SuggestionMatcher.suggestMatching(lalahack.LaLaHack.commandManager.getCommandNames(), suggestionsBuilder);
   }

   public static Command getCommandArgument(CommandContext context, String text) {
      return (Command)context.getArgument(text, Command.class);
   }

   public static CommandArgumentType createCommandArgumentType() {
      return new CommandArgumentType();
   }

   public Object parse(StringReader stringReader) throws CommandSyntaxException {
      return this.parseCommand(stringReader);
   }
}
