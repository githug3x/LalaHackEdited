package mixin.entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import lalahack.LaLaHack;
import lalahack.mod.modules.player.ReachModule;

@Mixin({PlayerEntity.class})
public class MixinPlayer {
   @Inject(
      method = {"getBlockInteractionRange"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$reachBlockRange(CallbackInfoReturnable callbackInfoReturnable) {
      ReachModule reachModule = ReachModule.getReachModule();
      if ((Object)this instanceof ClientPlayerEntity && reachModule != null && reachModule.isEnabled()) {
         callbackInfoReturnable.setReturnValue((Double)reachModule.blockRangeSetting.getValue());
      }
   }

   @Inject(
      method = {"getEntityInteractionRange"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$reachEntityRange(CallbackInfoReturnable callbackInfoReturnable) {
      ReachModule reachModule = ReachModule.getReachModule();
      if ((Object)this instanceof ClientPlayerEntity && reachModule != null && reachModule.isEnabled()) {
         callbackInfoReturnable.setReturnValue((Double)reachModule.entityRangeSetting.getValue());
      }
   }

   @Inject(
      method = {"travel"},
      at = {@At("HEAD")}
   )
   private void lalahack$syncTravelPre(Vec3d vec, CallbackInfo callbackInfo) {
      if ((Object)this instanceof ClientPlayerEntity clientPlayerEntity && LaLaHack.rotationManager != null) {
         LaLaHack.rotationManager.applyRotationBeforeMoveFix(clientPlayerEntity);
      }
   }

   @Inject(
      method = {"travel"},
      at = {@At("TAIL")}
   )
   private void lalahack$syncTravelPost(Vec3d vec, CallbackInfo callbackInfo) {
      if ((Object)this instanceof ClientPlayerEntity clientPlayerEntity2 && LaLaHack.rotationManager != null) {
         LaLaHack.rotationManager.restoreRotationAfterMoveFix(clientPlayerEntity2);
      }
   }
}
