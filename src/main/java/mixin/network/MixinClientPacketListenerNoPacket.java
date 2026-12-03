package mixin.network;
import net.minecraft.entity.EntityPosition;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.modules.misc.NoPacketModule;

@Mixin({ClientPlayNetworkHandler.class})
public class MixinClientPacketListenerNoPacket {
   @Inject(
      method = {"onPlayerPositionLook"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/NetworkThreadUtils;forceMainThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;Lnet/minecraft/network/PacketApplyBatcher;)V",
         shift = Shift.AFTER
      )},
      cancellable = true
   )
   private void lalahack$keepLocalRotation(PlayerPositionLookS2CPacket playerPositionLookS2CPacket, CallbackInfo callbackInfo) {
      if (NoPacketModule.isS2CRotateEnabled()) {
         MinecraftClient client = MinecraftClient.getInstance();
         ClientPlayerEntity clientPlayerEntity = client.player;
         if (clientPlayerEntity != null) {
            callbackInfo.cancel();
            float value = clientPlayerEntity.getYaw();
            float value2 = clientPlayerEntity.getPitch();
            float value3 = clientPlayerEntity.lastYaw;
            float value4 = clientPlayerEntity.lastPitch;
            EntityPosition entityPosition = EntityPosition.fromEntity(clientPlayerEntity);
            EntityPosition entityPosition2 = EntityPosition.apply(entityPosition, playerPositionLookS2CPacket.change(), playerPositionLookS2CPacket.relatives());
            if (!clientPlayerEntity.hasVehicle()) {
               EntityPosition entityPosition3 = new EntityPosition(clientPlayerEntity.getLastRenderPos(), Vec3d.ZERO, value3, value4);
               EntityPosition entityPosition4 = EntityPosition.apply(entityPosition3, playerPositionLookS2CPacket.change(), playerPositionLookS2CPacket.relatives());
               clientPlayerEntity.setPosition(entityPosition2.position());
               clientPlayerEntity.setVelocity(entityPosition2.deltaMovement());
               clientPlayerEntity.setYaw(value);
               clientPlayerEntity.setPitch(value2);
               clientPlayerEntity.setLastPositionAndAngles(entityPosition4.position(), value3, value4);
            }

            float value5 = NoPacketModule.isApplyYawEnabled() ? entityPosition2.yaw() : value;
            float value6 = NoPacketModule.isApplyYawEnabled() ? entityPosition2.pitch() : value2;
            ClientPlayNetworkHandler clientPlayNetworkHandler = (ClientPlayNetworkHandler)(Object)this;
            clientPlayNetworkHandler.getConnection().send(new TeleportConfirmC2SPacket(playerPositionLookS2CPacket.teleportId()));
            clientPlayNetworkHandler.getConnection().send(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full(clientPlayerEntity.getX(), clientPlayerEntity.getY(), clientPlayerEntity.getZ(), value5, value6, false, false));
         }
      }
   }
}
