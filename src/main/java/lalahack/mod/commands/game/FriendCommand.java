package lalahack.mod.commands.game;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import lalahack.api.runtime.SuggestionMatcher;
import lalahack.mod.commands.base.Command;
import lalahack.mod.gui.hud.NearbyPlayersHud;
import lalahack.mod.modules.misc.FriendModule;
public class FriendCommand extends Command {
   public FriendCommand() {
      super(new String[]{"friend", "friends", "f"});
      this.setLabel("Manages your friends list");
   }

   @Override
   public void createArgumentBuilder(LiteralArgumentBuilder literalArgumentBuilder) {
      ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)literalArgumentBuilder.then(
                        Command.literal("list").executes(this::listFriendsCommand)
                     ))
                     .then(Command.literal("clear").executes(this::clearFriendsCommand)))
                  .then(
                     Command.literal("save")
                        .then(
                           Command.argument("name", StringArgumentType.word())
                              .suggests(FriendCommand::suggestSaveConfigNames)
                              .executes(this::saveFriendConfigCommand)
                        )
                  ))
               .then(
                  Command.literal("load")
                     .then(
                        Command.argument("name", StringArgumentType.word())
                           .suggests(FriendCommand::suggestLoadConfigNames)
                           .executes(this::loadFriendConfigCommand)
                     )
               ))
            .then(
               Command.literal("add")
                  .then(
                     Command.argument("username", StringArgumentType.greedyString())
                        .suggests(this::suggestAddCandidates)
                        .executes(this::addFriendCommand)
                  )
            ))
         .then(
            Command.literal("remove")
               .then(
                  Command.argument("username", StringArgumentType.greedyString())
                     .suggests(this::suggestRemoveCandidates)
                     .executes(this::removeFriendCommand)
               )
         );
   }

   private CompletableFuture suggestNearbyPlayers(SuggestionsBuilder suggestionsBuilder) {
      if (mc.player != null && mc.world != null) {
         String text = suggestionsBuilder.getRemainingLowerCase();
         NearbyPlayersHud nearbyPlayersHud = lalahack.LaLaHack.moduleManager == null ? null : (NearbyPlayersHud)lalahack.LaLaHack.moduleManager.getModule(NearbyPlayersHud.class);
         double value = nearbyPlayersHud == null ? 64.0 : (Double)nearbyPlayersHud.rangeSetting.getValue();
         double value2 = value * value;
         mc.world
            .getPlayers()
            .stream()
            .filter(FriendCommand::isOtherPlayer)
            .filter(entry -> isPlayerInRange(value2, entry))
            .map(FriendCommand::playerName)
            .filter(name -> matchesFriendNameQuery(text, name))
            .sorted(String.CASE_INSENSITIVE_ORDER)
            .forEach(suggestionsBuilder::suggest);
         return suggestionsBuilder.buildFuture();
      } else {
         return suggestionsBuilder.buildFuture();
      }
   }

   private static boolean matchesFriendNameQuery(String text, String text2) {
      return text2.toLowerCase(Locale.ROOT).contains(text);
   }

   private static String playerName(AbstractClientPlayerEntity abstractClientPlayerEntity) {
      return abstractClientPlayerEntity.getGameProfile().name();
   }

   private static boolean isPlayerInRange(double value, AbstractClientPlayerEntity abstractClientPlayerEntity) {
      return mc.player.squaredDistanceTo(abstractClientPlayerEntity) <= value;
   }

   private static boolean isOtherPlayer(AbstractClientPlayerEntity abstractClientPlayerEntity) {
      return abstractClientPlayerEntity != mc.player;
   }

   private int removeFriendCommand(CommandContext context) throws CommandSyntaxException {
      String text = StringArgumentType.getString(context, "username");
      if (!lalahack.LaLaHack.friendManager.isFriendByName(text)) {
         return this.showError("{green} %s {reset} is not on your friends list.", new Object[]{text});
      } else {
         lalahack.LaLaHack.friendManager.removeFriend(text);
         return this.showError("Removed {green} %s {reset} from your friends list", new Object[]{text});
      }
   }

   private CompletableFuture suggestRemoveCandidates(CommandContext context, SuggestionsBuilder suggestionsBuilder) throws CommandSyntaxException {
      return this.suggestNearbyPlayers(suggestionsBuilder);
   }

   private int addFriendCommand(CommandContext context) throws CommandSyntaxException {
      String text = StringArgumentType.getString(context, "username");
      if (lalahack.LaLaHack.friendManager.isFriendByName(text)) {
         return this.showError("{green} %s {reset} is already on your friends list.", new Object[]{text});
      } else {
         if (lalahack.LaLaHack.friendManager.addFriend(text)) {
            FriendModule.sendAddedMessage(text);
         }

         return this.showError("Added {green} %s {reset} to your friends list", new Object[]{text});
      }
   }

   private CompletableFuture suggestAddCandidates(CommandContext context, SuggestionsBuilder suggestionsBuilder) throws CommandSyntaxException {
      return this.suggestNearbyPlayers(suggestionsBuilder);
   }

   private int loadFriendConfigCommand(CommandContext context) throws CommandSyntaxException {
      String text = StringArgumentType.getString(context, "name");
      return lalahack.LaLaHack.configManager.loadFriendConfig(text)
         ? this.showError("Loaded friend list {green}%s{reset} into DefaultFriend", new Object[]{text})
         : this.sendError("Friend list not found or invalid", new Object[0]);
   }

   private static CompletableFuture suggestLoadConfigNames(CommandContext context, SuggestionsBuilder suggestionsBuilder) throws CommandSyntaxException {
      return SuggestionMatcher.suggestMatching(lalahack.LaLaHack.configManager.listFriendConfigs(), suggestionsBuilder);
   }

   private int saveFriendConfigCommand(CommandContext context) throws CommandSyntaxException {
      String text = StringArgumentType.getString(context, "name");
      return lalahack.LaLaHack.configManager.saveFriendConfig(text)
         ? this.showError("Saved friend list as {green}%s{reset}", new Object[]{text})
         : this.sendError("Invalid or unavailable friend list name", new Object[0]);
   }

   private static CompletableFuture suggestSaveConfigNames(CommandContext context, SuggestionsBuilder suggestionsBuilder) throws CommandSyntaxException {
      return SuggestionMatcher.suggestMatching(lalahack.LaLaHack.configManager.listFriendConfigs(), suggestionsBuilder);
   }

   private int clearFriendsCommand(CommandContext context) throws CommandSyntaxException {
      lalahack.LaLaHack.friendManager.clearFriends();
      return this.showError("Cleared friends list", new Object[0]);
   }

   private int listFriendsCommand(CommandContext context) throws CommandSyntaxException {
      List<String> list = lalahack.LaLaHack.friendManager.getListValue();
      if (list.isEmpty()) {
         return this.showError("You have no friends :(", new Object[0]);
      } else {
         StringJoiner stringJoiner = new StringJoiner(",");
         list.forEach(stringJoiner::add);
         return this.showError("Friends (%s): %s", new Object[]{list.size(), stringJoiner});
      }
   }
}
