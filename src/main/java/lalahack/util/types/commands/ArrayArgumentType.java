package lalahack.util.types.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.lang.reflect.Array;
import java.util.concurrent.CompletableFuture;
public class ArrayArgumentType implements ArgumentType {
   private final ArgumentType argumentType;
   private final Class typeValue;

   public ArrayArgumentType(
      ArgumentType IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI, Class IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll
   ) {
      this.argumentType = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllI;
      this.typeValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll;
   }

   public Object[] parseArguments(StringReader stringReader) throws CommandSyntaxException {
      String text = stringReader.getRemaining();
      stringReader.setCursor(stringReader.getTotalLength());
      String[] names = text.split(" ");
      Object[] value = (Object[])Array.newInstance(this.typeValue, names.length);

      for (int i = 0; i < names.length; i++) {
         value[i] = this.argumentType.parse(new StringReader(names[i]));
      }

      return value;
   }

   public CompletableFuture listSuggestions(CommandContext context, SuggestionsBuilder suggestionsBuilder) {
      String[] names = suggestionsBuilder.getRemaining().split(" ", -1);
      if (names.length == 0) {
         return this.argumentType.listSuggestions(context, suggestionsBuilder);
      } else {
         int index = suggestionsBuilder.getStart() + suggestionsBuilder.getRemaining().length() - names[names.length - 1].length();
         return this.argumentType.listSuggestions(context, new SuggestionsBuilder(suggestionsBuilder.getInput(), index));
      }
   }

   public static ArrayArgumentType createArrayArgumentType(ArgumentType argumentType2, Class type) {
      return new ArrayArgumentType(argumentType2, type);
   }

   public ArgumentType getArgumentType() {
      return this.argumentType;
   }

   public Class getTypeValue() {
      return this.typeValue;
   }

   public Object parse(StringReader stringReader) throws CommandSyntaxException {
      return this.parseArguments(stringReader);
   }
}
