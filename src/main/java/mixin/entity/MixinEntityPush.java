package mixin.entity;
import net.minecraft.entity.Entity;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import lalahack.api.events.lifecycle.EntityPushEvent;
import lalahack.api.runtime.Globals;
import lalahack.mod.settings.enums.ui.Configurable;

@Mixin({Entity.class})
public class MixinEntityPush {
   @Inject(
      method = {"addVelocity(DDD)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$cancelEntityMomentum(double value, double value2, double value3, CallbackInfo callbackInfo) {
      if ((Object)this instanceof ClientPlayerEntity && Configurable.isNotInGame()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"isPushable"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void lalahack$pushEvent(CallbackInfoReturnable callbackInfoReturnable) {
      if ((Boolean)callbackInfoReturnable.getReturnValue() && (Object)this instanceof ClientPlayerEntity) {
         EntityPushEvent entityPushEvent = new EntityPushEvent();
         if (Globals.eventBus.post(entityPushEvent) || entityPushEvent.isCancelled()) {
            callbackInfoReturnable.setReturnValue(false);
         }
      }
   }
}
