package mixin.network;

import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({EntityVelocityUpdateS2CPacket.class})
public interface AccessorClientboundSetEntityMotionPacket {
   @Accessor("velocity")
   @Mutable
   void setMovement(Vec3d vec);
}
