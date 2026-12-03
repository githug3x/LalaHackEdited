package mixin.entity;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import lalahack.util.domain.common.integration.MixinEventBridge;

@Mixin({ClientPlayerEntity.class})
public class MixinClientPlayerEntity {
   @Inject(
      method = {"getCrosshairTarget"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$ghostHandEntity(float value, Entity entity, CallbackInfoReturnable callbackInfoReturnable) {
      HitResult hitResult = MixinEventBridge.raycastForGhostHand((ClientPlayerEntity)(Object)this, entity, value);
      if (hitResult != null) {
         callbackInfoReturnable.setReturnValue(hitResult);
      }
   }

   @Inject(
      method = {"pushOutOfBlocks"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$cancelBlockPush(double value, double value2, CallbackInfo callbackInfo) {
      if (MixinEventBridge.isNoPushActive()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"getActiveItemSpeedMultiplier"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void lalahack$noSlowMultiplier(CallbackInfoReturnable callbackInfoReturnable) {
      callbackInfoReturnable.setReturnValue(MixinEventBridge.modifyItemSlowdown((ClientPlayerEntity)(Object)this, (Float)callbackInfoReturnable.getReturnValue()));
   }

   @Inject(
      method = {"isBlockedFromSprinting"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void lalahack$noSlowFlag(CallbackInfoReturnable callbackInfoReturnable) {
      callbackInfoReturnable.setReturnValue(MixinEventBridge.canCancelItemSlowdown((ClientPlayerEntity)(Object)this, (Boolean)callbackInfoReturnable.getReturnValue()));
   }

   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   private void tickPreHook(CallbackInfo callbackInfo) {
      MixinEventBridge.postClientTickEvent((ClientPlayerEntity)(Object)this);
   }

   @Inject(
      method = {"tick"},
      at = {@At("TAIL")}
   )
   private void tickHook(CallbackInfo callbackInfo) {
      MixinEventBridge.postClientTickPostEvent();
   }

   @Inject(
      method = {"sendMovementPackets"},
      at = {@At("HEAD")}
   )
   private void sendPositionPreHook(CallbackInfo callbackInfo) {
      MixinEventBridge.onPreSendMovement((ClientPlayerEntity)(Object)this);
   }

   @Inject(
      method = {"sendMovementPackets"},
      at = {@At("TAIL")}
   )
   private void sendPositionPostHook(CallbackInfo callbackInfo) {
      MixinEventBridge.onPostSendMovement((ClientPlayerEntity)(Object)this);
   }
}
