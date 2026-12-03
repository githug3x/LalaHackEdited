package mixin.network;
import net.minecraft.client.network.ClientCommonNetworkHandler;
import net.minecraft.network.DisconnectionInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import lalahack.mod.modules.client.SilentDisconnectModule;

@Mixin({ClientCommonNetworkHandler.class})
public class MixinClientCommonPacketListener {
   @Inject(
      method = {"onDisconnected"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void lalahack$keepWorldOnServerDisconnect(DisconnectionInfo disconnectionInfo, CallbackInfo callbackInfo) {
      if (SilentDisconnectModule.shouldSuppressDisconnect(this, disconnectionInfo)) {
         callbackInfo.cancel();
      }
   }
}
