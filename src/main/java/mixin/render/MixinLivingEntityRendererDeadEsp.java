package mixin.render;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.modules.render.DeadESPModule;

@Mixin({LivingEntityRenderer.class})
public abstract class MixinLivingEntityRendererDeadEsp {
   @Inject(
      method = {"updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void lalahack$cancelDeathAnimation(LivingEntity entity, LivingEntityRenderState livingEntityRenderState, float amount, CallbackInfo callbackInfo) {
      if (DeadESPModule.isDeadPlayer(entity)) {
         livingEntityRenderState.deathTime = 0.0F;
         livingEntityRenderState.hurt = false;
      }
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$hideRealCorpse(LivingEntityRenderState livingEntityRenderState, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, CameraRenderState cameraRenderState, CallbackInfo callbackInfo) {
      if (DeadESPModule.shouldCancelDeathAnimation(livingEntityRenderState)) {
         callbackInfo.cancel();
      }
   }
}
