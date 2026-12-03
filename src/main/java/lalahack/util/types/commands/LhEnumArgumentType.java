package lalahack.util.types.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import lalahack.api.runtime.SuggestionMatcher;

public final class LhEnumArgumentType implements ArgumentType {
   private final Map<String, Enum<?>> mapValue;
   private final Enum enumValue;

   public LhEnumArgumentType(Class map, Enum map2) {
      super();
      this.mapValue = new HashMap();
      this.enumValue = map2;
      Class type = map;

      while (!type.isEnum() && type.getSuperclass() != null) {
         type = type.getSuperclass();
      }

      Enum[] value = (Enum[])type.getEnumConstants();
      if (value != null) {
         for (Enum value2 : value) {
            this.mapValue.put(value2.toString(), value2);
         }
      }
   }

   public Enum parseEnum(StringReader stringReader) throws CommandSyntaxException {
      String text = stringReader.readString();

      for (String text2 : this.mapValue.keySet()) {
         if (text.equalsIgnoreCase(text2)) {
            return (Enum)this.mapValue.get(text2);
         }
      }

      if (this.enumValue != null) {
         return this.enumValue;
      } else {
         throw CommandExceptionFactory.createSimpleCommandExceptionType("Invalid enum type", new Object[0]).createWithContext(stringReader);
      }
   }

   public CompletableFuture listSuggestions(CommandContext context, SuggestionsBuilder suggestionsBuilder) {
      return SuggestionMatcher.suggestMatching(this.mapValue.keySet(), suggestionsBuilder);
   }

   public static Enum getEnum(CommandContext context, String text) {
      return (Enum)context.getArgument(text, Object.class);
   }

   public static LhEnumArgumentType createLhEnumArgumentType(Class type) {
      return createLhEnumArgumentType(type, null);
   }

   public static LhEnumArgumentType createLhEnumArgumentType(Class type, Enum value) {
      return new LhEnumArgumentType(type, value);
   }

   public Object parse(StringReader stringReader) throws CommandSyntaxException {
      return this.parseEnum(stringReader);
   }
}
