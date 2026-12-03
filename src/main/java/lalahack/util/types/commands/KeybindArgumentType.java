package lalahack.util.types.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import lalahack.api.runtime.SuggestionMatcher;
import lalahack.mod.settings.enums.ui.Keybind;
import lalahack.util.types.helpers.KeybindUtil;

public final class KeybindArgumentType implements ArgumentType {
   private static final List listValue = List.of("A", "RIGHT_SHIFT", "MOUSE0");

   public Keybind parseKeybindArgument(StringReader stringReader) throws CommandSyntaxException {
      String text = stringReader.readString();
      Keybind keybind = KeybindUtil.parseKeybind(text);
      if (keybind == null) {
         throw CommandExceptionFactory.createSimpleCommandExceptionType("Invalid key name", new Object[0]).createWithContext(stringReader);
      } else {
         return keybind;
      }
   }

   public CompletableFuture listSuggestions(CommandContext context, SuggestionsBuilder suggestionsBuilder) {
      return SuggestionMatcher.suggestMatching(KeybindUtil.getAllKeys(), suggestionsBuilder);
   }

   public Collection getExamples() {
      return listValue;
   }

   public static KeybindArgumentType createKeybindArgumentType() {
      return new KeybindArgumentType();
   }

   public Object parse(StringReader stringReader) throws CommandSyntaxException {
      return this.parseKeybindArgument(stringReader);
   }
}
