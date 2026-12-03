package mixin.network;

import java.util.Optional;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({ExplosionS2CPacket.class})
public interface AccessorClientboundExplodePacket {
   @Accessor("playerKnockback")
   @Mutable
   void setPlayerKnockback(Optional optional);
}
