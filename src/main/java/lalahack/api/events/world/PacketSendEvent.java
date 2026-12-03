package lalahack.api.events.world;

import net.minecraft.network.packet.Packet;
public class PacketSendEvent extends LhPacketEvent {
   public PacketSendEvent(Packet packet) {
      super(packet);
   }
}
