package lalahack.api.events.world;

import net.minecraft.network.packet.Packet;
public class PacketInboundEvent extends LhPacketEvent {
   public PacketInboundEvent(Packet packet) {
      super(packet);
   }
}
