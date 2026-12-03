package lalahack.mod.commands.client;

import bichi.event.system.Subscribe;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import lalahack.api.events.input.KeyPressEvent;
import lalahack.api.runtime.Globals;
import lalahack.mod.commands.base.Command;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Keybind;
import lalahack.util.types.commands.KeybindArgumentType;
import lalahack.util.types.commands.ModuleArgumentType;
import lalahack.util.types.helpers.KeybindUtil;
public class BindCommand extends Command {
   private Module pendingModule;

   public BindCommand() {
      super(new String[]{"bind", "setbind"});
      this.setLabel("Sets a key bind for a module");
      Globals.eventBus.register(this);
   }

   @Override
   public void createArgumentBuilder(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.then(
         ((RequiredArgumentBuilder)Command.argument("module", ModuleArgumentType.createModuleArgumentType(true))
               .then(Command.argument("keybind", KeybindArgumentType.createKeybindArgumentType()).executes(this::applyKeybindArgument)))
            .executes(this::promptForBindKey)
      );
   }

   @Subscribe
   public void onKeyPress(KeyPressEvent keyPressEvent) {
      if (!isNotInGame() && this.pendingModule != null && keyPressEvent.getCountValue() != -1) {
         if (keyPressEvent.getCountValue() == 256) {
            this.pendingModule = null;
            this.sendError("Operation canceled.", new Object[0]);
         } else {
            this.pendingModule.keybind.setValue(Keybind.createKeybind(keyPressEvent.getCountValue()));
            this.showError(
               "Bind for {green} %s {} set to {green} %s", new Object[]{this.pendingModule.getName(), KeybindUtil.getKeybindName(this.pendingModule.getKeybind())}
            );
            this.pendingModule = null;
         }
      }
   }

   private int promptForBindKey(CommandContext context) throws CommandSyntaxException {
      this.pendingModule = (Module)context.getArgument("module", Module.class);
      return this.showError("Press any key...", new Object[0]);
   }

   private int applyKeybindArgument(CommandContext context) throws CommandSyntaxException {
      Module module = (Module)context.getArgument("module", Module.class);
      Keybind keybind = (Keybind)context.getArgument("keybind", Keybind.class);
      module.keybind.setValue(keybind);
      return this.showError("Bind for {green} %s {} set to {green} %s", new Object[]{module.getName(), KeybindUtil.getKeybindName(keybind)});
   }
}
