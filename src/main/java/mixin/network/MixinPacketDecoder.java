package mixin.network;
import net.minecraft.network.handler.DecoderHandler;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import lalahack.mod.modules.misc.NoPacketModule;

@Mixin({DecoderHandler.class})
public class MixinPacketDecoder {
   @WrapMethod(
      method = {"decode"}
   )
   private void lalahack$safeDecode(ChannelHandlerContext channelHandlerContext, ByteBuf buffer, List list, Operation operation) {
      if (!NoPacketModule.isAntiDecodeKickEnabled()) {
         operation.call(new Object[]{channelHandlerContext, buffer, list});
      } else {
         try {
            operation.call(new Object[]{channelHandlerContext, buffer, list});
         } catch (Throwable cause) {
            if (buffer.isReadable()) {
               buffer.skipBytes(buffer.readableBytes());
            }

            if (NoPacketModule.isDecodeLogEnabled()) {
               Throwable cause2 = cause;

               while (cause2.getCause() != null && cause2.getCause() != cause2) {
                  cause2 = cause2.getCause();
               }

               String text = String.valueOf(cause.getMessage());
               System.err
                  .println(
                     "[NoPacket] Dropped undecodable packet: "
                        + (text.length() > 200 ? text.substring(0, 200) + "..." : text)
                        + " | cause: "
                        + cause2.getClass().getSimpleName()
                  );
            }
         }
      }
   }
}
