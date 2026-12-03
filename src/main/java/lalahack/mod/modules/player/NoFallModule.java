package lalahack.mod.modules.player;

import java.util.Objects;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import lalahack.core.auth.session.AuthManager;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.misc.security.FeatureAccessGate;
public class NoFallModule extends Module {
   public NoFallModule() {
      super("NoFall", "Removes fall damage", Category.PLAYER);
   }

   @Override
   public void onEnable() {
      if (!FeatureAccessGate.isFeatureAllowed("nofall")) {
         this.syncState();
      }
   }

   @Override
   public void onTick() {
      if (!mc.player.isOnGround() && lalahack.LaLaHack.playerStateManager.getRatio4() > 3.0) {
         this.sendNoFallPacket();
      }
   }

   private void sendNoFallPacket() {
      Objects.requireNonNull(AuthManager.getUser(), "LH-AUTH-107").getSelfUser();
      
      boolean flag = mc.player.horizontalCollision;
      net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full full = new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full(
         mc.player.getX(),
         mc.player.getY() + 1.0E-9,
         mc.player.getZ(),
         mc.player.getYaw(),
         mc.player.getPitch(),
         false,
         flag
      );
      mc.player.networkHandler.sendPacket(full);
   }
}
