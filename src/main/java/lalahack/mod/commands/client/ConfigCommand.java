package lalahack.mod.commands.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.loader.api.FabricLoader;
import lalahack.api.runtime.SuggestionMatcher;
import lalahack.mod.commands.base.Command;
public class ConfigCommand extends Command {
   public ConfigCommand() {
      super(new String[]{"config", "cfg"});
      this.setLabel("Save, load, clear, delete, and list module configurations");
   }

   @Override
   public void createArgumentBuilder(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(
         Command.literal("save")
            .then(
               Command.argument("name", StringArgumentType.word())
                  .suggests(ConfigCommand::suggestConfigNamesForSave)
                  .executes(this::executeSaveConfig)
            )
      );
      literalArgumentBuilder.then(
         Command.literal("load")
            .then(
               Command.argument("name", StringArgumentType.word())
                  .suggests(ConfigCommand::suggestConfigNamesForLoad)
                  .executes(this::executeLoadConfig)
            )
      );
      literalArgumentBuilder.then(
         Command.literal("del")
            .then(
               Command.argument("name", StringArgumentType.word())
                  .suggests(ConfigCommand::suggestConfigNamesForDel)
                  .executes(this::executeDelConfig)
            )
      );
      literalArgumentBuilder.then(
         Command.literal("delete")
            .then(
               Command.argument("name", StringArgumentType.word())
                  .suggests(ConfigCommand::suggestConfigNamesForDelete)
                  .executes(this::executeDeleteConfig)
            )
      );
      literalArgumentBuilder.then(Command.literal("list").executes(this::executeListConfigs));
      literalArgumentBuilder.then(Command.literal("clear").executes(this::executeClearConfigs));
      literalArgumentBuilder.then(Command.literal("folder").executes(this::executeOpenConfigFolder));
   }

   private int executeOpenConfigFolder(CommandContext context) throws CommandSyntaxException {
      Path path = FabricLoader.getInstance().getGameDir().resolve("lalahack");

      try {
         Runtime.getRuntime().exec(new String[]{"explorer", path.toAbsolutePath().toString()});
      } catch (Exception cause) {
         return this.sendError("\u65e0\u6cd5\u6253\u5f00\u914d\u7f6e\u6587\u4ef6\u5939", new Object[0]);
      }

      return this.showError("\u5df2\u6253\u5f00\u914d\u7f6e\u6587\u4ef6\u5939", new Object[0]);
   }

   private int executeClearConfigs(CommandContext context) throws CommandSyntaxException {
      return lalahack.LaLaHack.configManager.resetAllConfigs()
         ? this.showError("Cleared current config: all modules disabled and reset to defaults. Saved configs are untouched", new Object[0])
         : this.sendError("Failed to clear config", new Object[0]);
   }

   private int executeListConfigs(CommandContext context) throws CommandSyntaxException {
      List list = lalahack.LaLaHack.configManager.listConfigs();
      return list.isEmpty() ? this.showError("No saved configs", new Object[0]) : this.showError("Configs: {green}%s", new Object[]{String.join(", ", list)});
   }

   private int executeDeleteConfig(CommandContext context) throws CommandSyntaxException {
      return lalahack.LaLaHack.configManager.deleteConfig(StringArgumentType.getString(context, "name"))
         ? this.showError("Deleted config {green}%s", new Object[]{StringArgumentType.getString(context, "name")})
         : this.sendError("Config not found or could not be deleted", new Object[0]);
   }

   private static CompletableFuture suggestConfigNamesForDelete(CommandContext context, SuggestionsBuilder suggestionsBuilder) throws CommandSyntaxException {
      return SuggestionMatcher.suggestMatching(lalahack.LaLaHack.configManager.listConfigs(), suggestionsBuilder);
   }

   private int executeDelConfig(CommandContext context) throws CommandSyntaxException {
      return lalahack.LaLaHack.configManager.deleteConfig(StringArgumentType.getString(context, "name"))
         ? this.showError("Deleted config {green}%s", new Object[]{StringArgumentType.getString(context, "name")})
         : this.sendError("Config not found or could not be deleted", new Object[0]);
   }

   private static CompletableFuture suggestConfigNamesForDel(CommandContext context, SuggestionsBuilder suggestionsBuilder) throws CommandSyntaxException {
      return SuggestionMatcher.suggestMatching(lalahack.LaLaHack.configManager.listConfigs(), suggestionsBuilder);
   }

   private int executeLoadConfig(CommandContext context) throws CommandSyntaxException {
      return lalahack.LaLaHack.configManager.loadConfig(StringArgumentType.getString(context, "name"))
         ? this.showError("Loaded config {green}%s", new Object[]{StringArgumentType.getString(context, "name")})
         : this.sendError("Config not found or invalid", new Object[0]);
   }

   private static CompletableFuture suggestConfigNamesForLoad(CommandContext context, SuggestionsBuilder suggestionsBuilder) throws CommandSyntaxException {
      return SuggestionMatcher.suggestMatching(lalahack.LaLaHack.configManager.listConfigs(), suggestionsBuilder);
   }

   private int executeSaveConfig(CommandContext context) throws CommandSyntaxException {
      return lalahack.LaLaHack.configManager.saveConfig(StringArgumentType.getString(context, "name"))
         ? this.showError("Saved config {green}%s", new Object[]{StringArgumentType.getString(context, "name")})
         : this.sendError("Invalid or unavailable config name", new Object[0]);
   }

   private static CompletableFuture suggestConfigNamesForSave(CommandContext context, SuggestionsBuilder suggestionsBuilder) throws CommandSyntaxException {
      return SuggestionMatcher.suggestMatching(lalahack.LaLaHack.configManager.listConfigs(), suggestionsBuilder);
   }
}
