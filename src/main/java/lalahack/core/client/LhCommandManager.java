package lalahack.core.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import lalahack.mod.commands.base.Command;
import lalahack.mod.commands.client.BindCommand;
import lalahack.mod.commands.client.BindListHideCommand;
import lalahack.mod.commands.client.ConfigCommand;
import lalahack.mod.commands.client.DrawnCommand;
import lalahack.mod.commands.client.LhHelpCommand;
import lalahack.mod.commands.client.PrefixCommand;
import lalahack.mod.commands.client.ToggleCommand;
import lalahack.mod.commands.game.AutoRegearKitCommand;
import lalahack.mod.commands.game.FakePlayerCommand;
import lalahack.mod.commands.game.FriendCommand;
import lalahack.mod.commands.game.HoPrcCommand;
import lalahack.mod.commands.game.MapBuildCommand;
import lalahack.mod.commands.game.YegouCommand;
import lalahack.mod.settings.enums.player.Toggleable;
import lalahack.mod.settings.enums.ui.Configurable;
import lalahack.util.misc.render.LhColors;
public class LhCommandManager extends Configurable implements Toggleable {
   private static final Logger constantValue = LogManager.getLogger("Commands");
   private final CommandDispatcher<LhCommandManager> commandDispatcher = new CommandDispatcher<>();
   private final Map<String, Command> mapValue = new LinkedHashMap<>();
   private final List<Command> listValue = new LinkedList<>();
   private String label = ".";

   public LhCommandManager() {
      super("Commands");
   }

   public void registerCommands() {
      this.registerCommand(new BindCommand());
      this.registerCommand(new ConfigCommand());
      this.registerCommand(new DrawnCommand());
      this.registerCommand(new FakePlayerCommand());
      this.registerCommand(new FriendCommand());
      this.registerCommand(new LhHelpCommand());
      this.registerCommand(new BindListHideCommand());
      this.registerCommand(new HoPrcCommand());
      this.registerCommand(new AutoRegearKitCommand());
      this.registerCommand(new PrefixCommand());
      this.registerCommand(new ToggleCommand());
      this.registerCommand(new YegouCommand());
      this.registerCommand(new MapBuildCommand());
      constantValue.info("Registered {} commands", this.listValue.size());
      lalahack.LaLaHack.configManager.register(this);
   }

   public void executeCommand(String text) {
      try {
         int index = this.commandDispatcher.execute(text.substring(this.label.length()).trim(), this);
         if (index == 0) {
            Command.notifyFormatted("{red} Failed to execute command", LhColors.formattedMessageKey);
         }
      } catch (CommandSyntaxException commandSyntaxException) {
         constantValue.error("Failed to execute command", commandSyntaxException);
         Command.notify("{red} %s", LhColors.constantValue, new Object[]{commandSyntaxException.getMessage()});
      }
   }

   public void registerCommand(Command command) {
      this.listValue.add(command);
      String[] names = command.getStringArray();

      for (String text : names) {
         this.mapValue.put(text, command);
         LiteralArgumentBuilder literalArgumentBuilder = Command.literal(text);
         command.createArgumentBuilder(literalArgumentBuilder);
         this.commandDispatcher.register(literalArgumentBuilder);
      }
   }

   public void setLabel(String text) {
      this.label = text;
   }

   public String getLabel() {
      return this.label;
   }

   public Command getCommand(String text) {
      return (Command)this.mapValue.get(text);
   }

   public Set<String> getCommandNames() {
      return this.mapValue.keySet();
   }

   public List<Command> getListValue() {
      return this.listValue;
   }

   public CommandDispatcher<LhCommandManager> getCommandDispatcher() {
      return this.commandDispatcher;
   }

   @Override
   public JsonElement toJson() {
      JsonObject json = new JsonObject();
      json.addProperty("prefix", this.label);
      if (this.getCommand("hoprc") instanceof HoPrcCommand hoPrcCommand) {
         JsonObject json2 = new JsonObject();
         json2.addProperty("enabled", hoPrcCommand.isFlagValue());
         json2.addProperty("check", hoPrcCommand.isFlagValue2());
         json.add("hoprc", json2);
      }

      return json;
   }

   @Override
   public void fromJson(JsonElement element) {
      if (element != null && element.isJsonObject()) {
         JsonObject json = element.getAsJsonObject();
         if (json.has("prefix")) {
            this.setLabel(json.get("prefix").getAsString());
         }

         if (json.has("hoprc") && json.get("hoprc").isJsonObject() && this.getCommand("hoprc") instanceof HoPrcCommand hoPrcCommand) {
            JsonObject json2 = json.getAsJsonObject("hoprc");
            boolean flag = json2.has("enabled") && json2.get("enabled").getAsBoolean();
            boolean flag2 = !json2.has("check") || json2.get("check").getAsBoolean();
            hoPrcCommand.applyRuntimeFlags(flag, flag2);
         }
      }
   }

   @Override
   public String getFileName() {
      return "commands.json";
   }
}
