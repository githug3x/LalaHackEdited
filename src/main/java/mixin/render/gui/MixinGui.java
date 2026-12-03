package mixin.render.gui;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.LaLaHack;
import lalahack.api.events.render.Render2DEvent;
import lalahack.api.runtime.Globals;
import lalahack.mod.modules.render.NoRenderModule;

@Mixin({InGameHud.class})
public class MixinGui {
   @Inject(
      method = {"render"},
      at = {@At("RETURN")}
   )
   public void render(DrawContext context, RenderTickCounter renderTickCounter, CallbackInfo callbackInfo) {
      boolean flag = MinecraftClient.getInstance().getDebugHud().shouldShowDebugHud();
      if (!flag) {
         if (LaLaHack.shaderManager != null) {
            LaLaHack.shaderManager.flushRenderers();
            LaLaHack.shaderManager.setupBatchRendering(context);
         }

         try {
            Render2DEvent event = new Render2DEvent(context, renderTickCounter.getTickProgress(true));
            Globals.eventBus.post(event);
         } finally {
            if (LaLaHack.shaderManager != null) {
               LaLaHack.shaderManager.flushTextBatch();
            }
         }
      }
   }

   @Inject(
      method = {"renderStatusEffectOverlay"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$noPotionIcons(DrawContext context, RenderTickCounter renderTickCounter, CallbackInfo callbackInfo) {
      NoRenderModule noRenderModule = NoRenderModule.getNoRenderModule();
      if (noRenderModule != null && NoRenderModule.isSettingActive(noRenderModule.potionsIconSetting)) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"renderPortalOverlay"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$noPortal(DrawContext context, float value, CallbackInfo callbackInfo) {
      NoRenderModule noRenderModule = NoRenderModule.getNoRenderModule();
      if (noRenderModule != null && NoRenderModule.isSettingActive(noRenderModule.portalSetting)) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"renderNauseaOverlay"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$noNausea(DrawContext context, float value, CallbackInfo callbackInfo) {
      NoRenderModule noRenderModule = NoRenderModule.getNoRenderModule();
      if (noRenderModule != null && NoRenderModule.isSettingActive(noRenderModule.nauseaSetting)) {
         callbackInfo.cancel();
      }
   }
}
