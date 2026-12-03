package lalahack.util.types.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import lalahack.mod.settings.enums.ui.NumberConstraint;
public class NumberArgumentType implements ArgumentType {
   private final Class typeValue;
   private final NumberConstraint numberConstraint;

   public NumberArgumentType(
      Class IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11, NumberConstraint IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1
   ) {
      this.typeValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll11;
      this.numberConstraint = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIlll1;
   }

   public Number parseNumber(StringReader stringReader) throws CommandSyntaxException {
      String text = stringReader.readString();
      Object object = null;
      if (this.typeValue.isAssignableFrom(Integer.class)) {
         object = Integer.valueOf(text);
      } else if (this.typeValue.isAssignableFrom(Double.class)) {
         object = Double.valueOf(text);
      } else if (this.typeValue.isAssignableFrom(Float.class)) {
         object = Float.valueOf(text);
      } else if (this.typeValue.isAssignableFrom(Long.class)) {
         object = Long.valueOf(text);
      }

      if (this.numberConstraint != null) {
         this.numberConstraint.checkNumber(stringReader, (Number)object);
      }

      if (object == null) {
         throw CommandExceptionFactory.createSimpleCommandExceptionType("Could not parse \"%s\"", new Object[]{text}).createWithContext(stringReader);
      } else {
         return (Number)object;
      }
   }

   public static NumberConstraint createNumberConstraint(Number number2, Number number3) {
      return (reader, number) -> validateRange(number2, number3, reader, number);
   }

   public static Number getNumberArgument(Class type, CommandContext context, String text) {
      return (Number)context.getArgument(text, type);
   }

   public static NumberArgumentType createNumberArgumentType(Class type) {
      return createNumberArgumentType(type, null);
   }

   public static NumberArgumentType createNumberArgumentType(Class type, NumberConstraint numberConstraint2) {
      return new NumberArgumentType(type, numberConstraint2);
   }

   public Class getTypeValue() {
      return this.typeValue;
   }

   public NumberConstraint getNumberConstraint() {
      return this.numberConstraint;
   }

   public Object parse(StringReader stringReader) throws CommandSyntaxException {
      return this.parseNumber(stringReader);
   }

   private static void validateRange(Number number, Number number2, StringReader stringReader, Number number3) throws CommandSyntaxException {
      double value = number3.doubleValue();
      if (number.doubleValue() > value) {
         throw CommandExceptionFactory.createSimpleCommandExceptionType("Value is less than minimum(%s)", new Object[]{number.toString()}).createWithContext(stringReader);
      } else if (number2.doubleValue() < value) {
         throw CommandExceptionFactory.createSimpleCommandExceptionType("Value is more than maximum(%s)", new Object[]{number2.toString()}).createWithContext(stringReader);
      }
   }
}
