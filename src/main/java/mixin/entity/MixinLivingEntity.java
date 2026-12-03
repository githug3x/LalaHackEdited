package mixin.entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.registry.entry.RegistryEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import lalahack.util.domain.common.integration.MixinEventBridge;

@Mixin({LivingEntity.class})
public class MixinLivingEntity {
   @Shadow
   private int jumpingCooldown;

   @Inject(
      method = {"hasStatusEffect"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$noEffect(RegistryEntry registryEntry, CallbackInfoReturnable callbackInfoReturnable) {
      Boolean value = MixinEventBridge.overrideHasStatusEffect(this, registryEntry);
      if (value != null) {
         callbackInfoReturnable.setReturnValue(value);
      }
   }

   @Inject(
      method = {"getGlidingTicks"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$elytraFlyNoAnimationTicks(CallbackInfoReturnable callbackInfoReturnable) {
      Integer integer = MixinEventBridge.overrideGlidingTicks(this);
      if (integer != null) {
         callbackInfoReturnable.setReturnValue(integer);
      }
   }

   @Inject(
      method = {"getDimensions"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$elytraFlyNoAnimationDimensions(EntityPose entityPose, CallbackInfoReturnable callbackInfoReturnable) {
      EntityDimensions entityDimensions = MixinEventBridge.overrideDimensions(this);
      if (entityDimensions != null) {
         callbackInfoReturnable.setReturnValue(entityDimensions);
      }
   }

   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   private void lalahack$jumpDelayTick(CallbackInfo callbackInfo) {
      this.jumpingCooldown = MixinEventBridge.modifyJumpCooldown(this, this.jumpingCooldown);
   }

   @Inject(
      method = {"jump"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$syncJumpPre(CallbackInfo callbackInfo) {
      if (MixinEventBridge.shouldCancelJump(this)) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"jump"},
      at = {@At("TAIL")}
   )
   private void lalahack$syncJumpPost(CallbackInfo callbackInfo) {
      MixinEventBridge.onJumpFinished(this);
   }
}
