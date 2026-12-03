package lalahack.util.render.cache;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.awt.Color;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.util.Formatting;
import lalahack.api.runtime.SuggestionMatcher;
import lalahack.util.types.commands.CommandExceptionFactory;

public final class LhColorArgumentType implements ArgumentType {
   private static final List listValue = List.of("hsb:55,100,100", "255,0,255", "0,255,255,80");
   private static final String[] stringArray = new String[]{"Red", "Green", "Blue", "Alpha"};

   public Color parseColor(StringReader stringReader) throws CommandSyntaxException {
      String text = stringReader.getRemaining();
      stringReader.setCursor(stringReader.getTotalLength());
      if (text.startsWith("#")) {
         int index;
         if (text.length() == 4) {
            char[] value = text.toCharArray();
            String text2 = "" + value[1] + value[1] + value[2] + value[2] + value[3] + value[3];
            index = Integer.parseInt(text2, 16);
         } else {
            index = Integer.parseInt(text.substring(1), 16);
         }

         return new Color(index);
      } else if (text.startsWith("hsb:")) {
         int[] values = this.parseColorComponents(stringReader, text.substring(4));
         int index2 = values[0];
         if (index2 >= 0 && index2 <= 360) {
            int index3 = values[1];
            if (index3 >= 0 && index3 <= 100) {
               int index4 = values[2];
               if (index4 >= 0 && index4 <= 100) {
                  return Color.getHSBColor((float)index2 / 360.0F, (float)index3 / 100.0F, (float)index4 / 100.0F);
               } else {
                  throw CommandExceptionFactory.createSimpleCommandExceptionType("Brightness value must be between 0-100", new Object[0]).createWithContext(stringReader);
               }
            } else {
               throw CommandExceptionFactory.createSimpleCommandExceptionType("Saturation value must be between 0-100", new Object[0]).createWithContext(stringReader);
            }
         } else {
            throw CommandExceptionFactory.createSimpleCommandExceptionType("Hue value must be between 0-360", new Object[0]).createWithContext(stringReader);
         }
      } else {
         Formatting formatting = this.parseFormatting(text);
         if (formatting != null) {
            return new Color(formatting.getColorValue(), false);
         } else {
            int[] values2 = this.parseColorComponents(stringReader, text);

            for (int i = 0; i < values2.length; i++) {
               int index5 = values2[i];
               if (index5 < 0 || index5 > 255) {
                  throw CommandExceptionFactory.createSimpleCommandExceptionType("%s value must be between 0-255", new Object[]{stringArray[i]}).createWithContext(stringReader);
               }
            }

            return new Color(values2[0], values2[1], values2[2], values2.length == 4 ? values2[3] : 255);
         }
      }
   }

   public CompletableFuture listSuggestions(CommandContext context, SuggestionsBuilder suggestionsBuilder) {
      String text = suggestionsBuilder.getRemainingLowerCase();
      if (text.isEmpty()) {
         suggestionsBuilder.suggest("#");
         suggestionsBuilder.suggest("hsb:");
         return suggestionsBuilder.buildFuture();
      } else {
         if (text.startsWith("#")) {
            suggestionsBuilder.suggest(text);
         } else if (text.startsWith("h")) {
            if (text.startsWith("hsb:")) {
               suggestionsBuilder.suggest(text);
            } else {
               suggestionsBuilder.suggest("hsb:");
            }
         } else if (!Character.isDigit(text.charAt(0))) {
            return SuggestionMatcher.suggestMatching(Arrays.stream(Formatting.values()).filter(Formatting::isColor).map(Formatting::getName), suggestionsBuilder);
         }

         return suggestionsBuilder.buildFuture();
      }
   }

   private int[] parseColorComponents(StringReader stringReader, String text) throws CommandSyntaxException {
      String[] names = text.split(",");
      if (names.length < 3) {
         throw CommandExceptionFactory.createSimpleCommandExceptionType("Color element must have three values (with optional alpha value), either RGB(A) or hsb:HSB", new Object[0])
            .createWithContext(stringReader);
      } else {
         int[] values = new int[names.length];

         for (int i = 0; i < names.length; i++) {
            values[i] = Integer.parseInt(names[i]);
         }

         return values;
      }
   }

   private Formatting parseFormatting(String text) {

      for (Formatting formatting : Formatting.values()) {
         if (formatting.isColor() && text.equalsIgnoreCase(formatting.getName())) {
            return formatting;
         }
      }

      return null;
   }

   public Collection getExamples() {
      return listValue;
   }

   public static Color getColor(CommandContext context, String text) {
      return (Color)context.getArgument(text, Color.class);
   }

   public static LhColorArgumentType createLhColorArgumentType() {
      return new LhColorArgumentType();
   }

   public Object parse(StringReader stringReader) throws CommandSyntaxException {
      return this.parseColor(stringReader);
   }
}
