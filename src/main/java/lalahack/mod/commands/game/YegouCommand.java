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
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import lalahack.mod.commands.base.Command;
import lalahack.mod.gui.hud.NearbyPlayersHud;
public class YegouCommand extends Command {
   public YegouCommand() {
      super(new String[]{"yegou"});
      this.setLabel("Manage the yegou (wild dog) list.");
   }

   @Override
   public void createArgumentBuilder(LiteralArgumentBuilder literalArgumentBuilder) {
      ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)literalArgumentBuilder.then(
                  Command.literal("list").executes(this::announceYegouCount)
               ))
               .then(Command.literal("announce").executes(this::showYegouList)))
            .then(
               Command.literal("add")
                  .then(
                     Command.argument("username", StringArgumentType.greedyString())
                        .suggests(this::suggestAddCandidates)
                        .executes(this::addYegouCommand)
                  )
            ))
         .then(
            Command.literal("remove")
               .then(
                  Command.argument("username", StringArgumentType.greedyString())
                     .suggests(this::suggestRemoveCandidates)
                     .executes(this::removeYegouCommand)
               )
         );
   }

   private static String randomSuffix() {
      StringBuilder stringBuilder = new StringBuilder(4);

      for (int i = 0; i < 4; i++) {
         stringBuilder.append((char)(97 + ThreadLocalRandom.current().nextInt(26)));
      }

      return stringBuilder.toString();
   }

   private CompletableFuture suggestPlayers(SuggestionsBuilder suggestionsBuilder) {
      if (mc.player != null && mc.world != null) {
         String text = suggestionsBuilder.getRemainingLowerCase();
         NearbyPlayersHud nearbyPlayersHud = lalahack.LaLaHack.moduleManager == null ? null : (NearbyPlayersHud)lalahack.LaLaHack.moduleManager.getModule(NearbyPlayersHud.class);
         double value = nearbyPlayersHud == null ? 64.0 : (Double)nearbyPlayersHud.rangeSetting.getValue();
         double value2 = value * value;
         mc.world
            .getPlayers()
            .stream()
            .filter(YegouCommand::isOtherPlayer)
            .filter(entry -> isPlayerInRange(value2, entry))
            .map(YegouCommand::playerName)
            .filter(name -> matchesNameQuery(text, name))
            .sorted(String.CASE_INSENSITIVE_ORDER)
            .forEach(suggestionsBuilder::suggest);
         return suggestionsBuilder.buildFuture();
      } else {
         return suggestionsBuilder.buildFuture();
      }
   }

   private static boolean matchesNameQuery(String text, String text2) {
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

   private int removeYegouCommand(CommandContext context) throws CommandSyntaxException {
      String text = StringArgumentType.getString(context, "username");
      if (!lalahack.LaLaHack.yegouListManager.isYegou(text)) {
         return this.showError("{green}%s{reset} \u4e0d\u5728\u91ce\u72d7\u540d\u5355\u4e2d.", new Object[]{text});
      } else if (lalahack.LaLaHack.yegouListManager.containsYegouName(text)) {
         return this.sendError("{red}%s{reset} \u662f\u5185\u7f6e\u91ce\u72d7, \u4e0d\u53ef\u5220\u9664.", new Object[]{text});
      } else {
         lalahack.LaLaHack.yegouListManager.removeYegou(text);
         if (mc.getNetworkHandler() != null) {
            String text2 = "msg " + text + " \u4f60\u5df2\u88ab\u53d6\u4e0b\u72d7\u94fe\u8131\u79bb\u91ce\u72d7\u540d\u5355 " + randomSuffix();
            mc.getNetworkHandler().sendChatCommand(text2);
         }

         return this.showError("\u5df2\u5c06 {green}%s{reset} \u79fb\u51fa\u91ce\u72d7\u540d\u5355", new Object[]{text});
      }
   }

   private CompletableFuture suggestRemoveCandidates(CommandContext context, SuggestionsBuilder suggestionsBuilder) throws CommandSyntaxException {
      return this.suggestPlayers(suggestionsBuilder);
   }

   private int addYegouCommand(CommandContext context) throws CommandSyntaxException {
      String text = StringArgumentType.getString(context, "username");
      if (lalahack.LaLaHack.yegouListManager.isYegou(text)) {
         return this.showError("{green}%s{reset} \u5df2\u5728\u91ce\u72d7\u540d\u5355\u4e2d.", new Object[]{text});
      } else {
         if (lalahack.LaLaHack.yegouListManager.addYegou(text) && mc.getNetworkHandler() != null) {
            String text2 = "msg "
               + text
               + " \u4f60\u56e0\u4e3a\u65e0\u8111\u72d7\u53eb\u5df2\u88ab\u5224\u5b9a\u4e3a\u91ce\u72d7\u6234\u4e0a\u72d7\u94fe\u8fdb\u5165\u91ce\u72d7\u540d\u5355 "
               + randomSuffix();
            mc.getNetworkHandler().sendChatCommand(text2);
         }

         return this.showError("\u5df2\u5c06 {green}%s{reset} \u52a0\u5165\u91ce\u72d7\u540d\u5355", new Object[]{text});
      }
   }

   private CompletableFuture suggestAddCandidates(CommandContext context, SuggestionsBuilder suggestionsBuilder) throws CommandSyntaxException {
      return this.suggestPlayers(suggestionsBuilder);
   }

   private int showYegouList(CommandContext context) throws CommandSyntaxException {
      if (mc.player != null && mc.getNetworkHandler() != null) {
         List<String> list = lalahack.LaLaHack.yegouListManager.getListValue();
         String text;
         if (list.isEmpty()) {
            text = "!!!\u5f53\u524d\u91ce\u72d7\u540d\u5355: (\u7a7a)";
         } else {
            StringJoiner stringJoiner = new StringJoiner(", ");
            list.forEach(stringJoiner::add);
            text = "!!!\u5f53\u524d\u91ce\u72d7\u540d\u5355: " + stringJoiner;
         }

         mc.getNetworkHandler().sendChatMessage(text + " " + randomSuffix());
         return this.getSuccessCode();
      } else {
         return this.sendError("\u65e0\u6cd5\u53d1\u9001.", new Object[0]);
      }
   }

   private int announceYegouCount(CommandContext context) throws CommandSyntaxException {
      List<String> list = lalahack.LaLaHack.yegouListManager.getListValue();
      if (list.isEmpty()) {
         return this.showError("\u91ce\u72d7\u540d\u5355\u4e3a\u7a7a.", new Object[0]);
      } else {
         StringJoiner stringJoiner = new StringJoiner(", ");
         list.forEach(stringJoiner::add);
         return this.showError("\u91ce\u72d7\u540d\u5355 (%s): %s", new Object[]{list.size(), stringJoiner});
      }
   }
}
