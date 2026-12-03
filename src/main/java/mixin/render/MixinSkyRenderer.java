package mixin.render;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.SkyRendering;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.gui.render.AmbienceRenderer;
import lalahack.mod.gui.render.PeakSkyRenderer;
import lalahack.mod.modules.render.AmbienceModule;
import lalahack.util.render.effects.EspRenderStyle;
import lalahack.util.render.effects.HaloStyle;

@Mixin({SkyRendering.class})
public class MixinSkyRenderer {
   @Inject(
      method = {"close"},
      at = {@At("TAIL")}
   )
   private void lalahack$releasePeakSky(CallbackInfo callbackInfo) {
      AmbienceRenderer.closePeakRenderer();
   }

   @WrapOperation(
      method = {"renderTopSky", "renderSkyDark", "renderSun", "renderMoon", "renderStars", "renderGlowingSky", "renderEndSky", "drawEndLightFlash"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/MinecraftClient;getFramebuffer()Lnet/minecraft/client/gl/Framebuffer;"
      )}
   )
   private Framebuffer lalahack$peakSkyCapture(MinecraftClient client, Operation operation) {
      SimpleFramebuffer simpleFramebuffer = PeakSkyRenderer.getFramebuffer();
      return (Framebuffer)(simpleFramebuffer != null ? simpleFramebuffer : (Framebuffer)operation.call(new Object[]{client}));
   }

   @Inject(
      method = {"renderTopSky"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$renderSkyMode(int index, CallbackInfo callbackInfo) {
      AmbienceModule ambienceModule = AmbienceModule.INSTANCE;
      if (ambienceModule != null
         && ambienceModule.isEnabled()
         && (Boolean)ambienceModule.skySetting.getValue()
         && ambienceModule.skyModeSetting.getValue() != EspRenderStyle.COLOR
         && ambienceModule.skyModeSetting.getValue() != EspRenderStyle.New) {
         if (ambienceModule.skyModeSetting.getValue() == EspRenderStyle.SHADER && ambienceModule.shaderStyleSetting.getValue() == HaloStyle.BLACKHOLE2) {
            callbackInfo.cancel();
         } else {
            if (AmbienceRenderer.renderSkyWithIris(ambienceModule, ambienceModule.skyModeSetting.getValue() == EspRenderStyle.SHADER)) {
               callbackInfo.cancel();
            }
         }
      }
   }
}
