package mixin.network;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.NetworkSide;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;
import net.minecraft.client.MinecraftClient;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import java.util.Locale;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.LaLaHack;
import lalahack.api.events.world.PacketInboundEvent;
import lalahack.api.events.world.PacketSendEvent;
import lalahack.api.runtime.Globals;

@Mixin({ClientConnection.class})
public class MixinConnection {
   @Shadow
   private Channel channel;
   @Shadow
   @Final
   private NetworkSide side;

   @Inject(
      method = {"channelRead0"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void channelRead0(ChannelHandlerContext channelHandlerContext, Packet packet, CallbackInfo callbackInfo) {
      if (this.channel.isOpen() && packet != null) {
         try {
            if (Globals.eventBus.post(new PacketInboundEvent(packet))) {
               callbackInfo.cancel();
            }
         } catch (Exception cause) {
         }
      }
   }

   @Inject(
      method = {"exceptionCaught"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$ignoreMalformedTranslatedItemHover(ChannelHandlerContext channelHandlerContext, Throwable cause, CallbackInfo callbackInfo) {
      if (isMalformedTranslatedItemHover(cause)) {
         LaLaHack.LOGGER.warn("Dropped malformed translated system-chat item hover to keep the connection alive");
         callbackInfo.cancel();
      }
   }

   private static boolean isMalformedTranslatedItemHover(Throwable cause) {
      boolean flag = false;
      boolean flag2 = false;
      boolean flag3 = false;

      for (Throwable cause2 = cause; cause2 != null; cause2 = cause2.getCause()) {
         String text = cause2.getMessage();
         if (text != null) {
            String text2 = text.toLowerCase(Locale.ROOT);
            flag |= text2.contains("clientbound/minecraft:system_chat");
            flag2 |= text2.contains("failed to get element minecraft:");
            flag3 |= text2.contains("hover_event") && text2.contains("enchantments");
         }
      }

      return flag && flag2 && flag3;
   }

   @Inject(
      method = {"sendImmediately"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void sendPacket(Packet packet, ChannelFutureListener channelFutureListener, boolean flag, CallbackInfo callbackInfo) {
      if (this.side == NetworkSide.CLIENTBOUND) {
         try {
            if (Globals.eventBus.post(new PacketSendEvent(packet))) {
               callbackInfo.cancel();
            }
         } catch (Exception cause) {
         }
      }
   }
}
