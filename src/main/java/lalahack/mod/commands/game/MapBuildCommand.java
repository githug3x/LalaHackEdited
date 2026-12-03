package lalahack.mod.commands.game;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import lalahack.mod.commands.base.Command;
import lalahack.mod.modules.client.MapDrawerModule;

public final class MapBuildCommand extends Command {
   public MapBuildCommand() {
      super(new String[]{"mapbuild"});
      this.setLabel("Lock, unlock, start, or stop MapDrawer");
   }

   @Override
   public void createArgumentBuilder(LiteralArgumentBuilder literalArgumentBuilder) {
      ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)literalArgumentBuilder.then(
                     Command.literal("lock").executes(this::runLock)
                  ))
                  .then(Command.literal("unlock").executes(this::runUnlock)))
               .then(Command.literal("start").executes(this::runStart)))
            .then(Command.literal("stop").executes(this::runStop)))
         .executes(this::showUsage);
   }

   private int executeBuildAction(String text) {
      MapDrawerModule mapDrawerModule = MapDrawerModule.mapDrawerModule;
      if (mapDrawerModule == null) {
         return this.sendError("MapDrawer is not initialized", new Object[0]);
      } else {
         return switch (text) {
            case "lock" -> mapDrawerModule.tickBuild()
            ? this.showError("MapDrawer preview locked", new Object[0])
            : this.sendError("MapDrawer has no loaded map", new Object[0]);
            case "unlock" -> {
               mapDrawerModule.resetState();
               yield this.showError("MapDrawer preview unlocked", new Object[0]);
            }
            case "start" -> mapDrawerModule.tickPreview()
            ? this.showError("MapDrawer building started", new Object[0])
            : this.sendError("MapDrawer has no loaded map", new Object[0]);
            case "stop" -> {
               mapDrawerModule.stopBuild();
               yield this.showError("MapDrawer building stopped", new Object[0]);
            }
            default -> this.sendError("Unknown mapbuild action", new Object[0]);
         };
      }
   }

   private int showUsage(CommandContext context) throws CommandSyntaxException {
      return this.showError("Usage: .mapbuild <lock|unlock|start|stop>", new Object[0]);
   }

   private int runStop(CommandContext context) throws CommandSyntaxException {
      return this.executeBuildAction("stop");
   }

   private int runStart(CommandContext context) throws CommandSyntaxException {
      return this.executeBuildAction("start");
   }

   private int runUnlock(CommandContext context) throws CommandSyntaxException {
      return this.executeBuildAction("unlock");
   }

   private int runLock(CommandContext context) throws CommandSyntaxException {
      return this.executeBuildAction("lock");
   }
}
