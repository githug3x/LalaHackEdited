package lalahack.mod.commands.game;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.registry.Registries;
import lalahack.api.runtime.SuggestionMatcher;
import lalahack.mod.commands.base.Command;
import lalahack.mod.modules.combat.AutoRegearModule;
public class AutoRegearKitCommand extends Command {
   public AutoRegearKitCommand() {
      super(new String[]{"kit"});
      this.setLabel("Create, remove, and list AutoRegear kits");
   }

   @Override
   public void createArgumentBuilder(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(Command.literal("list").executes(this::executeListKits));
      literalArgumentBuilder.then(Command.literal("create").then(Command.argument("name", StringArgumentType.word()).executes(this::executeCreateKit)));
      literalArgumentBuilder.then(Command.literal("add").then(Command.argument("name", StringArgumentType.word()).executes(this::executeAddKit)));
      literalArgumentBuilder.then(
         Command.literal("delete")
            .then(
               Command.argument("name", StringArgumentType.word())
                  .suggests(AutoRegearKitCommand::suggestKitNamesForDelete)
                  .executes(this::executeDeleteKit)
            )
      );
      literalArgumentBuilder.then(
         Command.literal("del")
            .then(
               Command.argument("name", StringArgumentType.word())
                  .suggests(AutoRegearKitCommand::suggestKitNamesForDel)
                  .executes(this::executeDelKit)
            )
      );
      literalArgumentBuilder.then(
         Command.literal("remove")
            .then(
               Command.argument("name", StringArgumentType.word())
                  .suggests(AutoRegearKitCommand::suggestKitNamesForRemove)
                  .executes(this::executeRemoveKit)
            )
      );
   }

   private int runListKits() {
      List<String> list = listKitNames();
      return list.isEmpty()
         ? this.showError("No kits found. Create one with {green}kit create <name>{reset}.", new Object[0])
         : this.showError("Saved kits: {green}%s", new Object[]{String.join(", ", list)});
   }

   private int runCreateKit(String text) {
      if (mc.player == null) {
         return this.sendError("You must be in-game to create a kit", new Object[0]);
      } else {
         Path path = AutoRegearModule.resolveKitPath(text);
         if (path == null) {
            return this.sendError("Invalid kit name", new Object[0]);
         } else {
            try {
               Files.createDirectories(AutoRegearModule.getKitDir());

               try (BufferedWriter bufferedWriter = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                  for (int i = 0; i < 40; i++) {
                     bufferedWriter.write(i + ":" + Registries.ITEM.getId(mc.player.getInventory().getStack(i).getItem()));
                     bufferedWriter.newLine();
                  }
               }

               return this.showError("Kit {green}%s{reset} created", new Object[]{text});
            } catch (Exception cause) {
               return this.sendError("Failed to create kit %s", new Object[]{text});
            }
         }
      }
   }

   private int runDeleteKit(String text) {
      Path path = AutoRegearModule.resolveKitPath(text);
      if (path == null) {
         return this.sendError("Invalid kit name", new Object[0]);
      } else {
         try {
            return Files.deleteIfExists(path)
               ? this.showError("Kit {green}%s{reset} removed", new Object[]{text})
               : this.sendError("Kit %s not found", new Object[]{text});
         } catch (Exception cause) {
            return this.sendError("Could not remove kit %s", new Object[]{text});
         }
      }
   }

   private static List<String> listKitNames() {
      Path path = AutoRegearModule.getKitDir();
      if (!Files.isDirectory(path)) {
         return List.of();
      } else {
         try {
            List<String> list;
            try (Stream<Path> stream = Files.list(path)) {
               list = stream.filter(AutoRegearKitCommand::isKitFile).map(AutoRegearKitCommand::stripKitExtension).sorted().toList();
            }

            return list;
         } catch (Exception cause) {
            return List.of();
         }
      }
   }

   private static String stripKitExtension(Path path) {
      return path.getFileName().toString().replaceFirst("\\.kit$", "");
   }

   private static boolean isKitFile(Path path) {
      return Files.isRegularFile(path) && path.getFileName().toString().endsWith(".kit");
   }

   private int executeRemoveKit(CommandContext context) throws CommandSyntaxException {
      return this.runDeleteKit(StringArgumentType.getString(context, "name"));
   }

   private static CompletableFuture suggestKitNamesForRemove(CommandContext context, SuggestionsBuilder suggestionsBuilder) throws CommandSyntaxException {
      return SuggestionMatcher.suggestMatching(listKitNames(), suggestionsBuilder);
   }

   private int executeDelKit(CommandContext context) throws CommandSyntaxException {
      return this.runDeleteKit(StringArgumentType.getString(context, "name"));
   }

   private static CompletableFuture suggestKitNamesForDel(CommandContext context, SuggestionsBuilder suggestionsBuilder) throws CommandSyntaxException {
      return SuggestionMatcher.suggestMatching(listKitNames(), suggestionsBuilder);
   }

   private int executeDeleteKit(CommandContext context) throws CommandSyntaxException {
      return this.runDeleteKit(StringArgumentType.getString(context, "name"));
   }

   private static CompletableFuture suggestKitNamesForDelete(CommandContext context, SuggestionsBuilder suggestionsBuilder) throws CommandSyntaxException {
      return SuggestionMatcher.suggestMatching(listKitNames(), suggestionsBuilder);
   }

   private int executeAddKit(CommandContext context) throws CommandSyntaxException {
      return this.runCreateKit(StringArgumentType.getString(context, "name"));
   }

   private int executeCreateKit(CommandContext context) throws CommandSyntaxException {
      return this.runCreateKit(StringArgumentType.getString(context, "name"));
   }

   private int executeListKits(CommandContext context) throws CommandSyntaxException {
      return this.runListKits();
   }
}
