package lalahack.util.types.commands;

import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
public class CommandExceptionFactory {
   public static SimpleCommandExceptionType createSimpleCommandExceptionType(String text, Object[] value) {
      return new SimpleCommandExceptionType(new LiteralMessage(String.format(text, value)));
   }
}
