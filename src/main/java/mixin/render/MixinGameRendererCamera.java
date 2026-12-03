package mixin.render;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import lalahack.mod.modules.render.CameraModule;

@Mixin({GameRenderer.class})
public abstract class MixinGameRendererCamera {
   @Shadow
   private float viewDistanceBlocks;

   @Inject(
      method = {"getFov"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$cameraFov(Camera camera, float value, boolean flag, CallbackInfoReturnable callbackInfoReturnable) {
      CameraModule cameraModule = CameraModule.getCameraModule();
      if (cameraModule != null && cameraModule.isFovEnabled()) {
         callbackInfoReturnable.setReturnValue(((Double)(flag ? cameraModule.fovValueSetting : cameraModule.itemFovSetting).getValue()).floatValue());
      }
   }

   @Inject(
      method = {"getBasicProjectionMatrix"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void lalahack$cameraAspect(float value, CallbackInfoReturnable callbackInfoReturnable) {
      CameraModule cameraModule = CameraModule.getCameraModule();
      if (cameraModule != null && cameraModule.isAspectRatioEnabled()) {
         float value2 = Math.max(0.05F, this.viewDistanceBlocks * 4.0F);
         Matrix4f matrix = new Matrix4f().setPerspective((float)Math.toRadians((double)value), ((Double)cameraModule.ratioSetting.getValue()).floatValue(), 0.05F, value2);
         callbackInfoReturnable.setReturnValue(matrix);
      }
   }

   @Inject(
      method = {"renderWorld"},
      at = {@At("TAIL")}
   )
   private void lalahack$motionBlur(RenderTickCounter renderTickCounter, CallbackInfo callbackInfo) {
      CameraModule cameraModule = CameraModule.getCameraModule();
      if (cameraModule != null && cameraModule.isMotionBlurEnabled()) {
         cameraModule.applyMotionBlur();
      }
   }
}
