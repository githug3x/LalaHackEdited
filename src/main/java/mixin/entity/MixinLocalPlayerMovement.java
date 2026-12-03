package mixin.entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import lalahack.api.events.world.PlayerMoveEvent;
import lalahack.api.runtime.Globals;

@Mixin({ClientPlayerEntity.class})
public class MixinLocalPlayerMovement {
   @ModifyArg(
      method = {"move"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;move(Lnet/minecraft/entity/MovementType;Lnet/minecraft/util/math/Vec3d;)V"
      ),
      index = 1
   )
   private Vec3d lalahack$moveEvent(Vec3d vec) {
      PlayerMoveEvent playerMoveEvent = new PlayerMoveEvent(vec);
      Globals.eventBus.post(playerMoveEvent);
      return playerMoveEvent.isCancelled() ? vec : playerMoveEvent.getVec();
   }
}
