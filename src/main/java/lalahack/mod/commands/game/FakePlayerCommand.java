package lalahack.mod.commands.game;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import lalahack.mod.commands.base.Command;
import lalahack.mod.modules.misc.FakePlayerModule;

public final class FakePlayerCommand extends Command {
   public FakePlayerCommand() {
      super(new String[]{"fakeplayer"});
      this.setLabel("Toggles FakePlayer or its movement recording and playback");
   }

   @Override
   public void createArgumentBuilder(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(this::toggleFakePlayerCommand);
      literalArgumentBuilder.then(Command.literal("record").executes(this::toggleRecordCommand));
      literalArgumentBuilder.then(Command.literal("play").executes(this::togglePlayCommand));
   }

   private int toggleFakePlayer() {
      FakePlayerModule fakePlayerModule = getFakePlayerModule();
      if (fakePlayerModule == null) {
         return this.sendError("FakePlayer is not initialized", new Object[0]);
      } else {
         fakePlayerModule.toggle();
         return this.showError("FakePlayer is now %s", new Object[]{fakePlayerModule.isEnabled() ? "{green}enabled" : "{red}disabled"});
      }
   }

   private int toggleRecord() {
      FakePlayerModule fakePlayerModule = getFakePlayerModule();
      if (fakePlayerModule == null) {
         return this.sendError("FakePlayer is not initialized", new Object[0]);
      } else {
         boolean flag = !(Boolean)fakePlayerModule.recordSetting.getValue();
         fakePlayerModule.recordSetting.setValue(flag);
         return this.showError("FakePlayer recording is now %s", new Object[]{flag ? "{green}enabled" : "{red}disabled"});
      }
   }

   private int togglePlay() {
      FakePlayerModule fakePlayerModule = getFakePlayerModule();
      if (fakePlayerModule == null) {
         return this.sendError("FakePlayer is not initialized", new Object[0]);
      } else {
         boolean flag = !(Boolean)fakePlayerModule.playSetting.getValue();
         fakePlayerModule.playSetting.setValue(flag);
         return this.showError("FakePlayer playback is now %s", new Object[]{flag ? "{green}enabled" : "{red}disabled"});
      }
   }

   private static FakePlayerModule getFakePlayerModule() {
      return lalahack.LaLaHack.moduleManager == null ? null : (FakePlayerModule)lalahack.LaLaHack.moduleManager.getModule(FakePlayerModule.class);
   }

   private int togglePlayCommand(CommandContext context) throws CommandSyntaxException {
      return this.togglePlay();
   }

   private int toggleRecordCommand(CommandContext context) throws CommandSyntaxException {
      return this.toggleRecord();
   }

   private int toggleFakePlayerCommand(CommandContext context) throws CommandSyntaxException {
      return this.toggleFakePlayer();
   }
}
