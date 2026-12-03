package mixin.render;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.modules.render.NoRenderModule;

@Mixin({InGameOverlayRenderer.class})
public class MixinScreenEffectRenderer {
   @Inject(
      method = {"renderFireOverlay"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void lalahack$noFire(MatrixStack matrices, VertexConsumerProvider vertexConsumerProvider, Sprite sprite, CallbackInfo callbackInfo) {
      NoRenderModule noRenderModule = NoRenderModule.getNoRenderModule();
      if (noRenderModule != null && NoRenderModule.isSettingActive(noRenderModule.fireOverlaySetting)) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"renderUnderwaterOverlay"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void lalahack$noWater(MinecraftClient client, MatrixStack matrices, VertexConsumerProvider vertexConsumerProvider, CallbackInfo callbackInfo) {
      NoRenderModule noRenderModule = NoRenderModule.getNoRenderModule();
      if (noRenderModule != null && NoRenderModule.isSettingActive(noRenderModule.waterOverlaySetting)) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"renderInWallOverlay"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void lalahack$noBlock(Sprite sprite, MatrixStack matrices, VertexConsumerProvider vertexConsumerProvider, CallbackInfo callbackInfo) {
      NoRenderModule noRenderModule = NoRenderModule.getNoRenderModule();
      if (noRenderModule != null && NoRenderModule.isSettingActive(noRenderModule.blockOverlaySetting)) {
         callbackInfo.cancel();
      }
   }
}
