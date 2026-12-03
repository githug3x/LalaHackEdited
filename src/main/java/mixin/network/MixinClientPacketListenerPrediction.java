package mixin.network;
import net.minecraft.entity.EntityPosition;
import net.minecraft.network.packet.s2c.play.EntityPositionSyncS2CPacket;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.EntityS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPositionS2CPacket;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.TrackedPosition;
import net.minecraft.client.network.OtherClientPlayerEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.util.network.RemotePredictionAccess;

@Mixin({ClientPlayNetworkHandler.class})
public abstract class MixinClientPacketListenerPrediction {
   @Shadow
   @Final
   private ClientWorld world;

   @Inject(
      method = {"onEntity"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/NetworkThreadUtils;forceMainThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;Lnet/minecraft/network/PacketApplyBatcher;)V",
         shift = Shift.AFTER
      )}
   )
   private void lalahack$captureRemoteMove(EntityS2CPacket entityS2CPacket, CallbackInfo callbackInfo) {
      if (this.world != null && entityS2CPacket.isPositionChanged()) {
         if (entityS2CPacket.getEntity(this.world) instanceof OtherClientPlayerEntity otherClientPlayerEntity) {
            TrackedPosition trackedPosition = otherClientPlayerEntity.getTrackedPosition();
            Vec3d vec = trackedPosition.getPos();
            Vec3d vec2 = trackedPosition.withDelta((long)entityS2CPacket.getDeltaX(), (long)entityS2CPacket.getDeltaY(), (long)entityS2CPacket.getDeltaZ());
            RemotePredictionAccess.pushMoveUpdate(otherClientPlayerEntity, vec, vec2);
         }
      }
   }

   @Inject(
      method = {"onEntityPosition"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/NetworkThreadUtils;forceMainThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;Lnet/minecraft/network/PacketApplyBatcher;)V",
         shift = Shift.AFTER
      )}
   )
   private void lalahack$resetRemotePredictionOnTeleport(EntityPositionS2CPacket entityPositionS2CPacket, CallbackInfo callbackInfo) {
      if (this.world != null) {
         if (this.world.getEntityById(entityPositionS2CPacket.entityId()) instanceof OtherClientPlayerEntity otherClientPlayerEntity) {
            EntityPosition entityPosition = EntityPosition.apply(EntityPosition.fromEntity(otherClientPlayerEntity), entityPositionS2CPacket.change(), entityPositionS2CPacket.relatives());
            RemotePredictionAccess.pushPositionUpdate(otherClientPlayerEntity, entityPosition.position());
         }
      }
   }

   @Inject(
      method = {"onEntityPositionSync"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/NetworkThreadUtils;forceMainThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;Lnet/minecraft/network/PacketApplyBatcher;)V",
         shift = Shift.AFTER
      )}
   )
   private void lalahack$resetRemotePredictionOnPositionSync(EntityPositionSyncS2CPacket entityPositionSyncS2CPacket, CallbackInfo callbackInfo) {
      if (this.world != null) {
         if (this.world.getEntityById(entityPositionSyncS2CPacket.id()) instanceof OtherClientPlayerEntity otherClientPlayerEntity) {
            RemotePredictionAccess.pushPositionUpdate(otherClientPlayerEntity, entityPositionSyncS2CPacket.values().position());
         }
      }
   }
}
