package lalahack.util.entity.combat;

import mixin.network.AccessorServerboundInteractPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;

public final class AttackPacketFactory {
   private AttackPacketFactory() {
   }

   public static PlayerInteractEntityC2SPacket lalahack$create(int index, boolean flag) {
      return AccessorServerboundInteractPacket.lalahack$create(index, flag, AccessorServerboundInteractPacket.lalahack$attackAction());
   }
}
