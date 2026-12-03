package mixin.render.gui;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.gui.text.ImeOverlayRenderer;
import lalahack.mod.modules.render.NoRenderModule;

@Mixin({Screen.class})
public abstract class MixinScreen {
   @Shadow
   @Final
   protected MinecraftClient client;

   @Shadow
   public abstract boolean shouldPause();

   @Inject(
      method = {"renderBackground"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$noInGameScreenBackground(DrawContext context, int index, int index2, float value, CallbackInfo callbackInfo) {
      if (this.client.world != null && this.lalahack$shouldCancelScreenBackground()) {
         this.client.inGameHud.renderDeferredSubtitles();
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"renderInGameBackground"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$noTransparentBackground(DrawContext context, CallbackInfo callbackInfo) {
      if (this.client.world != null && this.lalahack$shouldCancelScreenBackground()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"applyBlur"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void didahack$skipVanillaMenuBlur(DrawContext context, CallbackInfo callbackInfo) {
      if (this.client.world != null && this.shouldPause() && NoRenderModule.shouldHidePauseMenuBackground()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"renderDarkening(Lnet/minecraft/client/gui/DrawContext;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void didahack$skipVanillaMenuTexture(DrawContext context, CallbackInfo callbackInfo) {
      if (this.client.world != null && this.shouldPause() && NoRenderModule.shouldHidePauseMenuBackground()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"renderWithTooltip"},
      at = {@At("RETURN")}
   )
   private void lalahack$drawImeOverlay(DrawContext context, int index, int index2, float value, CallbackInfo callbackInfo) {
      ImeOverlayRenderer.render(context);
   }

   @Unique
   private boolean lalahack$shouldCancelScreenBackground() {
      boolean flag = (Object)this instanceof HandledScreen;
      boolean flag2 = this.shouldPause();
      return flag && NoRenderModule.shouldHideContainerBackground() || flag2 && NoRenderModule.shouldHidePauseMenuBackground();
   }
}
