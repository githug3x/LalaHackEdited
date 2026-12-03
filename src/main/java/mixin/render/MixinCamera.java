package mixin.render;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import lalahack.mod.modules.render.CameraModule;

@Mixin({Camera.class})
public abstract class MixinCamera {
   @Inject(
      method = {"clipToSpace"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$clipDistance(float value, CallbackInfoReturnable callbackInfoReturnable) {
      CameraModule cameraModule = CameraModule.getCameraModule();
      if (cameraModule != null && cameraModule.isCameraClipEnabled()) {
         callbackInfoReturnable.setReturnValue(((Double)cameraModule.clipDistanceSetting.getValue()).floatValue());
      }
   }

   @ModifyArgs(
      method = {"update"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/Camera;moveBy(FFF)V",
         ordinal = 0
      )
   )
   private void lalahack$modifyMoveDistance(Args args) {
      CameraModule cameraModule = CameraModule.getCameraModule();
      if (cameraModule != null && cameraModule.isCameraClipEnabled()) {
         args.set(0, -((Double)cameraModule.clipDistanceSetting.getValue()).floatValue());
      }
   }

   @ModifyArgs(
      method = {"update"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/Camera;setPos(DDD)V"
      )
   )
   private void lalahack$motionCameraPosition(Args args) {
      CameraModule cameraModule = CameraModule.getCameraModule();
      if (cameraModule != null && cameraModule.isMotionCameraEnabled()) {
         args.set(0, cameraModule.getSmoothCameraX());
         args.set(1, cameraModule.getSmoothCameraY());
         args.set(2, cameraModule.getSmoothCameraZ());
      }
   }
}
