package mixin.network;

import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractTypeHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({PlayerInteractEntityC2SPacket.class})
public interface AccessorServerboundInteractPacket {
   @Accessor("type")
   net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractTypeHandler lalahack$getAction();

   @Accessor("entityId")
   int lalahack$getEntityId();

   @Invoker("<init>")
   static PlayerInteractEntityC2SPacket lalahack$create(int index, boolean flag, net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractTypeHandler interactTypeHandler) {
      throw new AssertionError();
   }

   @Accessor("ATTACK")
   static net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractTypeHandler lalahack$attackAction() {
      throw new AssertionError();
   }
}
