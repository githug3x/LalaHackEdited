package mixin.render;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.LaLaHack;
import lalahack.util.domain.movement.AimRotation;

@Mixin({PlayerEntityRenderer.class})
public class MixinAvatarRenderer {
   @Inject(
      method = {"updateRenderState(Lnet/minecraft/entity/PlayerLikeEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void extractRenderStateHook(PlayerLikeEntity playerLikeEntity, PlayerEntityRenderState playerEntityRenderState, float value, CallbackInfo callbackInfo) {
      if (MinecraftClient.getInstance().player == playerLikeEntity) {
         AimRotation aimRotation = LaLaHack.rotationManager.interpolateLastRotation(value);
         if (aimRotation != null) {
            playerEntityRenderState.pitch = aimRotation.getAmount2();
            playerEntityRenderState.relativeHeadYaw = 0.0F;
            playerEntityRenderState.bodyYaw = aimRotation.getAmount();
         }
      }
   }
}
