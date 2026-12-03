package lalahack.util.types.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import lalahack.api.runtime.SuggestionMatcher;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Configurable;
public class ModuleArgumentType implements ArgumentType {
   private final boolean flagValue;

   public ModuleArgumentType(boolean IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1) {
      this.flagValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1;
   }

   public Module parseModule(StringReader stringReader) throws CommandSyntaxException {
      String text = stringReader.readString().toLowerCase();

      for (Module module : lalahack.LaLaHack.moduleManager.getModules()) {
         if (text.equalsIgnoreCase(module.getName()) || module.getName().startsWith(text)) {
            return module;
         }
      }

      throw CommandExceptionFactory.createSimpleCommandExceptionType("Invalid module", new Object[0]).createWithContext(stringReader);
   }

   public CompletableFuture listSuggestions(CommandContext context, SuggestionsBuilder suggestionsBuilder) {
      return SuggestionMatcher.suggestMatching(lalahack.LaLaHack.moduleManager.getModules(), Configurable::getName, suggestionsBuilder);
   }

   public static ModuleArgumentType createModuleArgumentType() {
      return createModuleArgumentType(false);
   }

   public static ModuleArgumentType createModuleArgumentType(boolean flag) {
      return new ModuleArgumentType(flag);
   }

   public static Module getModule(CommandContext context, String text) {
      return (Module)context.getArgument(text, Module.class);
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public Object parse(StringReader stringReader) throws CommandSyntaxException {
      return this.parseModule(stringReader);
   }
}
