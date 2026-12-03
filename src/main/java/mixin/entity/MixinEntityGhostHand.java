package mixin.entity;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import lalahack.mod.modules.player.GhostHandModule;
import lalahack.util.entity.player.GhostHandRaycastContext;

@Mixin({Entity.class})
public class MixinEntityGhostHand {
   @Inject(
      method = {"raycast"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$ghostHandBlocks(double value, float value2, boolean flag, CallbackInfoReturnable callbackInfoReturnable) {
      if (GhostHandModule.isBlockBypassActive()) {
         Entity entity = (Entity)(Object)this;
         if (entity == MinecraftClient.getInstance().getCameraEntity()) {
            Vec3d vec = entity.getCameraPosVec(value2);
            Vec3d vec2 = entity.getRotationVec(value2);
            Vec3d vec3 = vec.add(vec2.x * value, vec2.y * value, vec2.z * value);
            callbackInfoReturnable.setReturnValue(entity.getEntityWorld().raycast(new GhostHandRaycastContext(vec, vec3, flag, entity)));
         }
      }
   }
}
