package lalahack.mod.modules.misc;

import bichi.event.system.Subscribe;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import lalahack.api.events.world.PacketSendEvent;
import lalahack.mod.modules.combat.KeyPearlModule;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.network.OnGroundPacketAccessor;
import lalahack.util.types.settings.Setting;
public class AntiHungerModule extends Module {
   public static AntiHungerModule INSTANCE;
   public final Setting<Boolean> sprintSetting = this.addBoolean("Sprint", false);
   public final Setting<Boolean> groundSetting = this.addBoolean("Ground", true);

   public AntiHungerModule() {
      super("AntiHunger", "Reduces hunger loss by spoofing sprint and ground state.", Category.MISC);
      INSTANCE = this;
   }

   @Subscribe
   private void onPacketSend(PacketSendEvent event) {
      if (!isNotInGame() && mc.interactionManager != null && !KeyPearlModule.isFlagValue()) {
         if ((Boolean)this.sprintSetting.getValue() && event.getPacket() instanceof ClientCommandC2SPacket clientCommandC2SPacket && clientCommandC2SPacket.getMode() == net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode.START_SPRINTING) {
            event.cancel();
         } else {
            if ((Boolean)this.groundSetting.getValue()
               && event.getPacket() instanceof PlayerMoveC2SPacket playerMoveC2SPacket
               && mc.player.fallDistance <= 0.0
               && !mc.interactionManager.isBreakingBlock()) {
               ((OnGroundPacketAccessor)playerMoveC2SPacket).lalahack$setOnGround(false);
            }
         }
      }
   }
}
