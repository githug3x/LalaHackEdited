package lalahack.api.events.world;

import net.minecraft.network.packet.Packet;
import lalahack.api.events.base.Event;

public abstract class LhPacketEvent extends Event {
   private final Packet innerPacket;

   public LhPacketEvent(Packet packet) {
      super();
      this.innerPacket = packet;
   }

   public Packet getPacket() {
      return this.innerPacket;
   }
}
