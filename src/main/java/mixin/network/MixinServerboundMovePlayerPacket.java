package mixin.network;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import lalahack.util.network.OnGroundPacketAccessor;

@Mixin({PlayerMoveC2SPacket.class})
public interface MixinServerboundMovePlayerPacket extends OnGroundPacketAccessor {
   @Mutable
   @Accessor("onGround")
   @Override
   void lalahack$setOnGround(boolean flag);
}
