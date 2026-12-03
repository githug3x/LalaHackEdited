package mixin.network;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttributesS2CPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.modules.movement.AccelerationModule;
import lalahack.mod.modules.movement.VelocityModule;
import lalahack.mod.settings.enums.general.StatusEffectRemover;
import lalahack.mod.settings.enums.player.VelocityAction;

@Mixin({ClientPlayNetworkHandler.class})
public class MixinClientPacketListener {
   @Unique
   private Vec3d lalahack$velocityBeforeExplosion = null;

   @Inject(
      method = {"onExplosion"},
      at = {@At("HEAD")}
   )
   private void lalahack$onExplosionHead(ExplosionS2CPacket explosionS2CPacket, CallbackInfo callbackInfo) {
      AccelerationModule.onExplosionPacket(explosionS2CPacket);
      if (VelocityModule.INSTANCE != null && VelocityModule.INSTANCE.isEnabled() && (Boolean)VelocityModule.INSTANCE.explosionsSetting.getValue()) {
         if (VelocityModule.INSTANCE.modeSetting.getValue() == VelocityAction.Cancel) {
            if (MinecraftClient.getInstance().player != null) {
               this.lalahack$velocityBeforeExplosion = MinecraftClient.getInstance().player.getVelocity();
            }
         } else if (VelocityModule.INSTANCE.modeSetting.getValue() == VelocityAction.Modify) {
            VelocityModule.tryCancelExplosion(explosionS2CPacket);
         }
      }
   }

   @Inject(
      method = {"onExplosion"},
      at = {@At("TAIL")}
   )
   private void lalahack$onExplosionTail(ExplosionS2CPacket explosionS2CPacket, CallbackInfo callbackInfo) {
      if (VelocityModule.INSTANCE != null
         && VelocityModule.INSTANCE.isEnabled()
         && (Boolean)VelocityModule.INSTANCE.explosionsSetting.getValue()
         && VelocityModule.INSTANCE.modeSetting.getValue() == VelocityAction.Cancel
         && MinecraftClient.getInstance().player != null
         && this.lalahack$velocityBeforeExplosion != null) {
         MinecraftClient.getInstance().player.setVelocity(this.lalahack$velocityBeforeExplosion);
      }

      this.lalahack$velocityBeforeExplosion = null;
   }

   @Inject(
      method = {"onEntityVelocityUpdate"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$translatedEntityMotion(EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket, CallbackInfo callbackInfo) {
      if (VelocityModule.tryModifyEntityVelocity(entityVelocityUpdateS2CPacket)) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"onEntityAttributes"},
      at = {@At("TAIL")}
   )
   private void lalahack$removeSlownessAttribute(EntityAttributesS2CPacket entityAttributesS2CPacket, CallbackInfo callbackInfo) {
      StatusEffectRemover.onAttributesUpdatePacket(entityAttributesS2CPacket);
   }

   @Inject(
      method = {"sendChatMessage"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void sendChat(String text, CallbackInfo callbackInfo) {
      if (StatusEffectRemover.onChatSend(text)) {
         callbackInfo.cancel();
      }
   }

   @ModifyVariable(
      method = {"sendChatMessage"},
      at = @At("HEAD"),
      argsOnly = true
   )
   private String lalahack$appendChatSuffix(String text) {
      return StatusEffectRemover.formatChatMessage(text);
   }
}
