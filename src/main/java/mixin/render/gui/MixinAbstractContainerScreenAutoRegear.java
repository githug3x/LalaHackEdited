package mixin.render.gui;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.modules.combat.AntiRegearModule;
import lalahack.mod.modules.combat.AutoRegearModule;

@Mixin({HandledScreen.class})
public abstract class MixinAbstractContainerScreenAutoRegear {
   @Inject(
      method = {"render"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$hideAutoRegearContainer(DrawContext context, int index, int index2, float value, CallbackInfo callbackInfo) {
      if (AutoRegearModule.shouldDisplaySilently() || AntiRegearModule.isAntiRegearActive()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"renderBackground"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$hideAutoRegearBackground(DrawContext context, int index, int index2, float value, CallbackInfo callbackInfo) {
      if (AutoRegearModule.shouldDisplaySilently() || AntiRegearModule.isAntiRegearActive()) {
         callbackInfo.cancel();
      }
   }
}
