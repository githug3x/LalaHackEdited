package lalahack.mod.modules.movement;

import bichi.event.system.Subscribe;
import java.util.Optional;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import lalahack.api.events.world.PacketInboundEvent;
import lalahack.api.platform.UnsafeFieldWriter;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.player.VelocityAction;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.settings.Setting;
public class VelocityModule extends Module {
   public static VelocityModule INSTANCE;
   public final Setting<VelocityAction> modeSetting = this.addEnum("Mode", VelocityAction.Modify);
   public final Setting<Boolean> entityMotionSetting = this.addBoolean("EntityMotion", true);
   public final Setting<Boolean> explosionsSetting = this.addBoolean("Explosions", true);

   public VelocityModule() {
      super("Velocity", "Modifies or cancels incoming velocity packets", Category.MOVEMENT);
      INSTANCE = this;
   }

   @Subscribe
   public void onPacketInboundEvent(PacketInboundEvent event) {
      if (!isNotInGame()) {
         if (event.getPacket() instanceof ExplosionS2CPacket explosionS2CPacket) {
            if ((Boolean)this.explosionsSetting.getValue() && this.modeSetting.getValue() == VelocityAction.Modify) {
               UnsafeFieldWriter.setFieldValue(explosionS2CPacket, "playerKnockback", Optional.empty());
            }
         } else if (event.getPacket() instanceof EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket && this.shouldModifySelfVelocity(entityVelocityUpdateS2CPacket)) {
            event.cancel();
         }
      }
   }

   public static boolean tryCancelExplosion(ExplosionS2CPacket explosionS2CPacket) {
      VelocityModule velocityModule = INSTANCE;
      if (velocityModule != null && velocityModule.isEnabled() && !isNotInGame() && (Boolean)velocityModule.explosionsSetting.getValue()) {
         if (velocityModule.modeSetting.getValue() == VelocityAction.Modify) {
            UnsafeFieldWriter.setFieldValue(explosionS2CPacket, "playerKnockback", Optional.empty());
            return false;
         } else {
            return velocityModule.modeSetting.getValue() == VelocityAction.Cancel;
         }
      } else {
         return false;
      }
   }

   public static boolean tryModifyEntityVelocity(EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket) {
      VelocityModule velocityModule = INSTANCE;
      return velocityModule != null && velocityModule.isEnabled() && !isNotInGame() && velocityModule.shouldModifySelfVelocity(entityVelocityUpdateS2CPacket);
   }

   private boolean shouldModifySelfVelocity(EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket) {
      if (!(Boolean)this.entityMotionSetting.getValue() || mc.player == null || entityVelocityUpdateS2CPacket.getEntityId() != mc.player.getId()) {
         return false;
      } else if (this.modeSetting.getValue() == VelocityAction.Cancel) {
         return true;
      } else if (this.modeSetting.getValue() == VelocityAction.Modify) {
         UnsafeFieldWriter.setFieldValue(entityVelocityUpdateS2CPacket, "movement", Vec3d.ZERO);
         return false;
      } else {
         return false;
      }
   }
}
