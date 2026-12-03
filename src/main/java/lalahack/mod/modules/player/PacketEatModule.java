package lalahack.mod.modules.player;

import bichi.event.system.Subscribe;
import mixin.render.AccessorClientLevel;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.client.network.PendingUpdateManager;
import net.minecraft.component.DataComponentTypes;
import lalahack.api.events.world.PacketSendEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;
public class PacketEatModule extends Module {
   public static PacketEatModule INSTANCE;
   public final Setting<Boolean> deSyncSetting = this.addBoolean("DeSync", false);
   public final Setting<Boolean> noReleaseSetting = this.addBoolean("NoRelease", true);

   public PacketEatModule() {
      super("PacketEat", "Sends eating packets directly, bypassing the client animation state.", Category.PLAYER);
      INSTANCE = this;
   }

   @Override
   public void onTick() {
      if (!isNotInGame() && mc.getNetworkHandler() != null) {
         if ((Boolean)this.deSyncSetting.getValue() && mc.player.isUsingItem()) {
            if (mc.player.getActiveItem().contains(DataComponentTypes.FOOD)) {
               PendingUpdateManager pendingUpdateManager = ((AccessorClientLevel)mc.world).lalahack$getBlockStatePredictionHandler().incrementSequence();

               try {
                  mc.getNetworkHandler()
                     .sendPacket(
                        new PlayerInteractItemC2SPacket(
                           mc.player.getActiveHand(), pendingUpdateManager.getSequence(), lalahack.LaLaHack.rotationManager.getRotationSpeed(), lalahack.LaLaHack.rotationManager.getRotationStep()
                        )
                     );
               } finally {
                  pendingUpdateManager.close();
               }
            }
         }
      }
   }

   @Subscribe
   private void onPacketSend(PacketSendEvent event) {
      if (!isNotInGame()) {
         if ((Boolean)this.noReleaseSetting.getValue()) {
            if (event.getPacket() instanceof PlayerActionC2SPacket playerActionC2SPacket) {
               if (playerActionC2SPacket.getAction() == net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.RELEASE_USE_ITEM) {
                  if (mc.player.isUsingItem() && mc.player.getActiveItem().contains(DataComponentTypes.FOOD)) {
                     event.cancel();
                  }
               }
            }
         }
      }
   }
}
