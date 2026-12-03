package mixin.render.gui;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.screen.ChatInputSuggestor;
import net.minecraft.client.gui.screen.ChatInputSuggestor.SuggestionWindow;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import java.util.concurrent.CompletableFuture;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ChatInputSuggestor.class})
public abstract class MixinCommandSuggestions {
   @Shadow
   private net.minecraft.client.gui.screen.ChatInputSuggestor.SuggestionWindow window;
   @Shadow
   @Nullable
   private CompletableFuture pendingSuggestions;
   @Shadow
   @Nullable
   private ParseResults parse;
   @Shadow
   boolean completingSuggestions;
   @Shadow
   @Final
   TextFieldWidget textField;

   @Shadow
   protected abstract void showCommandSuggestions();

   @Inject(
      method = {"refresh"},
      at = {@At("RETURN")}
   )
   public void updateCommandInfo(CallbackInfo callbackInfo, @Local StringReader stringReader) {
      if (stringReader.canRead() && stringReader.getString().startsWith(lalahack.LaLaHack.commandManager.getLabel())) {
         stringReader.skip();
         CommandDispatcher commandDispatcher = lalahack.LaLaHack.commandManager.getCommandDispatcher();
         ParseResults parseResults = commandDispatcher.parse(stringReader, lalahack.LaLaHack.commandManager);
         this.parse = parseResults;
         if (this.window == null || !this.completingSuggestions) {
            this.pendingSuggestions = commandDispatcher.getCompletionSuggestions(parseResults, this.textField.getCursor());
            this.pendingSuggestions.thenRun(this::showSuggestionsWhenDone);
         }
      }
   }

   private void showSuggestionsWhenDone() {
      if (this.pendingSuggestions.isDone()) {
         this.showCommandSuggestions();
      }
   }
}
